package io.github.jiangbyte.light.system.modular.job.enums;

/**
 * 定时任务运行状态。
 */
public enum JobStatus {

    /** 已停止。 */
    STOPPED("stopped"),

    /** 运行中。 */
    RUNNING("running");

    private final String code;

    JobStatus(String code) {
        this.code = code;
    }

    public String code() {
        return code;
    }

    public boolean matches(String raw) {
        return code.equals(raw);
    }
}
