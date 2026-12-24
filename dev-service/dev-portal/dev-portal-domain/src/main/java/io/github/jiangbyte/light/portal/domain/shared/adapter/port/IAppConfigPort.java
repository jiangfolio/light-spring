package io.github.jiangbyte.light.portal.domain.shared.adapter.port;

/**
 * 动态配置读取端口。
 */
public interface IAppConfigPort {

    String getString(String key, String def);

    int getInt(String key, int def);

    boolean getBool(String key, boolean def);
}
