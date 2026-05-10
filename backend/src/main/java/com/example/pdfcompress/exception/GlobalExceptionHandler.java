package com.example.pdfcompress.exception;

import com.example.pdfcompress.dto.ApiResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

/**
 * 全局异常处理器，避免异常直接暴露给前端。
 */
@RestControllerAdvice
public class GlobalExceptionHandler {
  private static final Logger LOGGER = LoggerFactory.getLogger(GlobalExceptionHandler.class);

  /**
   * 处理业务参数异常。
   *
   * @param exception 参数异常
   * @return 统一错误响应
   */
  @ExceptionHandler(IllegalArgumentException.class)
  public ResponseEntity<ApiResponse<Void>> handleIllegalArgument(IllegalArgumentException exception) {
    return ResponseEntity.badRequest().body(ApiResponse.<Void>error(exception.getMessage()));
  }

  /**
   * 处理上传大小超限异常。
   *
   * @param exception 上传大小异常
   * @return 统一错误响应
   */
  @ExceptionHandler(MaxUploadSizeExceededException.class)
  public ResponseEntity<ApiResponse<Void>> handleMaxUploadSize(MaxUploadSizeExceededException exception) {
    return ResponseEntity.status(HttpStatus.PAYLOAD_TOO_LARGE)
        .body(ApiResponse.<Void>error("文件超过 100MB 限制"));
  }

  /**
   * 处理请求 JSON 格式异常。
   *
   * @param exception 请求体解析异常
   * @return 统一错误响应
   */
  @ExceptionHandler(HttpMessageNotReadableException.class)
  public ResponseEntity<ApiResponse<Void>> handleMessageNotReadable(HttpMessageNotReadableException exception) {
    return ResponseEntity.badRequest().body(ApiResponse.<Void>error("请求参数格式错误"));
  }

  /**
   * 处理未预期异常。
   *
   * @param exception 未预期异常
   * @return 统一错误响应
   */
  @ExceptionHandler(Exception.class)
  public ResponseEntity<ApiResponse<Void>> handleException(Exception exception) {
    LOGGER.error("Unhandled server exception", exception);
    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
        .body(ApiResponse.<Void>error("服务处理失败，请稍后重试"));
  }
}
