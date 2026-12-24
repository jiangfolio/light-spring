package io.github.jiangbyte.light.system.modular.job.enums;

/**
 * 定时任务触发类型。
 */
public enum JobTriggerType {

    /** Cron 调度。 */
    CRON("cron"),

    /** 手动立即执行。 */
    MANUAL("manual");

    private final String code;

    JobTriggerType(String code) {
        this.code = code;
    }

    public String code() {
        return code;
    }

    public boolean matches(String raw) {
        return code.equals(raw);
    }
}
