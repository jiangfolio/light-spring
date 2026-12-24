package io.github.jiangbyte.light.system.modular.file.result;

import java.util.List;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 已上传分片列表响应。
 */
@Data
@Schema(description = "已上传分片列表响应")
public class FileUploadPartsResult {

    /**
     * 分片条目（按分片号升序）
     */
    @Schema(description = "分片条目（按分片号升序）")
    private List<FileUploadPartResult> items;
}
