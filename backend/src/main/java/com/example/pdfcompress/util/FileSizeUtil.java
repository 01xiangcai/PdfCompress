package com.example.pdfcompress.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 文件大小格式化工具。
 */
public final class FileSizeUtil {

  private FileSizeUtil() {
  }

  /**
   * 将字节数格式化为 MB 字符串。
   *
   * @param bytes 文件字节数
   * @return 保留两位小数的 MB 字符串
   */
  public static String bytesToMbText(long bytes) {
    BigDecimal mb = BigDecimal.valueOf(bytes)
        .divide(BigDecimal.valueOf(1024L * 1024L), 2, RoundingMode.HALF_UP);
    return mb.toPlainString();
  }

  /**
   * 将 MB 转换为字节数。
   *
   * @param mb MB 大小
   * @return 字节数
   */
  public static long mbToBytes(double mb) {
    return BigDecimal.valueOf(mb)
        .multiply(BigDecimal.valueOf(1024L * 1024L))
        .longValue();
  }

  /**
   * 计算压缩率。
   *
   * @param originSize 原始文件字节数
   * @param compressedSize 压缩后文件字节数
   * @return 压缩率百分比文本
   */
  public static String compressRateText(long originSize, long compressedSize) {
    if (originSize <= 0) {
      return "0.00%";
    }
    BigDecimal rate = BigDecimal.valueOf(originSize - compressedSize)
        .multiply(BigDecimal.valueOf(100))
        .divide(BigDecimal.valueOf(originSize), 2, RoundingMode.HALF_UP);
    if (rate.compareTo(BigDecimal.ZERO) < 0) {
      rate = BigDecimal.ZERO;
    }
    return rate.toPlainString() + "%";
  }
}
