package com.example.pdfcompress.service;

import com.example.pdfcompress.dto.PdfUploadResponse;
import com.example.pdfcompress.util.FileSizeUtil;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

/**
 * PDF 本地文件存储服务。
 */
@Service
public class PdfStorageService {
  private final Path origin_dir;
  private final Path compressed_dir;
  private final long max_upload_bytes;
  private final ConcurrentMap<String, StoredFile> origin_files = new ConcurrentHashMap<String, StoredFile>();
  private final ConcurrentMap<String, StoredFile> compressed_files = new ConcurrentHashMap<String, StoredFile>();

  /**
   * 创建 PDF 存储服务。
   *
   * @param baseDir 本地存储根目录
   * @param maxUploadMb 最大上传 MB 大小
   * @throws IOException 目录创建失败时抛出
   */
  public PdfStorageService(@Value("${pdf.storage.base-dir:upload/pdf}") String baseDir,
      @Value("${pdf.storage.max-upload-mb:100}") long maxUploadMb) throws IOException {
    Path base_path = Paths.get(baseDir).toAbsolutePath().normalize();
    this.origin_dir = base_path.resolve("origin");
    this.compressed_dir = base_path.resolve("compressed");
    this.max_upload_bytes = maxUploadMb * 1024L * 1024L;
    Files.createDirectories(origin_dir);
    Files.createDirectories(compressed_dir);
  }

  /**
   * 保存上传的 PDF 文件。
   *
   * @param file 上传文件
   * @return 上传响应数据
   * @throws IOException 文件保存失败时抛出
   */
  public PdfUploadResponse saveOrigin(MultipartFile file) throws IOException {
    validatePdf(file);
    String file_id = UUID.randomUUID().toString().replace("-", "");
    String origin_name = cleanFileName(file.getOriginalFilename());
    Path target_path = origin_dir.resolve(file_id + ".pdf").normalize();
    try (InputStream input_stream = file.getInputStream()) {
      Files.copy(input_stream, target_path, StandardCopyOption.REPLACE_EXISTING);
    }
    long file_size = Files.size(target_path);
    origin_files.put(file_id, new StoredFile(file_id, origin_name, target_path, file_size));
    return new PdfUploadResponse(file_id, origin_name, file_size, FileSizeUtil.bytesToMbText(file_size));
  }

  /**
   * 根据文件 ID 获取原始文件。
   *
   * @param fileId 文件 ID
   * @return 存储文件信息
   */
  public StoredFile getOrigin(String fileId) {
    StoredFile stored_file = origin_files.get(fileId);
    if (stored_file == null || !Files.exists(stored_file.getPath())) {
      throw new IllegalArgumentException("原始文件不存在或已过期，请重新上传");
    }
    return stored_file;
  }

  /**
   * 生成压缩文件输出路径。
   *
   * @param originName 原始文件名
   * @return 压缩文件目标信息
   */
  public StoredFile prepareCompressed(String originName) {
    String file_id = UUID.randomUUID().toString().replace("-", "");
    String clean_name = cleanFileName(originName);
    String download_name = buildCompressedName(clean_name);
    Path target_path = compressed_dir.resolve(file_id + ".pdf").normalize();
    return new StoredFile(file_id, download_name, target_path, 0L);
  }

  /**
   * 注册压缩后的 PDF 文件。
   *
   * @param storedFile 压缩文件信息
   * @throws IOException 文件读取失败时抛出
   */
  public void registerCompressed(StoredFile storedFile) throws IOException {
    long file_size = Files.size(storedFile.getPath());
    compressed_files.put(storedFile.getFileId(),
        new StoredFile(storedFile.getFileId(), storedFile.getOriginName(), storedFile.getPath(), file_size));
  }

  /**
   * 根据压缩文件 ID 获取压缩文件。
   *
   * @param compressedFileId 压缩文件 ID
   * @return 存储文件信息
   */
  public StoredFile getCompressed(String compressedFileId) {
    StoredFile stored_file = compressed_files.get(compressedFileId);
    if (stored_file == null || !Files.exists(stored_file.getPath())) {
      throw new IllegalArgumentException("压缩文件不存在或已过期，请重新压缩");
    }
    return stored_file;
  }

  /**
   * 校验上传文件是否符合 PDF 规则。
   *
   * @param file 上传文件
   */
  private void validatePdf(MultipartFile file) {
    if (file == null || file.isEmpty()) {
      throw new IllegalArgumentException("请选择 PDF 文件");
    }
    if (file.getSize() > max_upload_bytes) {
      throw new IllegalArgumentException("文件超过 100MB 限制");
    }
    String origin_name = file.getOriginalFilename();
    if (origin_name == null || !origin_name.toLowerCase(Locale.ROOT).endsWith(".pdf")) {
      throw new IllegalArgumentException("仅支持上传 PDF 文件");
    }
    String content_type = file.getContentType();
    if (content_type != null && !content_type.toLowerCase(Locale.ROOT).contains("pdf")) {
      throw new IllegalArgumentException("文件类型必须是 PDF");
    }
  }

  /**
   * 清理文件名中的路径字符。
   *
   * @param fileName 原始文件名
   * @return 安全文件名
   */
  private String cleanFileName(String fileName) {
    if (fileName == null || fileName.trim().isEmpty()) {
      return "document.pdf";
    }
    return Paths.get(fileName).getFileName().toString().replaceAll("[\\\\/:*?\"<>|]", "_");
  }

  /**
   * 构造压缩下载文件名。
   *
   * @param originName 原始文件名
   * @return 压缩下载文件名
   */
  private String buildCompressedName(String originName) {
    String lower_name = originName.toLowerCase(Locale.ROOT);
    if (lower_name.endsWith(".pdf")) {
      return originName.substring(0, originName.length() - 4) + "-compressed.pdf";
    }
    return originName + "-compressed.pdf";
  }

  /**
   * 本地存储文件信息。
   */
  public static class StoredFile {
    private final String file_id;
    private final String origin_name;
    private final Path path;
    private final long size;

    /**
     * 创建本地存储文件信息。
     *
     * @param fileId 文件 ID
     * @param originName 原始或下载文件名
     * @param path 文件路径
     * @param size 文件字节数
     */
    public StoredFile(String fileId, String originName, Path path, long size) {
      this.file_id = fileId;
      this.origin_name = originName;
      this.path = path;
      this.size = size;
    }

    /**
     * 获取文件 ID。
     *
     * @return 文件 ID
     */
    public String getFileId() {
      return file_id;
    }

    /**
     * 获取原始或下载文件名。
     *
     * @return 文件名
     */
    public String getOriginName() {
      return origin_name;
    }

    /**
     * 获取文件路径。
     *
     * @return 文件路径
     */
    public Path getPath() {
      return path;
    }

    /**
     * 获取文件大小。
     *
     * @return 文件字节数
     */
    public long getSize() {
      return size;
    }
  }
}
