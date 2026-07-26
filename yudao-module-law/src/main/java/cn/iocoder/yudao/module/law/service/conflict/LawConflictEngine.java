package cn.iocoder.yudao.module.law.service.conflict;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.enums.CommonStatusEnum;
import cn.iocoder.yudao.module.law.dal.dataobject.cases.LawCaseDO;
import cn.iocoder.yudao.module.law.dal.dataobject.cases.LawCasePartyDO;
import cn.iocoder.yudao.module.law.dal.dataobject.client.LawClientDO;
import cn.iocoder.yudao.module.law.dal.dataobject.conflict.LawConflictCheckItemDO;
import cn.iocoder.yudao.module.law.dal.dataobject.conflict.LawConflictRuleDO;
import cn.iocoder.yudao.module.law.dal.dataobject.office.LawOfficeDO;
import cn.iocoder.yudao.module.law.dal.mysql.cases.LawCaseMapper;
import cn.iocoder.yudao.module.law.dal.mysql.cases.LawCasePartyMapper;
import cn.iocoder.yudao.module.law.dal.mysql.client.LawClientMapper;
import cn.iocoder.yudao.module.law.dal.mysql.conflict.LawConflictRuleMapper;
import cn.iocoder.yudao.module.law.dal.mysql.office.LawOfficeMapper;
import cn.iocoder.yudao.module.law.enums.cases.LawCaseStatusEnum;
import cn.iocoder.yudao.module.law.enums.conflict.LawConflictLevelEnum;
import cn.iocoder.yudao.module.law.enums.conflict.LawConflictRuleTypeEnum;
import cn.iocoder.yudao.module.law.enums.conflict.LawPartyRoleEnum;
import cn.iocoder.yudao.module.law.framework.datapermission.core.LawOfficeContextHolder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.*;

import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertMap;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertSet;

/**
 * 利益冲突检索引擎
 *
 * <h3>为什么必须跨分所检索</h3>
 * 《律师执业行为规范》中的利益冲突以<b>律师事务所</b>为判断单位，而非以分所为单位。
 * 上海分所若代理了 A 公司起诉 B 公司，北京分所就不得再接受 B 公司在同一纠纷中的委托，
 * 否则整所面临执业处分与赔偿风险。因此本引擎在检索时通过
 * {@link LawOfficeContextHolder#executeIgnore} 临时突破分所隔离，检索本租户下所有分所的历史当事人；
 * 但租户隔离依旧生效，不同律所之间绝不互通。
 *
 * <h3>匹配策略（按可靠度降序）</h3>
 * <ol>
 *     <li><b>证件号 / 统一社会信用代码精确匹配</b>：同一主体的最强证据，匹配度 100</li>
 *     <li><b>归一化名称匹配</b>：消除空格、括号、组织形式后缀差异后等值匹配</li>
 *     <li><b>法院案号匹配</b>：本所已在同一案号中代理另一方，属禁止级冲突</li>
 *     <li><b>黑名单匹配</b>：当事人已被本所列入黑名单</li>
 * </ol>
 *
 * @author 芋道源码
 */
@Component
@Slf4j
public class LawConflictEngine {

    /**
     * 名称匹配的最小长度，低于该长度的名称（如"李"）不参与名称匹配，避免海量误报
     */
    private static final int DEFAULT_MIN_NAME_LENGTH = 2;

    /**
     * 匹配方式：证件号精确
     */
    public static final Integer MATCH_TYPE_ID_NUMBER = 1;
    /**
     * 匹配方式：名称完全一致
     */
    public static final Integer MATCH_TYPE_NAME_EXACT = 2;
    /**
     * 匹配方式：归一化名称一致
     */
    public static final Integer MATCH_TYPE_NAME_NORMALIZED = 3;
    /**
     * 匹配方式：同一法院案号
     */
    public static final Integer MATCH_TYPE_COURT_CASE_NO = 4;

