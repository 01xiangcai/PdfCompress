package com.example.pdfcompress.service;

import com.example.pdfcompress.dto.PdfCompressRequest;
import com.example.pdfcompress.dto.PdfCompressResponse;
import com.example.pdfcompress.service.PdfStorageService.StoredFile;
import com.example.pdfcompress.util.FileSizeUtil;
import com.example.pdfcompress.util.PdfCompressUtil;
import java.io.IOException;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * PDF 压缩业务服务。
 */
@Service
public class PdfCompressService {
  private final PdfStorageService storage_service;

  /**
   * 创建 PDF 压缩业务服务。
   *
   * @param storageService 文件存储服务
   */
  public PdfCompressService(PdfStorageService storageService) {
    this.storage_service = storageService;
  }

  /**
   * 执行 PDF 压缩。
   *
   * @param request 压缩请求参数
   * @return 压缩响应数据和提示信息
   * @throws IOException PDF 文件处理失败时抛出
   */
  public CompressServiceResult compress(PdfCompressRequest request) throws IOException {
    validateRequest(request);
    StoredFile origin_file = storage_service.getOrigin(request.getFileId());
    StoredFile compressed_file = storage_service.prepareCompressed(origin_file.getOriginName());
    long target_bytes = FileSizeUtil.mbToBytes(request.getTargetSizeMb());

    PdfCompressUtil.CompressResult result = PdfCompressUtil.compress(
        origin_file.getPath(), compressed_file.getPath(), target_bytes, request.getMode());
    storage_service.registerCompressed(compressed_file);

    String message = result.isReachedTarget()
        ? "success"
        : "已完成压缩，但该 PDF 可能以文本为主或图片已压缩，未能低于目标大小";
    PdfCompressResponse response = new PdfCompressResponse(
        compressed_file.getFileId(),
        origin_file.getSize(),
        result.getCompressedSize(),
        FileSizeUtil.bytesToMbText(result.getCompressedSize()),
        FileSizeUtil.compressRateText(origin_file.getSize(), result.getCompressedSize()),
        "/api/pdf/download/" + compressed_file.getFileId());
    return new CompressServiceResult(message, response);
  }

  /**
   * 校验压缩请求参数。
   *
   * @param request 压缩请求参数
   */
  private void validateRequest(PdfCompressRequest request) {
    if (request == null) {
      throw new IllegalArgumentException("压缩参数不能为空");
    }
    if (!StringUtils.hasText(request.getFileId())) {
      throw new IllegalArgumentException("fileId 不能为空");
    }
    if (request.getTargetSizeMb() == null || request.getTargetSizeMb() <= 0) {
      throw new IllegalArgumentException("目标大小必须大于 0MB");
    }
    if (!"normal".equalsIgnoreCase(request.getMode()) && !"high".equalsIgnoreCase(request.getMode())) {
      throw new IllegalArgumentException("压缩模式仅支持 normal 或 high");
    }
  }

  /**
   * 压缩服务结果。
   */
  public static class CompressServiceResult {
    private final String message;
    private final PdfCompressResponse response;

    /**
     * 创建压缩服务结果。
     *
     * @param message 响应消息
     * @param response 压缩响应数据
     */
    public CompressServiceResult(String message, PdfCompressResponse response) {
      this.message = message;
      this.response = response;
    }

    /**
     * 获取响应消息。
     *
     * @return 响应消息
     */
    public String getMessage() {
      return message;
    }

    /**
     * 获取压缩响应数据。
     *
     * @return 压缩响应数据
     */
    public PdfCompressResponse getResponse() {
      return response;
    }
  }
}
