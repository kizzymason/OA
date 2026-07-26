package cn.iocoder.yudao.module.law.framework.datapermission.core;

import com.alibaba.ttl.TransmittableThreadLocal;

import java.util.concurrent.Callable;

/**
 * 律所分所数据权限的上下文 Holder
 *
 * 典型场景：<b>利益冲突审查必须跨分所全所检索</b>。
 * 律师执业规范中的利益冲突以"律师事务所"为单位判断，而非以分所为单位，
 * 因此利冲检索时需要临时突破分所隔离，检索本租户下所有分所的历史案件当事人。
 * 此时使用 {@link #executeIgnore} 包裹检索逻辑即可。
 *
 * 注意：忽略的仅是"分所（office_id）隔离"，租户（tenant_id）隔离依旧生效，
 * 不同律所之间的数据永远不会互相可见。
 *
 * @author 芋道源码
 */
public class LawOfficeContextHolder {

    /**
     * 是否忽略分所数据权限
     */
    private static final ThreadLocal<Boolean> IGNORE = new TransmittableThreadLocal<Boolean>() {

        @Override
        protected Boolean initialValue() {
            return Boolean.FALSE;
        }

    };

    /**
     * 强制指定的分所编号（用于定时任务、消息消费等无登录用户的场景）
     */
    private static final ThreadLocal<Long> OFFICE_ID = new TransmittableThreadLocal<>();

    public static boolean isIgnore() {
        return Boolean.TRUE.equals(IGNORE.get());
    }

    public static void setIgnore(Boolean ignore) {
        IGNORE.set(ignore);
    }

    public static Long getOfficeId() {
        return OFFICE_ID.get();
    }

    public static void setOfficeId(Long officeId) {
        OFFICE_ID.set(officeId);
    }

    public static void clear() {
        IGNORE.remove();
        OFFICE_ID.remove();
    }

    /**
     * 忽略分所数据权限，执行对应的逻辑（全所范围）
     *
     * @param runnable 逻辑
     */
    public static void executeIgnore(Runnable runnable) {
        Boolean oldIgnore = IGNORE.get();
        IGNORE.set(Boolean.TRUE);
        try {
            runnable.run();
        } finally {
            IGNORE.set(oldIgnore);
        }
    }

    /**
     * 忽略分所数据权限，执行对应的逻辑（全所范围）
     *
     * @param callable 逻辑
     * @return 执行结果
     */
    public static <T> T executeIgnore(Callable<T> callable) {
        Boolean oldIgnore = IGNORE.get();
        IGNORE.set(Boolean.TRUE);
        try {
            return callable.call();
        } catch (Exception e) {
            throw new RuntimeException(e);
        } finally {
            IGNORE.set(oldIgnore);
        }
    }

    /**
     * 指定分所编号，执行对应的逻辑
     *
     * @param officeId 分所编号
     * @param runnable 逻辑
     */
    public static void execute(Long officeId, Runnable runnable) {
        Long oldOfficeId = OFFICE_ID.get();
        OFFICE_ID.set(officeId);
        try {
            runnable.run();
        } finally {
            OFFICE_ID.set(oldOfficeId);
        }
    }

}
