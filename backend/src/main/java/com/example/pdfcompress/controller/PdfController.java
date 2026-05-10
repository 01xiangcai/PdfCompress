package com.example.pdfcompress.controller;

import com.example.pdfcompress.dto.ApiResponse;
import com.example.pdfcompress.dto.PdfCompressRequest;
import com.example.pdfcompress.dto.PdfCompressResponse;
import com.example.pdfcompress.dto.PdfUploadResponse;
import com.example.pdfcompress.service.PdfCompressService;
import com.example.pdfcompress.service.PdfCompressService.CompressServiceResult;
import com.example.pdfcompress.service.PdfStorageService;
import com.example.pdfcompress.service.PdfStorageService.StoredFile;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * PDF 上传、压缩和下载接口控制器。
 */
@RestController
@RequestMapping("/api/pdf")
@CrossOrigin(origins = "*")
public class PdfController {
  private final PdfStorageService storage_service;
  private final PdfCompressService compress_service;

  /**
   * 创建 PDF 控制器。
   *
   * @param storageService 文件存储服务
   * @param compressService 压缩业务服务
   */
  public PdfController(PdfStorageService storageService, PdfCompressService compressService) {
    this.storage_service = storageService;
    this.compress_service = compressService;
  }

  /**
   * 上传 PDF 文件。
   *
   * @param file PDF 文件
   * @return 上传结果
   * @throws IOException 文件保存失败时抛出
   */
  @PostMapping("/upload")
  public ApiResponse<PdfUploadResponse> upload(@RequestParam("file") MultipartFile file) throws IOException {
    return ApiResponse.success(storage_service.saveOrigin(file));
  }

  /**
   * 压缩 PDF 文件。
   *
   * @param request 压缩请求参数
   * @return 压缩结果
   * @throws IOException PDF 处理失败时抛出
   */
  @PostMapping("/compress")
  public ApiResponse<PdfCompressResponse> compress(@RequestBody PdfCompressRequest request) throws IOException {
    CompressServiceResult result = compress_service.compress(request);
    return ApiResponse.success(result.getMessage(), result.getResponse());
  }

  /**
   * 下载压缩后的 PDF 文件。
   *
   * @param compressedFileId 压缩文件 ID
   * @return PDF 文件流响应
   * @throws IOException 文件读取失败时抛出
   */
  @GetMapping("/download/{compressedFileId}")
  public ResponseEntity<InputStreamResource> download(@PathVariable String compressedFileId) throws IOException {
    StoredFile stored_file = storage_service.getCompressed(compressedFileId);
    String encoded_name = URLEncoder.encode(stored_file.getOriginName(), StandardCharsets.UTF_8.name())
        .replace("+", "%20");
    HttpHeaders headers = new HttpHeaders();
    headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + encoded_name);
    headers.setContentType(MediaType.APPLICATION_PDF);
    headers.setContentLength(stored_file.getSize());
    return ResponseEntity.ok()
        .headers(headers)
        .body(new InputStreamResource(Files.newInputStream(stored_file.getPath())));
  }
}
