package io.github.jiangbyte.light.system.modular.auth.result;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 国密公钥响应。
 */
@Data
@Schema(description = "国密公钥响应")
public class PublicKeyResult {
    @Schema(description = "publicKey")
    private String publicKey;
}
