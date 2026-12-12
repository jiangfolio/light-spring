package io.github.jiangbyte.light.system.trigger.http.file;

import io.github.jiangbyte.light.types.response.ApiResponse;
import io.github.jiangbyte.light.system.api.file.IFileHeadApi;
import io.github.jiangbyte.light.system.api.file.dto.FileHeadResp;
import io.github.jiangbyte.light.system.cases.file.service.IFileHeadCase;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 文件元信息接口。
 */
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class FileHeadController implements IFileHeadApi {

    private final IFileHeadCase fileHeadCase;

    /**
     * GET /api/v1/file/head：查询文件元信息。
     */
    @Override
    @GetMapping("/file/head")
    public ApiResponse<FileHeadResp> head(@RequestParam(name = "key") String key) {
        return ApiResponse.ok(fileHeadCase.head(key));
    }
}
