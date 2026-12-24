package io.github.jiangbyte.light.common.cache;

/**
 * Redis / 缓存键根前缀。业务键一律 {@code app:{域}:...}，避免绑死项目名。
 */
public final class CacheKeys {

    /**
     * 根前缀。
     */
    public static final String ROOT = "app:";

    private CacheKeys() {
    }

    /**
     * 定时任务执行锁。
     */
    public static String jobLock(long jobId) {
        return ROOT + "job:lock:" + jobId;
    }

    /**
     * 防重复提交键。
     */
    public static String noRepeat(String loginType, String subject, String uri, String bodyHash) {
        return ROOT + "norepeat:" + loginType + ":" + subject + ":" + uri + ":" + bodyHash;
    }
}
