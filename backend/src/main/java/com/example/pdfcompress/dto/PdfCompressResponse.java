package com.example.pdfcompress.dto;

/**
 * PDF 压缩响应数据。
 */
public class PdfCompressResponse {
  private String compressedFileId;
  private long originSize;
  private long compressedSize;
  private String compressedSizeMb;
  private String compressRate;
  private String downloadUrl;

  /**
   * 创建空压缩响应。
   */
  public PdfCompressResponse() {
  }

  /**
   * 创建压缩响应。
   *
   * @param compressedFileId 压缩文件 ID
   * @param originSize 原始文件字节数
   * @param compressedSize 压缩后文件字节数
   * @param compressedSizeMb 压缩后 MB 大小
   * @param compressRate 压缩率
   * @param downloadUrl 下载地址
   */
  public PdfCompressResponse(String compressedFileId, long originSize, long compressedSize,
      String compressedSizeMb, String compressRate, String downloadUrl) {
    this.compressedFileId = compressedFileId;
    this.originSize = originSize;
    this.compressedSize = compressedSize;
    this.compressedSizeMb = compressedSizeMb;
    this.compressRate = compressRate;
    this.downloadUrl = downloadUrl;
  }

  /**
   * 获取压缩文件 ID。
   *
   * @return 压缩文件 ID
   */
  public String getCompressedFileId() {
    return compressedFileId;
  }

  /**
   * 设置压缩文件 ID。
   *
   * @param compressedFileId 压缩文件 ID
   */
  public void setCompressedFileId(String compressedFileId) {
    this.compressedFileId = compressedFileId;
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
   * 获取压缩后文件大小。
   *
   * @return 压缩后文件字节数
   */
  public long getCompressedSize() {
    return compressedSize;
  }

  /**
   * 设置压缩后文件大小。
   *
   * @param compressedSize 压缩后文件字节数
   */
  public void setCompressedSize(long compressedSize) {
    this.compressedSize = compressedSize;
  }

  /**
   * 获取压缩后 MB 大小。
   *
   * @return 压缩后 MB 大小
   */
  public String getCompressedSizeMb() {
    return compressedSizeMb;
  }

  /**
   * 设置压缩后 MB 大小。
   *
   * @param compressedSizeMb 压缩后 MB 大小
   */
  public void setCompressedSizeMb(String compressedSizeMb) {
    this.compressedSizeMb = compressedSizeMb;
  }

  /**
   * 获取压缩率。
   *
   * @return 压缩率
   */
  public String getCompressRate() {
    return compressRate;
  }

  /**
   * 设置压缩率。
   *
   * @param compressRate 压缩率
   */
  public void setCompressRate(String compressRate) {
    this.compressRate = compressRate;
  }

  /**
   * 获取下载地址。
   *
   * @return 下载地址
   */
  public String getDownloadUrl() {
    return downloadUrl;
  }

  /**
   * 设置下载地址。
   *
   * @param downloadUrl 下载地址
   */
  public void setDownloadUrl(String downloadUrl) {
    this.downloadUrl = downloadUrl;
  }
}
