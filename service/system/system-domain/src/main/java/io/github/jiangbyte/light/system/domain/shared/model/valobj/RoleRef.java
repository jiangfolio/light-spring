package io.github.jiangbyte.light.system.domain.shared.model.valobj;

/**
 * 角色引用（跨上下文传递角色身份/编码/数据范围，避免依赖各自领域实体）。
 */
public record RoleRef(Long id, String code, Integer dataScope) {}
