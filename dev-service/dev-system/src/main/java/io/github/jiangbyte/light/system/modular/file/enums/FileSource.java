package io.github.jiangbyte.light.system.modular.file.enums;

/**
 * 文件来源：管理端 sys / 门户 biz。
 */
public enum FileSource {

    SYS("sys"),
    BIZ("biz");

    private final String code;

    FileSource(String code) {
        this.code = code;
    }

    public String code() {
        return code;
    }

    public boolean matches(String raw) {
        return code.equals(raw);
    }

    /**
     * 解析来源；空白按 sys。未知返回 null。
     */
    public static FileSource of(String raw) {
        if (raw == null || raw.isBlank()) {
            return SYS;
        }
        String v = raw.trim().toLowerCase();
        for (FileSource source : values()) {
            if (source.code.equals(v)) {
                return source;
            }
        }
        return null;
    }
}
