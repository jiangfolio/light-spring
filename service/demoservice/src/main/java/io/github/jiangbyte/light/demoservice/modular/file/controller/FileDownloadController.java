package io.github.jiangbyte.light.demoservice.modular.file.controller;

import io.github.jiangbyte.light.demoservice.modular.file.service.FileDownloadService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** 文件下载接口（二进制流响应，不走统一 JSON 包络）。 */
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class FileDownloadController {

  private final FileDownloadService fileDownloadService;

  /** GET /api/v1/file/download：下载文件流（附件形态）。 */
  @GetMapping("/file/download")
  public ResponseEntity<Resource> download(@RequestParam(name = "key") String key) {
    return fileDownloadService.stream(key, true);
  }

  /** GET /api/v1/file/public：公开访问文件（内联形态）。 */
  @GetMapping("/file/public")
  public ResponseEntity<Resource> publicFile(@RequestParam(name = "key") String key) {
    return fileDownloadService.stream(key, false);
  }
}
