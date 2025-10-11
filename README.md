# Spring Boot PPT 处理项目

一个基于Spring Boot的PPT文件处理系统，能够将PPT/PPTX文件转换为图片和文字内容。

## 项目简介

本项目提供了一个RESTful API，可以将上传的PPT/PPTX文件转换为每页的图片（Base64格式）和文字内容。支持处理复杂的PPT结构，包括文本框、表格和组合形状。

## 功能特性

- ✅ PPT/PPTX文件上传处理
- ✅ 每页幻灯片转换为PNG图片
- ✅ 自动提取每页文字内容
- ✅ 支持复杂PPT结构（表格、组合形状等）
- ✅ 提供Web前端界面
- ✅ 完整的单元测试
- ✅ 跨域请求支持

## 技术栈

- **后端框架**: Spring Boot 2.6.13
- **PPT处理**: Apache POI 5.2.5
- **Java版本**: 1.8
- **构建工具**: Maven
- **前端**: HTML5 + JavaScript

## 项目结构

```
springboot_ppt/
├── src/
│   ├── main/
│   │   ├── java/com/example/springboot_ppt/
│   │   │   ├── SpringbootPptApplication.java    # 主启动类
│   │   │   └── controller/
│   │   │       └── PptController.java           # PPT处理控制器
│   │   └── resources/
│   │       ├── application.properties           # 应用配置
│   │       ├── static/
│   │       │   └── index.html                   # 前端页面
│   │       └── test.pptx                        # 测试文件
│   └── test/
│       └── java/com/example/springboot_ppt/
│           └── testConvertPptToImage.java       # 单元测试
├── pom.xml                                      # Maven配置
└── README.md                                    # 项目说明
```

## 快速开始

### 环境要求

- JDK 1.8+
- Maven 3.6+
- Windows/Linux/macOS

### 安装运行

1. **克隆项目**
```bash
git clone <项目地址>
cd springboot_ppt
```

2. **编译项目**
```bash
mvn clean compile
```

3. **运行应用**
```bash
mvn spring-boot:run
```

4. **访问应用**
   - 前端界面: http://localhost:8080
   - API文档: http://localhost:8080/api/ppt/toImageAndText

### 使用方式

#### 通过Web界面

1. 打开浏览器访问 http://localhost:8080
2. 点击"选择文件"上传PPT文件
3. 点击"上传并转换"按钮
4. 查看转换结果（每页图片和文字）

#### 通过API调用

```bash
curl -X POST -F "file=@yourfile.pptx" http://localhost:8080/api/ppt/toImageAndText
```

#### API响应格式

```json
[
  {
    "imageBase64": "data:image/png;base64,...",
    "text": "第一页的文字内容..."
  },
  {
    "imageBase64": "data:image/png;base64,...",
    "text": "第二页的文字内容..."
  }
]
```

## API接口

### POST /api/ppt/toImageAndText

将PPT文件转换为图片和文字内容。

**请求参数:**
- `file`: PPT文件（Multipart/form-data）

**响应:**
- 200: 成功，返回PPT页面的图片和文字数组
- 400: 文件为空或格式错误
- 500: 服务器内部错误

## 配置说明

### 应用配置 (application.properties)

```properties
# 服务端口
server.port=8080

# 文件上传配置
spring.servlet.multipart.max-file-size=200MB
spring.servlet.multipart.max-request-size=200MB
```

### Maven依赖

主要依赖库：
- `spring-boot-starter-web`: Web框架
- `poi-ooxml`: PPTX文件处理
- `commons-fileupload`: 文件上传支持

## 测试

运行单元测试：

```bash
mvn test
```

测试用例验证了PPT转换功能的正确性，包括：
- 文件上传处理
- 图片生成验证
- 文字提取功能

## 开发说明

### 核心类说明

#### PptController

主要的PPT处理控制器，提供以下功能：
- 文件上传接收
- PPT内容解析
- 图片渲染生成
- 文字内容提取

#### PptPage

数据模型类，包含每页PPT的转换结果：
- `imageBase64`: 图片的Base64编码
- `text`: 提取的文字内容

### 扩展功能

可以扩展的功能包括：
- 支持更多PPT格式（.ppt）
- 添加图片压缩选项
- 支持批量处理
- 添加用户认证

## 注意事项

1. **文件大小限制**: 默认支持最大200MB的文件上传
2. **PPT格式**: 目前主要支持.pptx格式
3. **图片质量**: 生成的图片保持原始PPT的分辨率
4. **文字提取**: 支持文本框、表格和组合形状中的文字提取

## 许可证

本项目基于Spring Boot框架开发，遵循相关开源协议。

## 联系方式

如有问题或建议，请联系项目维护者。