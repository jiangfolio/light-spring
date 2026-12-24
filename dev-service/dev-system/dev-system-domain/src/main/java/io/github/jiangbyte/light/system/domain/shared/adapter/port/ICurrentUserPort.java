package io.github.jiangbyte.light.system.domain.shared.adapter.port;

/**
 * 当前登录用户端口：屏蔽 Sa-Token 细节。
 */
public interface ICurrentUserPort {

    /** 当前登录用户 ID。 */
    long userId();
}
