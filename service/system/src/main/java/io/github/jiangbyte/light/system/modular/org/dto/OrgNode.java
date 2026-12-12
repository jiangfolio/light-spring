package io.github.jiangbyte.light.system.modular.org.dto;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

/**
 * 组织树节点。
 */
@Data
public class OrgNode {
    private String id;
    private String parentId;
    private String name;
    private String code;
    private String sort;
    private String status;
    private String createdBy;
    private String updatedBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<OrgNode> children;
}
