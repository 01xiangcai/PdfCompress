package com.example.pdfcompress.util;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.apache.pdfbox.cos.COSName;
import org.apache.pdfbox.io.MemoryUsageSetting;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDResources;
import org.apache.pdfbox.pdmodel.graphics.PDXObject;
import org.apache.pdfbox.pdmodel.graphics.form.PDFormXObject;
import org.apache.pdfbox.pdmodel.graphics.image.JPEGFactory;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;

/**
 * 基于 PDFBox 的 PDF 图片资源压缩工具。
 */
public final class PdfCompressUtil {
  private static final int MAX_ROUNDS = 7;

  private PdfCompressUtil() {
  }

  /**
   * 多轮压缩 PDF，并保留最小结果。
   *
   * @param inputPath 原始 PDF 路径
   * @param outputPath 输出 PDF 路径
   * @param targetBytes 目标字节数
   * @param mode 压缩模式，normal 或 high
   * @return 压缩执行结果
   * @throws IOException PDF 读取或写入失败时抛出
   */
  public static CompressResult compress(Path inputPath, Path outputPath, long targetBytes, String mode)
      throws IOException {
    long origin_size = Files.size(inputPath);
    Path best_path = outputPath;
    long best_size = Long.MAX_VALUE;
    boolean reached_target = false;
    int used_rounds = 0;

    for (int round = 0; round < MAX_ROUNDS; round++) {
      used_rounds = round + 1;
      CompressProfile profile = CompressProfile.of(mode, round);
      Path temp_path = outputPath.resolveSibling(outputPath.getFileName().toString() + ".round-" + round + ".tmp");
      compressOnce(inputPath, temp_path, profile);
      long temp_size = Files.size(temp_path);
      if (temp_size < best_size) {
        if (Files.exists(best_path)) {
          Files.delete(best_path);
        }
        Files.move(temp_path, best_path);
        best_size = temp_size;
      } else {
        Files.deleteIfExists(temp_path);
      }
      if (temp_size <= targetBytes) {
        reached_target = true;
        break;
      }
    }

    if (best_size == Long.MAX_VALUE || best_size >= origin_size) {
      Files.copy(inputPath, outputPath, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
      best_size = Files.size(outputPath);
    }
    return new CompressResult(best_size, reached_target, used_rounds);
  }

  /**
   * 按单个压缩参数处理 PDF。
   *
   * @param inputPath 原始 PDF 路径
   * @param outputPath 输出 PDF 路径
   * @param profile 压缩参数
   * @throws IOException PDF 处理失败时抛出
   */
  private static void compressOnce(Path inputPath, Path outputPath, CompressProfile profile) throws IOException {
    try (PDDocument document = PDDocument.load(inputPath.toFile(), MemoryUsageSetting.setupTempFileOnly())) {
      document.setAllSecurityToBeRemoved(true);
      for (PDPage page : document.getPages()) {
        compressResources(document, page.getResources(), profile);
      }
      document.save(outputPath.toFile());
    }
  }

  /**
   * 递归压缩页面或表单中的图片资源。
   *
   * @param document PDF 文档
   * @param resources PDF 资源
   * @param profile 压缩参数
   * @throws IOException 图片读取或写入失败时抛出
   */
  private static void compressResources(PDDocument document, PDResources resources, CompressProfile profile)
      throws IOException {
    if (resources == null) {
      return;
    }
    for (COSName name : resources.getXObjectNames()) {
      PDXObject object = resources.getXObject(name);
      if (object instanceof PDImageXObject) {
        PDImageXObject image = (PDImageXObject) object;
        BufferedImage buffered_image = image.getImage();
        if (buffered_image == null) {
          continue;
        }
        BufferedImage resized_image = resizeImage(buffered_image, profile.getMaxWidth());
        PDImageXObject compressed_image = JPEGFactory.createFromImage(document, resized_image, profile.getQuality());
        resources.put(name, compressed_image);
      } else if (object instanceof PDFormXObject) {
        compressResources(document, ((PDFormXObject) object).getResources(), profile);
      }
    }
  }

  /**
   * 按最大宽度等比缩放图片。
   *
   * @param source 原始图片
   * @param maxWidth 最大宽度
   * @return 缩放后的 RGB 图片
   */
  private static BufferedImage resizeImage(BufferedImage source, int maxWidth) {
    int source_width = source.getWidth();
    int source_height = source.getHeight();
    double scale = source_width > maxWidth ? (double) maxWidth / (double) source_width : 1D;
    int target_width = Math.max(1, (int) Math.round(source_width * scale));
    int target_height = Math.max(1, (int) Math.round(source_height * scale));
    BufferedImage target = new BufferedImage(target_width, target_height, BufferedImage.TYPE_INT_RGB);
    Graphics2D graphics = target.createGraphics();
    try {
      graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
      graphics.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
      graphics.drawImage(source, 0, 0, target_width, target_height, null);
    } finally {
      graphics.dispose();
    }
    return target;
  }

  /**
   * 压缩参数。
   */
  private static class CompressProfile {
    private final float quality;
    private final int max_width;

    /**
     * 创建压缩参数。
     *
     * @param quality JPEG 质量
     * @param maxWidth 图片最大宽度
     */
    private CompressProfile(float quality, int maxWidth) {
      this.quality = quality;
      this.max_width = maxWidth;
    }

    /**
     * 根据模式和轮次生成压缩参数。
     *
     * @param mode 压缩模式
     * @param round 压缩轮次
     * @return 压缩参数
     */
    private static CompressProfile of(String mode, int round) {
      boolean high_mode = "high".equalsIgnoreCase(mode);
      float start_quality = high_mode ? 0.82F : 0.62F;
      float min_quality = high_mode ? 0.50F : 0.28F;
      int start_width = high_mode ? 1800 : 1400;
      int width_step = high_mode ? 180 : 220;
      float quality = Math.max(min_quality, start_quality - round * (high_mode ? 0.06F : 0.07F));
      int max_width = Math.max(720, start_width - round * width_step);
      return new CompressProfile(quality, max_width);
    }

    /**
     * 获取 JPEG 质量。
     *
     * @return JPEG 质量
     */
    private float getQuality() {
      return quality;
    }

    /**
     * 获取图片最大宽度。
     *
     * @return 图片最大宽度
     */
    private int getMaxWidth() {
      return max_width;
    }
  }

  /**
   * 压缩结果。
   */
  public static class CompressResult {
    private final long compressed_size;
    private final boolean reached_target;
    private final int rounds;

    /**
     * 创建压缩结果。
     *
     * @param compressedSize 压缩后字节数
     * @param reachedTarget 是否达到目标大小
     * @param rounds 实际尝试轮数
     */
    public CompressResult(long compressedSize, boolean reachedTarget, int rounds) {
      this.compressed_size = compressedSize;
      this.reached_target = reachedTarget;
      this.rounds = rounds;
    }

    /**
     * 获取压缩后字节数。
     *
     * @return 压缩后字节数
     */
    public long getCompressedSize() {
      return compressed_size;
    }

    /**
     * 获取是否达到目标大小。
     *
     * @return 是否达到目标大小
     */
    public boolean isReachedTarget() {
      return reached_target;
    }

    /**
     * 获取实际尝试轮数。
     *
     * @return 实际尝试轮数
     */
    public int getRounds() {
      return rounds;
    }
  }
}
