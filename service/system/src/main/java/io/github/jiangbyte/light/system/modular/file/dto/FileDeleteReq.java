package io.github.jiangbyte.light.system.modular.file.dto;

import java.util.List;

import lombok.Data;

/**
 * 文件删除入参。
 */
@Data
public class FileDeleteReq {

    private List<String> ids;
    private String source;
}
