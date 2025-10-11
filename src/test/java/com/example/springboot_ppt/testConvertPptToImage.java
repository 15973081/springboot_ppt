package com.example.springboot_ppt;

import com.example.springboot_ppt.controller.PptController;
import com.example.springboot_ppt.controller.PptController.PptPage;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import java.io.InputStream;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PptControllerTest {

    /**
     * 测试：提取 PPT 的图片 + 每页文字
     */
    @Test
    void testConvertPptToImageAndText() throws Exception {
        //  创建 Controller 实例
        PptController controller = new PptController();

        // 读取测试文件 test.pptx（确保存在于 src/test/resources 目录下）
        InputStream is = getClass().getClassLoader().getResourceAsStream("test.pptx");
        assertNotNull(is, " 测试 PPT 文件不存在，请将 test.pptx 放入 src/test/resources 目录中！");

        //  模拟上传的 MultipartFile
        MockMultipartFile multipartFile = new MockMultipartFile(
                "file",
                "test.pptx",
                "application/vnd.openxmlformats-officedocument.presentationml.presentation",
                is
        );

        //  调用控制器方法
        List<PptPage> pages = controller.convertPptToImageAndText(multipartFile);

        //  验证结果
        assertNotNull(pages, " 返回结果为空");
        assertFalse(pages.isEmpty(), " 未提取到任何页内容");

        System.out.println(" 成功提取 " + pages.size() + " 页 PPT 内容：");

        //  打印每页提取的内容
        for (int i = 0; i < pages.size(); i++) {
            PptPage page = pages.get(i);
            assertNotNull(page.getImageBase64(), " 第 " + (i + 1) + " 页图片为空");
            assertTrue(page.getImageBase64().startsWith("data:image/png;base64,"), " 第 " + (i + 1) + " 页图片格式不正确");
            assertNotNull(page.getText(), " 第 " + (i + 1) + " 页文字为空");

            System.out.println("\n第 " + (i + 1) + " 页文字内容：");
            System.out.println(page.getText());
            System.out.println("第 " + (i + 1) + " 页图片Base64前100字符：");
            System.out.println(page.getImageBase64().substring(0, Math.min(100, page.getImageBase64().length())) + "...");
        }
    }
}
