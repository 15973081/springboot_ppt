package com.example.springboot_ppt.controller;

import org.apache.poi.xslf.usermodel.XMLSlideShow;
import org.apache.poi.xslf.usermodel.XSLFSlide;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.*;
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

    @PostMapping(value = "/toImage", produces = MediaType.APPLICATION_JSON_VALUE)
    public List<String> convertPptToImage(@RequestParam("file") MultipartFile file) throws IOException {
        List<String> imagesBase64 = new ArrayList<>();

        if (file.isEmpty()) {
            throw new IllegalArgumentException("上传文件为空！");
        }

        System.out.println("收到文件: " + file.getOriginalFilename() + ", size=" + file.getSize());

        try (XMLSlideShow ppt = new XMLSlideShow(file.getInputStream())) {
            Dimension pgsize = ppt.getPageSize();
            int idx = 1;

            for (XSLFSlide slide : ppt.getSlides()) {
                System.out.println("正在转换第 " + idx + " 张幻灯片");

                BufferedImage img = new BufferedImage(pgsize.width, pgsize.height, BufferedImage.TYPE_INT_RGB);
                Graphics2D graphics = img.createGraphics();
                graphics.setPaint(Color.WHITE);
                graphics.fill(new Rectangle(0, 0, pgsize.width, pgsize.height));
                slide.draw(graphics);

                try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
                    ImageIO.write(img, "png", baos);
                    String base64 = "data:image/png;base64," + Base64.getEncoder().encodeToString(baos.toByteArray());
                    imagesBase64.add(base64);
                }

                idx++;
            }
        } catch (IOException e) {
            System.err.println("PPT 转图片出现异常:");
            e.printStackTrace();
            throw new IOException("PPT 转图片失败: " + e.getMessage());
        }

        System.out.println("转换完成，共 " + imagesBase64.size() + " 张图片");
        return imagesBase64;
    }
}