    @Resource
    private LawCasePartyMapper casePartyMapper;
    @Resource
    private LawCaseMapper caseMapper;
    @Resource
    private LawClientMapper clientMapper;
    @Resource
    private LawConflictRuleMapper conflictRuleMapper;
    @Resource
    private LawOfficeMapper officeMapper;

    /**
     * 执行利益冲突检索
     *
     * @param checkId     审查单编号
     * @param parties     本次案件的当事人列表
     * @param courtCaseNo 法院案号，可为空
     * @return 检索结果
     */
    public LawConflictResult check(Long checkId, List<LawCasePartyDO> parties, String courtCaseNo) {
        long startMillis = System.currentTimeMillis();
        // 跨分所全所检索：利冲以律师事务所为单位判断
        LawConflictResult result = LawOfficeContextHolder.executeIgnore(
                () -> doCheck(checkId, parties, courtCaseNo));
        result.setCost(System.currentTimeMillis() - startMillis);
        log.info("[check][利冲审查({}) 当事人({}人) 命中({}条) 最高风险({}) 耗时({}ms)]",
                checkId, parties.size(), result.getItems().size(), result.getRiskLevel(), result.getCost());
        return result;
    }

    private LawConflictResult doCheck(Long checkId, List<LawCasePartyDO> parties, String courtCaseNo) {
        LawConflictResult result = new LawConflictResult();
        result.setItems(new ArrayList<>());
        result.setRiskLevel(LawConflictLevelEnum.NONE.getLevel());
        if (CollUtil.isEmpty(parties)) {
            return result;
        }
        // 0. 加载规则配置（律所可自定义每条规则的风险等级与拦截策略）
        Map<Integer, LawConflictRuleDO> ruleMap = convertMap(
                conflictRuleMapper.selectListByStatus(CommonStatusEnum.ENABLE.getStatus()),
                LawConflictRuleDO::getRuleType);
        result.setScanCount(Math.toIntExact(
                ObjUtil.defaultIfNull(casePartyMapper.selectCountWithCase(), 0L)));

        // 1. 组织检索键
        Set<String> idNumbers = new HashSet<>();
        Set<String> creditCodes = new HashSet<>();
        Set<String> normalizedNames = new HashSet<>();
        for (LawCasePartyDO party : parties) {
            if (StrUtil.isNotBlank(party.getIdNumber())) {
                idNumbers.add(party.getIdNumber());
            }
            if (StrUtil.isNotBlank(party.getCreditCode())) {
                creditCodes.add(party.getCreditCode());
            }
            String normalized = party.getNameNormalized();
            if (StrUtil.isNotBlank(normalized) && normalized.length() >= DEFAULT_MIN_NAME_LENGTH) {
                normalizedNames.add(normalized);
            }
        }

        // 2. 检索历史当事人（全所范围）
        List<LawCasePartyDO> hitParties = new ArrayList<>();
        Map<Long, Integer> matchTypeMap = new HashMap<>(); // 命中当事人 => 匹配方式
        if (CollUtil.isNotEmpty(idNumbers)) {
            casePartyMapper.selectListByIdNumbers(idNumbers).forEach(item -> {
                hitParties.add(item);
                matchTypeMap.put(item.getId(), MATCH_TYPE_ID_NUMBER);
            });
        }
        if (CollUtil.isNotEmpty(creditCodes)) {
            casePartyMapper.selectListByCreditCodes(creditCodes).forEach(item -> {
                if (!matchTypeMap.containsKey(item.getId())) {
                    hitParties.add(item);
                    matchTypeMap.put(item.getId(), MATCH_TYPE_ID_NUMBER);
                }
            });
        }
        if (CollUtil.isNotEmpty(normalizedNames)) {
            casePartyMapper.selectListByNormalizedNames(normalizedNames).forEach(item -> {
                if (!matchTypeMap.containsKey(item.getId())) {
                    hitParties.add(item);
                    matchTypeMap.put(item.getId(), MATCH_TYPE_NAME_NORMALIZED);
                }
            });
        }

        // 3. 加载命中当事人所属案件与分所，用于生成可读的冲突说明
        Map<Long, LawCaseDO> caseMap = loadCaseMap(hitParties);
        Map<Long, LawOfficeDO> officeMap = loadOfficeMap(caseMap.values());

        // 4. 逐对比对，生成命中明细
        for (LawCasePartyDO source : parties) {
            for (LawCasePartyDO target : hitParties) {
                LawConflictCheckItemDO item = buildItem(checkId, source, target,
                        matchTypeMap.get(target.getId()), caseMap, officeMap, ruleMap);
                if (item != null) {
                    result.getItems().add(item);
                    result.setRiskLevel(LawConflictLevelEnum.max(result.getRiskLevel(), item.getRiskLevel()));
                }
            }
        }

        // 5. 同一法院案号：本所已代理该案其他当事人 —— 禁止级
        checkSameCourtCase(checkId, courtCaseNo, parties, officeMap, ruleMap, result);

        // 6. 黑名单校验
        checkBlacklist(checkId, parties, normalizedNames, ruleMap, result);

        // 7. 按风险等级、匹配度排序，高风险优先展示
        result.getItems().sort(Comparator
                .comparing(LawConflictCheckItemDO::getRiskLevel, Comparator.reverseOrder())
                .thenComparing(LawConflictCheckItemDO::getMatchScore, Comparator.reverseOrder()));
        return result;
    }

