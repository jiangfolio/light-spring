package io.github.jiangbyte.light.portal.trigger.http.file;

import cn.dev33.satoken.annotation.SaCheckLogin;
import io.github.jiangbyte.light.types.response.ApiResponse;
import io.github.jiangbyte.light.portal.api.file.IFileUploadApi;
import io.github.jiangbyte.light.portal.api.file.dto.FilePutPartResp;
import io.github.jiangbyte.light.portal.api.file.dto.FileUploadAbortReq;
import io.github.jiangbyte.light.portal.api.file.dto.FileUploadCompleteReq;
import io.github.jiangbyte.light.portal.api.file.dto.FileUploadCompleteResp;
import io.github.jiangbyte.light.portal.api.file.dto.FileUploadInitReq;
import io.github.jiangbyte.light.portal.api.file.dto.FileUploadInitResp;
import io.github.jiangbyte.light.portal.api.file.dto.FileUploadPartUrlReq;
import io.github.jiangbyte.light.portal.api.file.dto.FileUploadPartUrlResp;
import io.github.jiangbyte.light.portal.api.file.dto.FileUploadPartsResp;
import io.github.jiangbyte.light.portal.cases.file.service.IFileUploadCase;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 门户分片上传接口：init / abort / complete / part(PUT) / part/url / parts（均需登录）。
 */
@RestController
@RequestMapping("/api/v1/file/upload")
@SaCheckLogin(type = "portal")
@RequiredArgsConstructor
public class FileUploadController implements IFileUploadApi {

    private final IFileUploadCase fileUploadCase;

    /**
     * POST /api/v1/file/upload/init：初始化分片上传。
     */
    @Override
    @PostMapping("/init")
    public ApiResponse<FileUploadInitResp> init(@RequestBody FileUploadInitReq req) {
        return ApiResponse.ok(fileUploadCase.init(req));
    }

    /**
     * POST /api/v1/file/upload/abort：取消分片上传。
     */
    @Override
    @PostMapping("/abort")
    public ApiResponse<Void> abort(@RequestBody FileUploadAbortReq req) {
        fileUploadCase.abort(req);
        return ApiResponse.ok();
    }

    /**
     * POST /api/v1/file/upload/complete：完成分片上传。
     */
    @Override
    @PostMapping("/complete")
    public ApiResponse<FileUploadCompleteResp> complete(@RequestBody FileUploadCompleteReq req) {
        return ApiResponse.ok(fileUploadCase.complete(req));
    }

    /**
     * PUT /api/v1/file/upload/part：直传分片（请求体为二进制）。
     */
    @Override
    @PutMapping("/part")
    public ApiResponse<FilePutPartResp> putPart(
            @RequestParam(name = "key") String key,
            @RequestParam(name = "upload_id") String uploadId,
            @RequestParam(name = "part_number") String partNumber,
            @RequestBody byte[] body) {
        return ApiResponse.ok(fileUploadCase.putPart(key, uploadId, partNumber, body));
    }

    /**
     * POST /api/v1/file/upload/part/url：获取分片签名上传 URL。
     */
    @Override
    @PostMapping("/part/url")
    public ApiResponse<FileUploadPartUrlResp> partUrl(@RequestBody FileUploadPartUrlReq req) {
        return ApiResponse.ok(fileUploadCase.partUrl(req));
    }

    /**
     * GET /api/v1/file/upload/parts：已上传分片列表。
     */
    @Override
    @GetMapping("/parts")
    public ApiResponse<FileUploadPartsResp> parts(
            @RequestParam(name = "object_key") String objectKey,
            @RequestParam(name = "upload_id") String uploadId) {
        return ApiResponse.ok(fileUploadCase.listParts(objectKey, uploadId));
    }
}
