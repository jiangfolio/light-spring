package io.github.jiangbyte.light.system.modular.auth.result;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 国密公钥响应。
 */
@Data
public class PublicKeyResult {
    private String publicKey;
}