    private Map<Long, LawCaseDO> loadCaseMap(List<LawCasePartyDO> hitParties) {
        Set<Long> caseIds = convertSet(hitParties, LawCasePartyDO::getCaseId, Objects::nonNull);
        if (CollUtil.isEmpty(caseIds)) {
            return Collections.emptyMap();
        }
        return convertMap(caseMapper.selectListByIds(caseIds), LawCaseDO::getId);
    }

    private Map<Long, LawOfficeDO> loadOfficeMap(Collection<LawCaseDO> cases) {
        Set<Long> officeIds = convertSet(cases, LawCaseDO::getOfficeId, Objects::nonNull);
        if (CollUtil.isEmpty(officeIds)) {
            return Collections.emptyMap();
        }
        return convertMap(officeMapper.selectByIds(officeIds), LawOfficeDO::getId);
    }

    /**
     * 依据"本次角色 × 历史角色"确定命中的规则类型并生成明细
     */
    private LawConflictCheckItemDO buildItem(Long checkId, LawCasePartyDO source, LawCasePartyDO target,
                                             Integer matchType, Map<Long, LawCaseDO> caseMap,
                                             Map<Long, LawOfficeDO> officeMap,
                                             Map<Integer, LawConflictRuleDO> ruleMap) {
        // 判断两者是否指向同一主体
        int matchScore = calcMatchScore(source, target, matchType);
        if (matchScore <= 0) {
            return null;
        }
        LawConflictRuleTypeEnum ruleType = matchRuleType(source.getPartyRole(), target.getPartyRole());
        if (ruleType == null) {
            return null;
        }
        LawConflictRuleDO rule = ruleMap.get(ruleType.getType());
        // 规则被停用则不产生命中
        if (rule == null && !isBuiltInEnabled(ruleType)) {
            return null;
        }
        Integer riskLevel = rule != null && rule.getRiskLevel() != null
                ? rule.getRiskLevel() : ruleType.getDefaultLevel().getLevel();
        // 无冲突级别（如老客户再次委托）仅作提示，不计入风险
        LawCaseDO targetCase = caseMap.get(target.getCaseId());
        // 规则可配置是否检索已结案案件
        if (rule != null && Boolean.FALSE.equals(rule.getIncludeClosed()) && targetCase != null
                && (LawCaseStatusEnum.isClosed(targetCase.getStatus())
                || ObjUtil.equal(targetCase.getStatus(), LawCaseStatusEnum.ARCHIVED.getStatus()))) {
            return null;
        }
        // 规则可配置检索时间范围
        if (rule != null && rule.getScanMonths() != null && targetCase != null
                && targetCase.getCreateTime() != null
                && targetCase.getCreateTime().isBefore(LocalDateTime.now().minusMonths(rule.getScanMonths()))) {
            return null;
        }
        LawOfficeDO targetOffice = targetCase != null ? officeMap.get(targetCase.getOfficeId()) : null;
        return new LawConflictCheckItemDO()
                .setCheckId(checkId)
                .setRuleType(ruleType.getType())
                .setRuleName(rule != null ? rule.getName() : ruleType.getName())
                .setRiskLevel(riskLevel)
                .setMatchType(matchType)
                .setMatchScore(matchScore)
                .setSourceName(source.getName())
                .setSourceRole(source.getPartyRole())
                .setSourcePartyId(source.getId())
                .setTargetPartyId(target.getId())
                .setTargetName(target.getName())
                .setTargetRole(target.getPartyRole())
                .setTargetCaseId(target.getCaseId())
                .setTargetCaseNo(targetCase != null ? targetCase.getCaseNo() : null)
                .setTargetCaseName(targetCase != null ? targetCase.getName() : null)
                .setTargetCaseStatus(targetCase != null ? targetCase.getStatus() : null)
                .setTargetOfficeId(targetCase != null ? targetCase.getOfficeId() : null)
                .setTargetOfficeName(targetOffice != null ? targetOffice.getName() : null)
                .setTargetLeaderUserId(targetCase != null ? targetCase.getLeaderUserId() : null)
                .setDescription(buildDescription(source, target, targetCase, targetOffice, ruleType));
    }

