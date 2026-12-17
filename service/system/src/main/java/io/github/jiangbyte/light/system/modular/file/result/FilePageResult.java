package io.github.jiangbyte.light.system.modular.file.result;

import java.util.List;

import lombok.Data;

/**
 * 文件分页响应。
 */
@Data
public class FilePageResult {

    private List<FileResult> items;
    private Long page;
    private Long pageSize;
    private Long total;
}
