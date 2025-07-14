package com.ramostear.model.qrcode;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.ramostear.util.FileUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Service
public class QrcodeServiceImpl implements QrcodeService {
    @Value("${file.upload.root.dir.qrcode-path}")
    String QRCODE_SAVE_DIR;
    @Value("${file.upload.root.dir.qrcode-prefix}")
    String qrcodePrefix;



    @Override
    public String generateQrcode(String content) {
        // 确保二维码保存目录存在，如果不存在则创建
        File directory = new File(QRCODE_SAVE_DIR);
        if (!directory.exists()) {
            directory.mkdirs(); // 创建目录及其所有必需但不存在的父目录
            System.out.println("二维码保存目录已创建: " + QRCODE_SAVE_DIR);
        }

        try {
            int width = 300;
            int height = 300;
            BitMatrix bitMatrix = new MultiFormatWriter().encode(content, BarcodeFormat.QR_CODE, width, height);

            // 将BitMatrix转换为BufferedImage
            BufferedImage qrImage = MatrixToImageWriter.toBufferedImage(bitMatrix);

            // 设置文本内容（这里假设使用与二维码内容相同的文本）
            String text = content; // 你也可以修改为其他文本

            // 创建一个更高的新图像，用于包含二维码和文本
            int textHeight = 60; // 增加文本区域高度
            BufferedImage combinedImage = new BufferedImage(width, height + textHeight, BufferedImage.TYPE_INT_RGB);
            Graphics2D g2d = combinedImage.createGraphics();

            // 设置背景为白色
            g2d.setColor(Color.WHITE);
            g2d.fillRect(0, 0, width, height + textHeight);

            // 绘制二维码
            g2d.drawImage(qrImage, 0, 0, null);

            // 设置更大的字体和颜色
            g2d.setColor(Color.BLACK);
            Font font = new Font("Arial", Font.BOLD, 28); // 增大字体大小并设置为粗体
            g2d.setFont(font);

            // 计算文本宽度和高度
            FontMetrics metrics = g2d.getFontMetrics(font);
            int textWidth = metrics.stringWidth(text);
            int textX = (width - textWidth) / 2; // 水平居中
            int textY = height + 20; // 垂直位置调整（在二维码下方，位置更低）

            // 绘制文本
            g2d.drawString(text, textX, textY);
            g2d.dispose();

            // 生成唯一文件名
            String filename = UUID.randomUUID() + ".png";
            // 构建文件保存路径
            Path filePath = Paths.get(QRCODE_SAVE_DIR, filename);
            File outputFile = filePath.toFile();

            // 将组合图像写入文件
            ImageIO.write(combinedImage, "PNG", outputFile);

            // 返回二维码的URL地址
            return qrcodePrefix + filename;

        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("生成二维码并保存到文件失败: " + e.getMessage());
            return null;
        }
    }

    @Override
    public int clearQrCodeImgs() {
        int fileCount = FileUtil.countFiles(QRCODE_SAVE_DIR, true);
        FileUtil.deleteFile(QRCODE_SAVE_DIR);
        return fileCount;
    }
}    