package io.github.jiangbyte.light.portal.modular.file.result;

import java.util.List;

import lombok.Data;

/**
 * 已上传分片列表响应。
 */
@Data
public class FileUploadPartsResult {

    /**
     * 分片条目（按分片号升序）
     */
    private List<FileUploadPartResult> items;
}
