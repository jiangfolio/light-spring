package io.github.jiangbyte.light.system.modular.job.enums;

/**
 * 定时任务单次执行结果。
 */
public enum JobRunStatus {

    /** 成功。 */
    SUCCESS("success"),

    /** 失败。 */
    FAIL("fail");

    private final String code;

    JobRunStatus(String code) {
        this.code = code;
    }

    public String code() {
        return code;
    }

    public boolean matches(String raw) {
        return code.equals(raw);
    }
}
