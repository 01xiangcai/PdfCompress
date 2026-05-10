package com.example.pdfcompress;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * PDF 压缩工具后端应用入口。
 */
@SpringBootApplication
public class PdfCompressApplication {

  /**
   * 启动 Spring Boot 应用。
   *
   * @param args 命令行参数
   */
  public static void main(String[] args) {
    SpringApplication.run(PdfCompressApplication.class, args);
  }
}
