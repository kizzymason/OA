package cn.iocoder.yudao.module.law.dal.redis.no;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.LocalDateTimeUtil;
import cn.iocoder.yudao.framework.tenant.core.context.TenantContextHolder;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.time.Duration;

/**
 * 律所单据序号的 Redis DAO
 *
 * 生成形如 <code>BX20260726000001</code> 的单据号：前缀 + 日期 + 6 位日内流水。
 * Redis 自增保证并发下不重号，Key 按租户隔离，避免多租户共用流水。
 *
 * @author 芋道源码
 */
@Repository
public class LawNoRedisDAO {

    /**
     * 利冲审查单
     */
    public static final String CONFLICT_CHECK_NO_PREFIX = "LC";
    /**
     * 案件
     */
    public static final String CASE_NO_PREFIX = "AJ";
    /**
     * 报销单
     */
    public static final String EXPENSE_NO_PREFIX = "BX";
    /**
     * 用章申请
     */
    public static final String SEAL_APPLY_NO_PREFIX = "YZ";
    /**
     * 请假单
     */
    public static final String LEAVE_NO_PREFIX = "QJ";
    /**
     * 出差单
     */
    public static final String TRAVEL_NO_PREFIX = "CC";
    /**
     * 收款单
     */
    public static final String RECEIPT_NO_PREFIX = "SK";
    /**
     * 付款单
     */
    public static final String PAYMENT_NO_PREFIX = "FK";
    /**
     * 开票申请
     */
    public static final String INVOICE_NO_PREFIX = "KP";
    /**
     * 结算单
     */
    public static final String SETTLEMENT_NO_PREFIX = "JS";
    /**
     * 客户编号
     */
    public static final String CLIENT_NO_PREFIX = "KH";

    /**
     * 单据序号的 Redis Key
     *
     * KEY 格式：law:no:{tenantId}:{prefix}{yyyyMMdd}
     */
    private static final String NO_PREFIX = "law:no:%d:%s";

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    /**
     * 生成单据号
     *
     * @param prefix 单据前缀
     * @return 单据号
     */
    public String generate(String prefix) {
        String date = LocalDateTimeUtil.format(LocalDateTime.now(), DatePattern.PURE_DATE_PATTERN);
        Long tenantId = TenantContextHolder.getTenantId();
        String key = String.format(NO_PREFIX, tenantId == null ? 0L : tenantId, prefix + date);
        Long no = stringRedisTemplate.opsForValue().increment(key);
        // 首次生成时设置过期时间，避免历史 Key 长期堆积
        if (no != null && no == 1L) {
            stringRedisTemplate.expire(key, Duration.ofDays(2));
        }
        return prefix + date + String.format("%06d", no == null ? 1 : no);
    }

    /**
     * 生成带分所编码的案件流水号，例如 SH-2026-0001
     *
     * @param officeCode 分所编码
     * @return 案件流水号
     */
    public String generateCaseNo(String officeCode) {
        int year = LocalDateTime.now().getYear();
        Long tenantId = TenantContextHolder.getTenantId();
        String key = String.format(NO_PREFIX, tenantId == null ? 0L : tenantId,
                CASE_NO_PREFIX + officeCode + year);
        Long no = stringRedisTemplate.opsForValue().increment(key);
        if (no != null && no == 1L) {
            stringRedisTemplate.expire(key, Duration.ofDays(400));
        }
        return String.format("%s-%d-%04d", officeCode, year, no == null ? 1 : no);
    }

}
