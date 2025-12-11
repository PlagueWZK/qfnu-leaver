package io.github.plaguewzk.qfnuleaver.util;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import lombok.extern.slf4j.Slf4j;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

/**
 * Created on 2025/12/6 23:22
 *
 * @author PlagueWZK
 */

@Slf4j
public class QrCodeUtil {

    private static final int WIDTH = 300;
    private static final int HEIGHT = 300;

    private static final int BLACK = 0xFF000000; // 黑色色块
    private static final int WHITE = 0xFFFFFFFF; // 白色背景

    /**
     * 生成 Base64 格式的二维码图片
     *
     * @param targetUrl 扫描后跳转的目标网址
     * @return Base64 图片字符串
     */
    public static String generateBase64QrCode(String targetUrl) {
        Map<EncodeHintType, Object> hints = new HashMap<>();
        hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
        hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.M);
        hints.put(EncodeHintType.MARGIN, 2);
        hints.put(EncodeHintType.QR_VERSION, 5);

        try {
            QRCodeWriter writer = new QRCodeWriter();
            BitMatrix bitMatrix = writer.encode(targetUrl, BarcodeFormat.QR_CODE, WIDTH, HEIGHT, hints);
            BufferedImage image = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
            for (int x = 0; x < WIDTH; x++) {
                for (int y = 0; y < HEIGHT; y++) {
                    image.setRGB(x, y, bitMatrix.get(x, y) ? BLACK : WHITE);
                }
            }
            ByteArrayOutputStream os = new ByteArrayOutputStream();
            ImageIO.write(image, "png", os);
            return "data:image/png;base64," + Base64.getEncoder().encodeToString(os.toByteArray());
        } catch (WriterException | IOException e) {
            log.error(e.getMessage());
            throw new RuntimeException("生成二维码失败");
        }
    }
}