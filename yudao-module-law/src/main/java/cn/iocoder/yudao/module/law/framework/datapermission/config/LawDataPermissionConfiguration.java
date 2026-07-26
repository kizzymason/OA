package cn.iocoder.yudao.module.law.framework.datapermission.config;

import cn.iocoder.yudao.module.law.framework.datapermission.core.LawDataScopeProvider;
import cn.iocoder.yudao.module.law.framework.datapermission.core.LawOfficeDataPermissionRule;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 律所数据权限的配置类
 *
 * 在此登记所有需要做【分所隔离】的业务表。
 *
 * <p>注意：以下几类表<b>刻意不做</b>分所隔离，改由 Service 层按业务语义控制：
 * <ul>
 *     <li>law_office：分所树本身，需要能看到上下级结构</li>
 *     <li>law_flow_definition / law_flow_node：流程定义支持"全所通用 + 指定分所"，由 office_ids 字段匹配</li>
 *     <li>law_flow_task / law_flow_record：审批任务按审批人过滤，跨分所协同审批时总所审批人需能看到分所单据</li>
 *     <li>law_notice / law_notice_read：通知支持"全所 / 指定分所"发布范围，由 scope 字段控制</li>
 *     <li>law_conflict_rule / law_fin_subject：全所统一的规则与科目基础档案</li>
 *     <li>各类子表（当事人、成员、明细、分录等）：随主表一并受控，避免重复过滤影响性能</li>
 * </ul>
 *
 * @author 芋道源码
 */
@Configuration(proxyBeanMethods = false)
public class LawDataPermissionConfiguration {

    @Bean
    public LawOfficeDataPermissionRule lawOfficeDataPermissionRule(LawDataScopeProvider dataScopeProvider) {
        LawOfficeDataPermissionRule rule = new LawOfficeDataPermissionRule(dataScopeProvider);

        // ========== 案件与利冲 ==========
        rule.addOfficeColumn("law_case", "office_id");
        rule.addUserColumn("law_case", "leader_user_id"); // 仅本人 => 我主办的案件
        rule.addOfficeColumn("law_case_task", "office_id");
        rule.addUserColumn("law_case_task", "assignee_user_id");
        rule.addOfficeColumn("law_case_schedule", "office_id");
        rule.addUserColumn("law_case_schedule", "owner_user_id");
        rule.addOfficeColumn("law_conflict_check", "office_id");
        rule.addUserColumn("law_conflict_check", "apply_user_id");

        // ========== 客户 ==========
        rule.addOfficeColumn("law_client", "office_id");
        rule.addUserColumn("law_client", "owner_user_id");

        // ========== 文档与知识库 ==========
        rule.addOfficeColumn("law_doc_folder", "office_id");
        rule.addOfficeColumn("law_doc_file", "office_id");
        rule.addUserColumn("law_doc_file", "owner_user_id");
        rule.addOfficeColumn("law_knowledge_article", "office_id");
        rule.addUserColumn("law_knowledge_article", "author_user_id");

        // ========== 报销与用章 ==========
        rule.addOfficeColumn("law_expense", "office_id");
        rule.addUserColumn("law_expense", "apply_user_id");
        rule.addOfficeColumn("law_seal", "office_id");
        rule.addOfficeColumn("law_seal_apply", "office_id");
        rule.addUserColumn("law_seal_apply", "apply_user_id");
        rule.addOfficeColumn("law_seal_usage", "office_id");

        // ========== 行政人事 ==========
        rule.addOfficeColumn("law_staff", "office_id");
        rule.addUserColumn("law_staff", "user_id");
        rule.addOfficeColumn("law_leave", "office_id");
        rule.addUserColumn("law_leave", "apply_user_id");
        rule.addOfficeColumn("law_travel", "office_id");
        rule.addUserColumn("law_travel", "apply_user_id");
        rule.addOfficeColumn("law_attendance", "office_id");
        rule.addUserColumn("law_attendance", "user_id");

        // ========== 财务会计 ==========
        rule.addOfficeColumn("law_fin_account", "office_id");
        rule.addOfficeColumn("law_fin_voucher", "office_id");
        rule.addOfficeColumn("law_fin_receipt", "office_id");
        rule.addOfficeColumn("law_fin_payment", "office_id");
        rule.addOfficeColumn("law_fin_invoice", "office_id");
        rule.addOfficeColumn("law_fin_settlement", "office_id");
        rule.addUserColumn("law_fin_settlement", "lawyer_user_id");

        // ========== 会议 ==========
        rule.addOfficeColumn("law_meeting", "office_id");

        // ========== 审批流程实例 ==========
        rule.addOfficeColumn("law_flow_instance", "office_id");
        rule.addUserColumn("law_flow_instance", "start_user_id");
        return rule;
    }

}
