package com.example.pdfcompress.dto;

/**
 * PDF 上传响应数据。
 */
public class PdfUploadResponse {
  private String fileId;
  private String originName;
  private long originSize;
  private String originSizeMb;

  /**
   * 创建空上传响应。
   */
  public PdfUploadResponse() {
  }

  /**
   * 创建上传响应。
   *
   * @param fileId 文件 ID
   * @param originName 原始文件名
   * @param originSize 原始文件字节数
   * @param originSizeMb 原始文件 MB 大小
   */
  public PdfUploadResponse(String fileId, String originName, long originSize, String originSizeMb) {
    this.fileId = fileId;
    this.originName = originName;
    this.originSize = originSize;
    this.originSizeMb = originSizeMb;
  }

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
   * 获取原始文件名。
   *
   * @return 原始文件名
   */
  public String getOriginName() {
    return originName;
  }

  /**
   * 设置原始文件名。
   *
   * @param originName 原始文件名
   */
  public void setOriginName(String originName) {
    this.originName = originName;
  }

  /**
   * 获取原始文件大小。
   *
   * @return 原始文件字节数
   */
  public long getOriginSize() {
    return originSize;
  }

  /**
   * 设置原始文件大小。
   *
   * @param originSize 原始文件字节数
   */
  public void setOriginSize(long originSize) {
    this.originSize = originSize;
  }

  /**
   * 获取原始文件 MB 大小。
   *
   * @return 原始文件 MB 大小
   */
  public String getOriginSizeMb() {
    return originSizeMb;
  }

  /**
   * 设置原始文件 MB 大小。
   *
   * @param originSizeMb 原始文件 MB 大小
   */
  public void setOriginSizeMb(String originSizeMb) {
    this.originSizeMb = originSizeMb;
  }
}
