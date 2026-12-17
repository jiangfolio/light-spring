package io.github.jiangbyte.light.system.modular.file.param;

import lombok.Data;

/**
 * 管理端文件分页查询。
 */
@Data
public class FilePageParam {
    private String source;
    private String original_name;
    private String object_key;
    private String biz_type;
}