    /**
     * 计算匹配度：证件号匹配为 100，名称匹配按相似度计算
     */
    private int calcMatchScore(LawCasePartyDO source, LawCasePartyDO target, Integer matchType) {
        if (MATCH_TYPE_ID_NUMBER.equals(matchType)) {
            boolean idMatched = StrUtil.isNotBlank(source.getIdNumber())
                    && StrUtil.equals(source.getIdNumber(), target.getIdNumber());
            boolean creditMatched = StrUtil.isNotBlank(source.getCreditCode())
                    && StrUtil.equals(source.getCreditCode(), target.getCreditCode());
            if (idMatched || creditMatched) {
                return 100;
            }
        }
        return LawNameNormalizer.matchScore(source.getNameNormalized(), target.getNameNormalized());
    }

    /**
     * 角色组合 → 规则类型
     */
    private LawConflictRuleTypeEnum matchRuleType(Integer sourceRole, Integer targetRole) {
        if (sourceRole == null || targetRole == null) {
            return null;
        }
        boolean sourceOurs = LawPartyRoleEnum.isOurs(sourceRole);
        boolean sourceOpposite = LawPartyRoleEnum.isOpposite(sourceRole);
        boolean targetOurs = LawPartyRoleEnum.isOurs(targetRole);
        boolean targetOpposite = LawPartyRoleEnum.isOpposite(targetRole);

        // 本次我方 = 历史对方 → 我方当事人曾是本所案件的对方当事人（禁止级）
        if (sourceOurs && targetOpposite) {
            return LawConflictRuleTypeEnum.OURS_WAS_OPPOSITE;
        }
        // 本次对方 = 历史我方 → 不得代理与现有/历史客户对抗（禁止级）
        if (sourceOpposite && targetOurs) {
            return LawConflictRuleTypeEnum.OPPOSITE_IS_CLIENT;
        }
        // 本次对方 = 历史对方 → 通常无冲突，仅提示
        if (sourceOpposite && targetOpposite) {
            return LawConflictRuleTypeEnum.OPPOSITE_WAS_OPPOSITE;
        }
        // 本次我方 = 历史我方 → 老客户再次委托
        if (sourceOurs && targetOurs) {
            return LawConflictRuleTypeEnum.REPEAT_CLIENT;
        }
        // 关联方冲突
        if (LawPartyRoleEnum.RELATED.getRole().equals(sourceRole)) {
            return targetOpposite ? LawConflictRuleTypeEnum.RELATED_VS_OPPOSITE
                    : LawConflictRuleTypeEnum.OPPOSITE_RELATED_IS_CLIENT;
        }
        // 第三人冲突
        if (LawPartyRoleEnum.THIRD.getRole().equals(sourceRole) && targetOurs) {
            return LawConflictRuleTypeEnum.THIRD_VS_CLIENT;
        }
        return null;
    }

