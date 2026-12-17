package io.github.jiangbyte.light.system.api.file.param;

import java.util.List;

import lombok.Data;

/**
 * 文件删除入参。
 */
@Data
public class FileDeleteParam {

    private List<Long> ids;
    private String source;
}
