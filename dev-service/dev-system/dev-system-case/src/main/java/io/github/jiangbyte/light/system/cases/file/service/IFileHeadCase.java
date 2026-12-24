package io.github.jiangbyte.light.system.cases.file.service;

import io.github.jiangbyte.light.system.api.file.result.FileHeadResult;

/**
 * 文件元信息用例契约。
 */
public interface IFileHeadCase {

    /**
     * 查询文件元信息。
     */
    FileHeadResult head(String key);
}
