package com.example.pdfcompress.dto;

/**
 * PDF 压缩请求参数。
 */
public class PdfCompressRequest {
  private String fileId;
  private Double targetSizeMb;
  private String mode;

  /**
   * 获取文件 ID。
   *
   * @return 文件 ID
   */
  public String getFileId() {
    return fileId;
  }

  /**
   * 设置文件 ID。
   *
   * @param fileId 文件 ID
   */
  public void setFileId(String fileId) {
    this.fileId = fileId;
  }

  /**
   * 获取目标大小。
   *
   * @return 目标 MB 大小
   */
  public Double getTargetSizeMb() {
    return targetSizeMb;
  }

  /**
   * 设置目标大小。
   *
   * @param targetSizeMb 目标 MB 大小
   */
  public void setTargetSizeMb(Double targetSizeMb) {
    this.targetSizeMb = targetSizeMb;
  }

  /**
   * 获取压缩模式。
   *
   * @return normal 或 high
   */
  public String getMode() {
    return mode;
  }

  /**
   * 设置压缩模式。
   *
   * @param mode normal 或 high
   */
  public void setMode(String mode) {
    this.mode = mode;
  }
}