    /**
     * 未在数据库配置规则时，哪些规则默认生效
     *
     * 高风险与禁止级规则默认生效，保证系统"开箱即安全"，不会因未配置而漏检。
     */
    private boolean isBuiltInEnabled(LawConflictRuleTypeEnum ruleType) {
        return ruleType.getDefaultLevel().getLevel() >= LawConflictLevelEnum.MEDIUM.getLevel();
    }

    private String buildDescription(LawCasePartyDO source, LawCasePartyDO target, LawCaseDO targetCase,
                                    LawOfficeDO targetOffice, LawConflictRuleTypeEnum ruleType) {
        StringBuilder sb = new StringBuilder();
        sb.append("本次【").append(LawPartyRoleEnum.getNameByRole(source.getPartyRole())).append("】")
                .append(source.getName()).append("，与");
        if (targetOffice != null) {
            sb.append(targetOffice.getName());
        } else {
            sb.append("本所");
        }
        if (targetCase != null) {
            sb.append("案件【").append(targetCase.getCaseNo()).append(" ").append(targetCase.getName()).append("】");
        }
        sb.append("中的【").append(LawPartyRoleEnum.getNameByRole(target.getPartyRole())).append("】")
                .append(target.getName()).append("为同一主体。");
        sb.append("命中规则：").append(ruleType.getName()).append("。");
        return sb.toString();
    }

    /**
     * 同一法院案号检索：本所若已代理该案的另一方，属绝对禁止的"同案双方代理"
     */
    private void checkSameCourtCase(Long checkId, String courtCaseNo, List<LawCasePartyDO> parties,
                                    Map<Long, LawOfficeDO> officeMap,
                                    Map<Integer, LawConflictRuleDO> ruleMap, LawConflictResult result) {
        if (StrUtil.isBlank(courtCaseNo)) {
            return;
        }
        List<LawCaseDO> sameCases = caseMapper.selectList(LawCaseDO::getCourtCaseNo, courtCaseNo);
        if (CollUtil.isEmpty(sameCases)) {
            return;
        }
        LawConflictRuleTypeEnum ruleType = LawConflictRuleTypeEnum.SAME_CASE_BOTH_SIDE;
        LawConflictRuleDO rule = ruleMap.get(ruleType.getType());
        Integer riskLevel = rule != null && rule.getRiskLevel() != null
                ? rule.getRiskLevel() : ruleType.getDefaultLevel().getLevel();
        Set<Long> sameCaseIds = convertSet(sameCases, LawCaseDO::getId);
        // 查询这些案件中本所代理的委托人
        List<LawCasePartyDO> oursParties = casePartyMapper.selectListByCaseIdsAndRole(
                sameCaseIds, LawPartyRoleEnum.OURS.getRole());
        Map<Long, LawCaseDO> sameCaseMap = convertMap(sameCases, LawCaseDO::getId);
        Set<String> ourNames = convertSet(parties, LawCasePartyDO::getNameNormalized,
                party -> LawPartyRoleEnum.isOurs(party.getPartyRole()));
        for (LawCasePartyDO target : oursParties) {
            // 本所已代理的当事人若与本次委托人是同一人，属正常的同一委托人续办，不算冲突
            if (ourNames.contains(target.getNameNormalized())) {
                continue;
            }
            LawCaseDO targetCase = sameCaseMap.get(target.getCaseId());
            LawOfficeDO targetOffice = targetCase != null ? officeMap.get(targetCase.getOfficeId()) : null;
            LawConflictCheckItemDO item = new LawConflictCheckItemDO()
                    .setCheckId(checkId)
                    .setRuleType(ruleType.getType())
                    .setRuleName(rule != null ? rule.getName() : ruleType.getName())
                    .setRiskLevel(riskLevel)
                    .setMatchType(MATCH_TYPE_COURT_CASE_NO)
                    .setMatchScore(100)
                    .setSourceName(courtCaseNo)
                    .setSourceRole(LawPartyRoleEnum.OURS.getRole())
                    .setTargetPartyId(target.getId())
                    .setTargetName(target.getName())
                    .setTargetRole(target.getPartyRole())
                    .setTargetCaseId(target.getCaseId())
                    .setTargetCaseNo(targetCase != null ? targetCase.getCaseNo() : null)
                    .setTargetCaseName(targetCase != null ? targetCase.getName() : null)
                    .setTargetCaseStatus(targetCase != null ? targetCase.getStatus() : null)
                    .setTargetOfficeId(targetCase != null ? targetCase.getOfficeId() : null)
                    .setTargetOfficeName(targetOffice != null ? targetOffice.getName() : null)
                    .setTargetLeaderUserId(targetCase != null ? targetCase.getLeaderUserId() : null)
                    .setDescription(StrUtil.format(
                            "本所已在同一案号【{}】中代理当事人【{}】，同一案件不得代理双方当事人。",
                            courtCaseNo, target.getName()));
            result.getItems().add(item);
            result.setRiskLevel(LawConflictLevelEnum.max(result.getRiskLevel(), riskLevel));
        }
    }

