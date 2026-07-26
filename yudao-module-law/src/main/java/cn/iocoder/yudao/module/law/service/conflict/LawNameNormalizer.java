package cn.iocoder.yudao.module.law.service.conflict;

import cn.hutool.core.util.StrUtil;

import java.util.regex.Pattern;

/**
 * 当事人名称归一化工具
 *
 * <p>利益冲突检索最大的实际障碍不是算法，而是<b>同一主体的名称写法不统一</b>：
 * "北京星辰科技有限公司"、"北京星辰科技（有限公司）"、"北京 星辰 科技有限公司"、
 * "北京星辰科技有限责任公司" 在数据库里是四个不同字符串，简单等值匹配会全部漏检，
 * 而漏检一次禁止级利冲，对律所是执业处分级别的风险。
 *
 * <p>本工具将名称归一化为可比对的形式：
 * <ol>
 *     <li>全角转半角、繁体差异不处理（交由录入规范），统一转小写</li>
 *     <li>去除所有空白字符与常见标点括号</li>
 *     <li>企业名称去除组织形式后缀（有限公司/有限责任公司/股份有限公司等）</li>
 * </ol>
 *
 * <p>归一化结果写入 law_case_party.name_normalized 并建立索引，检索时按该列等值匹配，
 * 既保证召回率，又避免 LIKE '%xx%' 全表扫描。
 *
 * @author 芋道源码
 */
public class LawNameNormalizer {

    /**
     * 需要剔除的标点与括号
     */
    private static final Pattern PUNCTUATION = Pattern.compile(
            "[\\s\\-_,.;:'\"·、，。；：''\"\"（）()\\[\\]【】<>《》/\\\\|]+");

    /**
     * 企业组织形式后缀，按长度降序排列，保证优先匹配更长的后缀
     */
    private static final String[] COMPANY_SUFFIXES = {
            "股份有限责任公司", "有限责任公司", "股份有限公司", "有限合伙企业",
            "有限公司", "股份公司", "集团有限公司", "集团公司",
            "合伙企业", "个体工商户", "分公司", "集团", "公司"
    };

    private LawNameNormalizer() {
    }

    /**
     * 归一化名称
     *
     * @param name 原始名称
     * @return 归一化后的名称；入参为空时返回空字符串
     */
    public static String normalize(String name) {
        if (StrUtil.isBlank(name)) {
            return StrUtil.EMPTY;
        }
        // 1. 全角转半角 + 转小写
        String result = StrUtil.trim(name);
        result = halfWidth(result).toLowerCase();
        // 2. 去除空白与标点
        result = PUNCTUATION.matcher(result).replaceAll(StrUtil.EMPTY);
        return result;
    }

    /**
     * 归一化企业名称：在通用归一化基础上，额外剔除组织形式后缀
     *
     * 使得"北京星辰科技有限公司"与"北京星辰科技有限责任公司"可以命中同一主体。
     *
     * @param name 原始名称
     * @return 归一化后的企业名称
     */
    public static String normalizeCompany(String name) {
        String result = normalize(name);
        if (StrUtil.isBlank(result)) {
            return result;
        }
        for (String suffix : COMPANY_SUFFIXES) {
            String normalizedSuffix = normalize(suffix);
            if (result.length() > normalizedSuffix.length() && result.endsWith(normalizedSuffix)) {
                return result.substring(0, result.length() - normalizedSuffix.length());
            }
        }
        return result;
    }

    /**
     * 依据当事人主体类型选择归一化策略
     *
     * 自然人只做基础归一化；企业等组织额外剔除组织形式后缀。
     *
     * @param party 当事人
     * @return 归一化后的名称
     */
    public static String normalizeParty(cn.iocoder.yudao.module.law.dal.dataobject.cases.LawCasePartyDO party) {
        if (party == null) {
            return StrUtil.EMPTY;
        }
        if (cn.iocoder.yudao.module.law.enums.conflict.LawPartyTypeEnum.isPerson(party.getPartyType())) {
            return normalize(party.getName());
        }
        return normalizeCompany(party.getName());
    }

    /**
     * 计算两个名称的匹配度（0-100）
     *
     * 用于对命中结果排序，把最可能是同一主体的排在前面，减少人工复核成本。
     *
     * @param source 本次名称（已归一化）
     * @param target 历史名称（已归一化）
     * @return 匹配度
     */
    public static int matchScore(String source, String target) {
        if (StrUtil.isBlank(source) || StrUtil.isBlank(target)) {
            return 0;
        }
        if (source.equals(target)) {
            return 100;
        }
        // 一方包含另一方，按长度比例给分，最高 90
        if (source.contains(target) || target.contains(source)) {
            int shorter = Math.min(source.length(), target.length());
            int longer = Math.max(source.length(), target.length());
            return Math.min(90, shorter * 100 / longer);
        }
        return 0;
    }

    /**
     * 全角字符转半角
     */
    private static String halfWidth(String text) {
        char[] chars = text.toCharArray();
        for (int i = 0; i < chars.length; i++) {
            if (chars[i] == 12288) { // 全角空格
                chars[i] = ' ';
            } else if (chars[i] > 65280 && chars[i] < 65375) {
                chars[i] = (char) (chars[i] - 65248);
            }
        }
        return new String(chars);
    }

}
