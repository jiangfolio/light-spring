package io.github.jiangbyte.light.portal.trigger.http.file;

import io.github.jiangbyte.light.shared.core.audit.AuditLog;

import cn.dev33.satoken.annotation.SaIgnore;
import io.github.jiangbyte.light.shared.core.response.Result;
import io.github.jiangbyte.light.portal.api.file.IFileSignedApi;
import io.github.jiangbyte.light.portal.api.file.param.FileSignedParam;
import io.github.jiangbyte.light.portal.cases.file.service.IFileSignedCase;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * 签名 URL 直通接口（承接 LocalObjectStorage.signUrl 生成的地址，凭 HMAC 签名访问，无需登录态）。
 */
@SaIgnore
@Tag(name = "签名 URL 直通接口（承接 LocalObjectStorage.signUrl 生成的地址，凭 HMAC 签名访问，无需登录态）")
@RestController
@RequestMapping("/api/v1/file/signed")
@RequiredArgsConstructor
@AuditLog(module = "文件")
public class FileSignedController implements IFileSignedApi {

    private final IFileSignedCase fileSignedCase;

    /**
     * PUT /api/v1/file/signed：签名上传（分片或通用对象）。
     */
    @Override
    @AuditLog(
            module = "文件",
            name = "put",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "文件：put",
            failSummary = "文件：put失败：#{#safeError}")
    @Operation(summary = "签名上传（分片或通用对象）")
    @PutMapping
    public Result<Void> put(
            FileSignedParam query,
            @RequestBody byte[] body) {
        return fileSignedCase.put(
                query.getKey(), query.getExpires(), query.getMethod(), query.getSig(), body);
    }

    /**
     * GET /api/v1/file/signed：签名下载。
     */
    @Override
    @AuditLog(
            module = "文件",
            name = "get",
            query = true,
            category = AuditLog.Category.OPERATION,
            summary = "文件：get",
            failSummary = "文件：get失败：#{#safeError}")
    @Operation(summary = "签名下载")
    @GetMapping
    public ResponseEntity<Resource> get(FileSignedParam query) {
        return fileSignedCase.get(
                query.getKey(), query.getExpires(), query.getMethod(), query.getSig());
    }
}
