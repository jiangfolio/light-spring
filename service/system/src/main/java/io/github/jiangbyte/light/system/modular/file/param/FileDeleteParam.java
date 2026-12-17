package io.github.jiangbyte.light.system.modular.file.param;

import jakarta.validation.constraints.NotEmpty;

import java.util.List;

import lombok.Data;

/**
 * 文件删除入参。
 */
@Data
public class FileDeleteParam {

    @NotEmpty(message = "ids 不能为空")
    private List<Long> ids;
    private String source;
}
