package io.github.jiangbyte.light.system.modular.file.dto;

import java.util.List;

import lombok.Data;

/**
 * 文件分页响应。
 */
@Data
public class FilePageResp {

    private List<FileInfo> items;
    private String page;
    private String pageSize;
    private String total;
}
