package io.github.jiangbyte.light.system.trigger.http.file;

import cn.dev33.satoken.annotation.SaCheckPermission;
import io.github.jiangbyte.light.types.response.ApiResponse;
import io.github.jiangbyte.light.system.types.perm.Perm;
import io.github.jiangbyte.light.system.api.file.IFileUploadApi;
import io.github.jiangbyte.light.system.api.file.result.FilePutPartResult;
import io.github.jiangbyte.light.system.api.file.param.FileUploadAbortParam;
import io.github.jiangbyte.light.system.api.file.param.FileUploadCompleteParam;
import io.github.jiangbyte.light.system.api.file.result.FileUploadCompleteResult;
import io.github.jiangbyte.light.system.api.file.param.FileUploadInitParam;
import io.github.jiangbyte.light.system.api.file.result.FileUploadInitResult;
import io.github.jiangbyte.light.system.api.file.param.FileUploadPartUrlParam;
import io.github.jiangbyte.light.system.api.file.result.FileUploadPartUrlResult;
import io.github.jiangbyte.light.system.api.file.result.FileUploadPartsResult;
import io.github.jiangbyte.light.system.cases.file.service.IFileUploadCase;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 分片上传接口：init / abort / complete / part(PUT) / part/url / parts（契约对齐 admin）。
 */
@RestController
@RequestMapping("/api/v1/file/upload")
@RequiredArgsConstructor
public class FileUploadController implements IFileUploadApi {

    private final IFileUploadCase fileUploadCase;

    @SaCheckPermission(value = Perm.SYSTEM_FILE_UPLOAD, type = "system")
    @Override
    @PostMapping("/init")
    public ApiResponse<FileUploadInitResult> init(@RequestBody FileUploadInitParam req) {
        return ApiResponse.ok(fileUploadCase.init(req));
    }

    @SaCheckPermission(value = Perm.SYSTEM_FILE_UPLOAD, type = "system")
    @Override
    @PostMapping("/abort")
    public ApiResponse<Void> abort(@RequestBody FileUploadAbortParam req) {
        fileUploadCase.abort(req);
        return ApiResponse.ok();
    }

    @SaCheckPermission(value = Perm.SYSTEM_FILE_UPLOAD, type = "system")
    @Override
    @PostMapping("/complete")
    public ApiResponse<FileUploadCompleteResult> complete(@RequestBody FileUploadCompleteParam req) {
        return ApiResponse.ok(fileUploadCase.complete(req));
    }

    @SaCheckPermission(value = Perm.SYSTEM_FILE_UPLOAD, type = "system")
    @Override
    @PutMapping("/part")
    public ApiResponse<FilePutPartResult> putPart(
            @RequestParam(name = "object_key") String objectKey,
            @RequestParam(name = "upload_id") String uploadId,
            @RequestParam(name = "part_number") String partNumber,
            @RequestBody byte[] body) {
        return ApiResponse.ok(fileUploadCase.putPart(objectKey, uploadId, partNumber, body));
    }

    @SaCheckPermission(value = Perm.SYSTEM_FILE_UPLOAD, type = "system")
    @Override
    @PostMapping("/part/url")
    public ApiResponse<FileUploadPartUrlResult> partUrl(@RequestBody FileUploadPartUrlParam req) {
        return ApiResponse.ok(fileUploadCase.partUrl(req));
    }

    @SaCheckPermission(value = Perm.SYSTEM_FILE_UPLOAD, type = "system")
    @Override
    @GetMapping("/parts")
    public ApiResponse<FileUploadPartsResult> parts(
            @RequestParam(name = "object_key") String objectKey,
            @RequestParam(name = "upload_id") String uploadId) {
        return ApiResponse.ok(fileUploadCase.listParts(objectKey, uploadId));
    }
}