    /**
     * 黑名单校验：当事人被列入律所黑名单时提示风险
     */
    private void checkBlacklist(Long checkId, List<LawCasePartyDO> parties, Set<String> normalizedNames,
                                Map<Integer, LawConflictRuleDO> ruleMap, LawConflictResult result) {
        if (CollUtil.isEmpty(normalizedNames)) {
            return;
        }
        List<LawClientDO> blacklistClients = clientMapper.selectBlacklistByNames(normalizedNames);
        if (CollUtil.isEmpty(blacklistClients)) {
            return;
        }
        LawConflictRuleTypeEnum ruleType = LawConflictRuleTypeEnum.CLIENT_BLACKLIST;
        LawConflictRuleDO rule = ruleMap.get(ruleType.getType());
        Integer riskLevel = rule != null && rule.getRiskLevel() != null
                ? rule.getRiskLevel() : ruleType.getDefaultLevel().getLevel();
        Map<String, LawClientDO> clientMap = convertMap(blacklistClients, LawClientDO::getNameNormalized);
        for (LawCasePartyDO source : parties) {
            LawClientDO client = clientMap.get(source.getNameNormalized());
            if (client == null) {
                continue;
            }
            result.getItems().add(new LawConflictCheckItemDO()
                    .setCheckId(checkId)
                    .setRuleType(ruleType.getType())
                    .setRuleName(rule != null ? rule.getName() : ruleType.getName())
                    .setRiskLevel(riskLevel)
                    .setMatchType(MATCH_TYPE_NAME_NORMALIZED)
                    .setMatchScore(100)
                    .setSourceName(source.getName())
                    .setSourceRole(source.getPartyRole())
                    .setSourcePartyId(source.getId())
                    .setTargetName(client.getName())
                    .setDescription(StrUtil.format("当事人【{}】处于律所黑名单。原因：{}",
                            source.getName(), StrUtil.blankToDefault(client.getBlacklistReason(), "未填写"))));
            result.setRiskLevel(LawConflictLevelEnum.max(result.getRiskLevel(), riskLevel));
        }
    }

    /**
     * 利冲检索结果
     */
    @lombok.Data
    public static class LawConflictResult {

        /**
         * 命中明细
         */
        private List<LawConflictCheckItemDO> items;
        /**
         * 最高风险等级
         */
        private Integer riskLevel;
        /**
         * 检索覆盖的历史当事人总数
         */
        private Integer scanCount;
        /**
         * 检索耗时（毫秒）
         */
        private Long cost;

    }

}
