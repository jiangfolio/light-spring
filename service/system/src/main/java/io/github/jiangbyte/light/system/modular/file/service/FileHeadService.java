package io.github.jiangbyte.light.system.modular.file.service;

import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.DigestUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.github.jiangbyte.light.common.exception.BizException;
import io.github.jiangbyte.light.common.storage.StorageManager;
import io.github.jiangbyte.light.system.modular.file.dto.FileHeadResp;
import io.github.jiangbyte.light.system.modular.file.entity.SysFile;
import io.github.jiangbyte.light.system.modular.file.mapper.SysFileMapper;
import io.github.jiangbyte.light.system.modular.file.model.FileMeta;
import io.github.jiangbyte.light.system.modular.file.model.FileMetaStore;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 文件元信息查询。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FileHeadService {

    private final StorageManager storageManager;
    private final FileMetaStore metaStore;
    private final SysFileMapper sysFileMapper;

    /**
     * 查询文件元信息。
     */
    public FileHeadResp head(String key) {
        // 1. 校验 key 非空；路径安全（穿越、非法字符）由存储层 resolveObject 统一兜底
        if (StrUtil.isBlank(key)) {
            throw BizException.badRequest("key 不能为空");
        }
        // S3：HEAD 对象取大小，merkle/分片数取 sys_file 记录
        if (storageManager.isS3()) {
            var info = storageManager.s3().head(key);
            SysFile row =
                    sysFileMapper.selectOne(
                            new LambdaQueryWrapper<SysFile>().eq(SysFile::getObjectKey, key).last("LIMIT 1"));
            FileHeadResp resp = new FileHeadResp();
            resp.setKey(key);
            resp.setSize(String.valueOf(info.size()));
            resp.setMerkleSha256(row == null ? "" : StrUtil.blankToDefault(row.getMerkleSha256(), ""));
            resp.setChunkCount(
                    row == null || row.getChunkCount() == null ? "0" : String.valueOf(row.getChunkCount()));
            resp.setPublicUrl(storageManager.settings().assemblePublicUrl(key));
            return resp;
        }
        // 2. 对象必须真实存在，缺失按 404 业务码返回
        if (!storageManager.store().exists(key)) {
            throw BizException.of(404, "文件不存在");
        }
        // 3. 优先读取完成上传时落盘的 sidecar 元信息；无 sidecar 时按单分片对象实时计算
        FileHeadResp resp = new FileHeadResp();
        resp.setKey(key);
        Optional<FileMeta> metaOpt = metaStore.find(key);
        if (metaOpt.isPresent()) {
            FileMeta meta = metaOpt.get();
            resp.setSize(String.valueOf(meta.getSize()));
            resp.setMerkleSha256(meta.getMerkleSha256());
            resp.setChunkCount(String.valueOf(meta.getChunkCount()));
        } else {
            resp.setSize(String.valueOf(storageManager.store().size(key)));
            resp.setMerkleSha256(wholeSha256(key));
            resp.setChunkCount("1");
        }
        // 4. 拼接公开访问 URL（仅 access_mode=public 时非空）
        resp.setPublicUrl(storageManager.settings().assemblePublicUrl(key));
        return resp;
    }

    /**
     * 流式计算整个对象内容的 SHA-256（无 sidecar 时的兜底口径，单片即整体摘要）。
     */
    private String wholeSha256(String key) {
        Path path = storageManager.store().resolveObject(key);
        try (InputStream in = Files.newInputStream(path)) {
            return DigestUtil.sha256Hex(in);
        } catch (IOException ex) {
            log.error("计算文件 SHA-256 失败, key={}", key, ex);
            throw BizException.system("计算文件摘要失败");
        }
    }
}
