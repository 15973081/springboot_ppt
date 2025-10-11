package com.example.springboot_ppt.controller;

import org.apache.poi.xslf.usermodel.*;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

@RestController
@RequestMapping("/api/ppt")
@CrossOrigin
public class PptController {

    // 定义一个数据模型：每页包含 图片 + 文字
    public static class PptPage {
        private String imageBase64;
        private String text;

        public PptPage(String imageBase64, String text) {
            this.imageBase64 = imageBase64;
            this.text = text;
        }

        public String getImageBase64() {
            return imageBase64;
        }

        public String getText() {
            return text;
        }
    }

    @PostMapping(value = "/toImageAndText", produces = MediaType.APPLICATION_JSON_VALUE)
    public List<PptPage> convertPptToImageAndText(@RequestParam("file") MultipartFile file) throws IOException {
        List<PptPage> result = new ArrayList<>();

        if (file.isEmpty()) {
            throw new IllegalArgumentException("上传文件为空！");
        }

        System.out.println("收到文件: " + file.getOriginalFilename() + ", size=" + file.getSize());

        try (XMLSlideShow ppt = new XMLSlideShow(file.getInputStream())) {
            Dimension pgsize = ppt.getPageSize();
            int idx = 1;

            for (XSLFSlide slide : ppt.getSlides()) {
                System.out.println("正在处理第 " + idx + " 张幻灯片");

                // ---------- ① 提取文字 ----------
                StringBuilder textContent = new StringBuilder();
                for (XSLFShape shape : slide.getShapes()) {
                    extractText(shape, textContent); // 递归提取所有文字
                }

                // ---------- ② 渲染为图片 ----------
                BufferedImage img = new BufferedImage(pgsize.width, pgsize.height, BufferedImage.TYPE_INT_RGB);
                Graphics2D graphics = img.createGraphics();
                graphics.setPaint(Color.WHITE);
                graphics.fill(new Rectangle2D.Float(0, 0, pgsize.width, pgsize.height));
                graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                graphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                slide.draw(graphics);
                graphics.dispose();

                // ---------- ③ 转 Base64 ----------
                try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
                    ImageIO.write(img, "png", baos);
                    String base64 = "data:image/png;base64," + Base64.getEncoder().encodeToString(baos.toByteArray());
                    result.add(new PptPage(base64, textContent.toString().trim()));
                }

                // 打印调试信息
                System.out.println("第 " + idx + " 页文字内容：\n" + textContent.toString().trim());
                System.out.println("第 " + idx + " 页图片Base64前100字符：\n" +
                        (result.get(result.size() - 1).getImageBase64().length() > 100 ?
                                result.get(result.size() - 1).getImageBase64().substring(0, 100) + "..." :
                                result.get(result.size() - 1).getImageBase64()));
                idx++;
            }
        } catch (IOException e) {
            System.err.println("PPT 转换时出现异常:");
            e.printStackTrace();
            throw new IOException("PPT 转图片或提取文字失败: " + e.getMessage());
        }

        System.out.println("转换完成，共 " + result.size() + " 页");
        return result;
    }

    /**
     * 递归提取幻灯片中所有文字，包括文本框、表格、组合形状
     */
    private void extractText(XSLFShape shape, StringBuilder sb) {
        if (shape instanceof XSLFTextShape) {
            XSLFTextShape textShape = (XSLFTextShape) shape;
            String text = textShape.getText();
            if (text != null && !text.trim().isEmpty()) {
                sb.append(text.trim()).append("\n");
            }
        } else if (shape instanceof XSLFGroupShape) {
            XSLFGroupShape group = (XSLFGroupShape) shape;
            for (XSLFShape s : group.getShapes()) {
                extractText(s, sb); // 递归处理组合形状
            }
        } else if (shape instanceof XSLFTable) {
            XSLFTable table = (XSLFTable) shape;
            for (XSLFTableRow row : table.getRows()) {
                for (XSLFTableCell cell : row.getCells()) {
                    String text = cell.getText();
                    if (text != null && !text.trim().isEmpty()) {
                        sb.append(text.trim()).append("\n");
                    }
                }
            }
        }
    }
}
