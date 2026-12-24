package io.github.jiangbyte.light.system.modular.file.param;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 完成分片上传入参中的单个分片声明。
 */
@Data
@Schema(description = "完成分片上传入参中的单个分片声明")
public class FileUploadCompletePartParam {

    /**
     * 分片号（数字字符串）
     */
    @Schema(description = "分片号（数字字符串）")
    private Long partNumber;

    /**
     * 分片大小（字节，数字字符串，可空；S3 完成时参与交叉校验）
     */
    @Schema(description = "分片大小（字节，数字字符串，可空；S3 完成时参与交叉校验）")
    private String size;

    /**
     * 客户端计算的分片 SHA-256（可空，提供时参与校验）
     */
    @Schema(description = "客户端计算的分片 SHA-256（可空，提供时参与校验）")
    private String sha256;

    /**
     * 分片 ETag（S3 直传后由对象存储返回，可空；提供时参与交叉校验）
     */
    @Schema(description = "分片 ETag（S3 直传后由对象存储返回，可空；提供时参与交叉校验）")
    private String etag;
}
