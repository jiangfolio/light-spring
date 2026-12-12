package io.github.jiangbyte.light.system.modular.auth.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 国密公钥响应。
 */
@Data
public class PublicKeyResp {
    private String publicKey;
}
