package io.github.jiangbyte.light.system.trigger.http.file;

import io.github.jiangbyte.light.shared.core.audit.AuditLog;

import io.github.jiangbyte.light.shared.core.response.Result;
import io.github.jiangbyte.light.system.api.file.IFileHeadApi;
import io.github.jiangbyte.light.system.api.file.result.FileHeadResult;
import io.github.jiangbyte.light.system.cases.file.service.IFileHeadCase;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;

/**
 * 文件元信息接口。
 */
@Tag(name = "文件元信息接口")
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@AuditLog(module = "文件")
public class FileHeadController implements IFileHeadApi {

    private final IFileHeadCase fileHeadCase;

    /**
     * GET /api/v1/file/head：查询文件元信息。
     */
    @Override
    @AuditLog(
            module = "文件",
            name = "head",
            query = true,
            category = AuditLog.Category.OPERATION,
            summary = "文件：head",
            failSummary = "文件：head失败：#{#safeError}")
    @Operation(summary = "查询文件元信息")
    @GetMapping("/file/head")
    public Result<FileHeadResult> head(@Parameter(description = "对象键") @RequestParam(name = "key") String key) {
        return Result.success(fileHeadCase.head(key));
    }
}
