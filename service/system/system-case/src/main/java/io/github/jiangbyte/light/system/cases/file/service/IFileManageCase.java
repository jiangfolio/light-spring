package io.github.jiangbyte.light.system.cases.file.service;

import io.github.jiangbyte.light.system.api.file.param.FileDeleteParam;
import io.github.jiangbyte.light.system.api.file.result.FileResult;
import io.github.jiangbyte.light.system.api.file.result.FilePageResult;

/**
 * 管理端文件元数据用例契约：统一分页/详情/删除（source=sys|biz）。
 */
public interface IFileManageCase {

    /**
     * 分页列表：biz 有权限即可看全量；sys 非全局仅看本人上传。
     */
    FilePageResult page(
            Long page,
            Long pageSize,
            String source,
            String originalName,
            String objectKey,
            String bizType);

    /**
     * 详情：sys 非属主且非全局 → 403。
     */
    FileResult detail(String id, String source);

    /**
     * 硬删：删对象存储 + 元数据行（按批，≤1000）。
     */
    void delete(FileDeleteParam req);

    /**
     * 按 id+source 解析 object_key（下载 URL 用）。
     */
    String requireObjectKey(String id, String source);
}
