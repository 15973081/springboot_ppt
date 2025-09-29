package com.example.springboot_ppt;

import com.example.springboot_ppt.controller.PptController;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;


import java.io.InputStream;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PptControllerTest {

    @Test
    void testConvertPptToImage() throws Exception {
        PptController controller = new PptController();

        // 1. 从 classpath 获取测试 PPT 文件
        InputStream is = getClass().getClassLoader().getResourceAsStream("test.pptx");
        assertNotNull(is, "测试 PPT 文件不存在，请放置 test.pptx 到 resources 目录");

        // 2. 模拟 MultipartFile 上传
        MockMultipartFile multipartFile = new MockMultipartFile(
                "file",
                "test.pptx",
                "application/vnd.openxmlformats-officedocument.presentationml.presentation",
                is
        );

        // 3. 调用 Controller 方法
        List<String> imagesBase64 = controller.convertPptToImage(multipartFile);

        // 4. 断言结果
        assertNotNull(imagesBase64, "返回结果为空");
        assertTrue(imagesBase64.size() > 0, "没有生成任何图片");

        // 5. 打印 Base64 前 100 个字符，方便调试
        imagesBase64.forEach(img -> System.out.println(img.substring(0, 100) + "..."));
    }
}
