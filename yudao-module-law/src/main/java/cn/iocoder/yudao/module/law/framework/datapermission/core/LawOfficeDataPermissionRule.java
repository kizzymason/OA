package cn.iocoder.yudao.module.law.framework.datapermission.core;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.enums.UserTypeEnum;
import cn.iocoder.yudao.framework.common.util.collection.CollectionUtils;
import cn.iocoder.yudao.framework.datapermission.core.rule.DataPermissionRule;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import cn.iocoder.yudao.framework.mybatis.core.util.MyBatisUtils;
import cn.iocoder.yudao.framework.security.core.LoginUser;
import cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.sf.jsqlparser.expression.Alias;
import net.sf.jsqlparser.expression.Expression;
import net.sf.jsqlparser.expression.LongValue;
import net.sf.jsqlparser.expression.operators.conditional.AndExpression;
import net.sf.jsqlparser.expression.operators.relational.EqualsTo;
import net.sf.jsqlparser.expression.operators.relational.ExpressionList;
import net.sf.jsqlparser.expression.operators.relational.InExpression;
import net.sf.jsqlparser.expression.operators.relational.ParenthesedExpressionList;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * 基于【分所】的数据权限规则，实现总分所架构下的数据隔离
 *
 * <h3>架构说明</h3>
 * 本系统采用<b>单库多租户 + 租户内分所隔离</b>的两级模型：
 * <ol>
 *     <li><b>tenant_id（租户）</b>：一个租户 = 一家律师事务所（含其全部分所）。
 *         由框架的 TenantDatabaseInterceptor 强制隔离，不同律所之间数据绝对不可见。</li>
 *     <li><b>office_id（分所）</b>：租户内部的组织维度，由本规则隔离。
 *         总所可查看全部分所数据；分所只能查看本所（及其下属机构）数据，相对独立运营。</li>
 * </ol>
 *
 * <h3>可见范围</h3>
 * 由用户人事档案（law_staff）上的 data_scope 决定，见 LawDataScopeEnum：
 * <ul>
 *     <li>全所：不追加任何条件，主任 / 管委会 / 总所职能部门使用</li>
 *     <li>本所及下属分所：office_id IN (本所及所有子分所)</li>
 *     <li>本分所：office_id = 本所</li>
 *     <li>仅本人：office_id = 本所 AND 负责人字段 = 当前用户</li>
 * </ul>
 *
 * <h3>特殊场景</h3>
 * 利益冲突审查须以"律师事务所"整体为单位检索，需突破分所隔离，
 * 通过 {@link LawOfficeContextHolder#executeIgnore} 实现，详见该类注释。
 *
 * @author 芋道源码
 */
@RequiredArgsConstructor
@Slf4j
@SuppressWarnings({"rawtypes", "unchecked"})
public class LawOfficeDataPermissionRule implements DataPermissionRule {

    /**
     * LoginUser 的 Context 缓存 Key，避免一次请求内重复解析数据范围
     */
    protected static final String CONTEXT_KEY = LawOfficeDataPermissionRule.class.getSimpleName();

    private static final String OFFICE_COLUMN_NAME = "office_id";

    private final LawDataScopeProvider dataScopeProvider;

    /**
     * 分所字段配置
     *
     * key：表名，value：分所编号字段名（默认 office_id）
     */
    private final Map<String, String> officeColumns = new HashMap<>();

    /**
     * 负责人字段配置，用于"仅本人"数据范围
     *
     * key：表名，value：负责人用户编号字段名
     */
    private final Map<String, String> userColumns = new HashMap<>();

    /**
     * 生效的表名集合
     */
    private final Set<String> tableNames = new HashSet<>();

    @Override
    public Set<String> getTableNames() {
        return tableNames;
    }

    @Override
    public Expression getExpression(String tableName, Alias tableAlias) {
        // 1. 显式忽略分所数据权限（例如利益冲突审查的全所检索）
        if (LawOfficeContextHolder.isIgnore()) {
            return null;
        }

        // 2. 无登录用户时不处理。定时任务等场景可通过 LawOfficeContextHolder.execute 指定分所
        LoginUser loginUser = SecurityFrameworkUtils.getLoginUser();
        if (loginUser == null) {
            Long contextOfficeId = LawOfficeContextHolder.getOfficeId();
            if (contextOfficeId == null) {
                return null;
            }
            return buildOfficeExpression(tableName, tableAlias, CollUtil.newHashSet(contextOfficeId));
        }
        // 3. 只有后台管理员类型的用户，才进行分所数据权限的处理
        if (ObjectUtil.notEqual(loginUser.getUserType(), UserTypeEnum.ADMIN.getValue())) {
            return null;
        }

        // 4. 解析数据范围（一次请求内缓存到 LoginUser 上下文）
        LawDataScope dataScope = loginUser.getContext(CONTEXT_KEY, LawDataScope.class);
        if (dataScope == null) {
            dataScope = dataScopeProvider.getDataScope(loginUser.getId());
            if (dataScope == null) {
                // 用户尚未建立人事档案（未归属分所）时，出于安全考虑不返回任何业务数据，
                // 而不是放行全部数据。管理员可在【行政管理 - 人事档案】中为其绑定分所。
                log.warn("[getExpression][用户({}) 未绑定分所，表({}) 数据权限置为空]", loginUser.getId(), tableName);
                return new EqualsTo(null, null);
            }
            loginUser.setContext(CONTEXT_KEY, dataScope);
        }

        // 5.1 情况一：可查看全所数据，无需拼接条件
        if (Boolean.TRUE.equals(dataScope.getAll())) {
            return null;
        }
        // 5.2 情况二：无任何可见分所，返回空数据
        if (CollUtil.isEmpty(dataScope.getOfficeIds())) {
            return new EqualsTo(null, null);
        }
        // 5.3 情况三：拼接 office_id 条件
        Expression officeExpression = buildOfficeExpression(tableName, tableAlias, dataScope.getOfficeIds());
        if (!Boolean.TRUE.equals(dataScope.getSelf())) {
            return officeExpression;
        }
        // 5.4 情况四：仅本人，追加负责人条件。即 WHERE office_id IN (?) AND owner_user_id = ?
        Expression userExpression = buildUserExpression(tableName, tableAlias, dataScope.getUserId());
        if (userExpression == null) {
            return officeExpression;
        }
        if (officeExpression == null) {
            return userExpression;
        }
        return new ParenthesedExpressionList(new AndExpression(officeExpression, userExpression));
    }

    private Expression buildOfficeExpression(String tableName, Alias tableAlias, Set<Long> officeIds) {
        String columnName = officeColumns.get(tableName);
        if (StrUtil.isEmpty(columnName) || CollUtil.isEmpty(officeIds)) {
            return null;
        }
        return new InExpression(MyBatisUtils.buildColumn(tableName, tableAlias, columnName),
                new ParenthesedExpressionList(new ExpressionList<LongValue>(
                        CollectionUtils.convertList(officeIds, LongValue::new))));
    }

    private Expression buildUserExpression(String tableName, Alias tableAlias, Long userId) {
        String columnName = userColumns.get(tableName);
        if (StrUtil.isEmpty(columnName) || userId == null) {
            return null;
        }
        return new EqualsTo(MyBatisUtils.buildColumn(tableName, tableAlias, columnName), new LongValue(userId));
    }

    // ==================== 配置 ====================

    /**
     * 注册需要做分所隔离的表（默认字段 office_id）
     *
     * @param entityClass 实体类
     */
    public void addOfficeColumn(Class<? extends BaseDO> entityClass) {
        addOfficeColumn(entityClass, OFFICE_COLUMN_NAME);
    }

    public void addOfficeColumn(Class<? extends BaseDO> entityClass, String columnName) {
        addOfficeColumn(TableInfoHelper.getTableInfo(entityClass).getTableName(), columnName);
    }

    public void addOfficeColumn(String tableName, String columnName) {
        officeColumns.put(tableName, columnName);
        tableNames.add(tableName);
    }

    /**
     * 注册"仅本人"范围下用于过滤的负责人字段
     *
     * @param entityClass 实体类
     * @param columnName  负责人字段名，例如 leader_user_id、user_id
     */
    public void addUserColumn(Class<? extends BaseDO> entityClass, String columnName) {
        addUserColumn(TableInfoHelper.getTableInfo(entityClass).getTableName(), columnName);
    }

    public void addUserColumn(String tableName, String columnName) {
        userColumns.put(tableName, columnName);
        tableNames.add(tableName);
    }

}
