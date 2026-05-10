# PDF 压缩工具网站 MVP

## 1. 项目介绍

本项目是一个前后端分离的 PDF 压缩工具 MVP，用于解决 PDF 文件过大导致微信、邮件或业务系统上传失败的问题。用户可以上传 PDF，选择目标大小和压缩模式，压缩完成后下载结果文件，并查看压缩前大小、压缩后大小与压缩率。

## 2. 技术栈

后端：

- Java 8+
- Spring Boot 2.7
- Maven
- Apache PDFBox
- 本地文件存储

前端：

- Vue 3
- Vite
- Element Plus
- Axios

## 3. 后端启动方式

进入后端目录：

```bash
cd backend
mvn clean package
mvn spring-boot:run
```

默认服务地址：

```text
http://localhost:8080
```

上传文件会保存到：

```text
backend/upload/pdf/origin
backend/upload/pdf/compressed
```

## 4. 前端启动方式

进入前端目录：

```bash
cd frontend
npm install
npm run dev
```

默认页面地址：

```text
http://localhost:5173
```

生产构建：

```bash
npm run build
```

## 5. 接口说明

### 上传 PDF

```http
POST /api/pdf/upload
Content-Type: multipart/form-data
```

参数：

- `file`：PDF 文件，最大 100MB

响应：

```json
{
  "code": 0,
  "msg": "success",
  "data": {
    "fileId": "xxx",
    "originName": "test.pdf",
    "originSize": 12345678,
    "originSizeMb": "11.77"
  }
}
```

### 压缩 PDF

```http
POST /api/pdf/compress
Content-Type: application/json
```

请求：

```json
{
  "fileId": "xxx",
  "targetSizeMb": 10,
  "mode": "normal"
}
```

说明：

- `mode=normal`：普通压缩，优先体积
- `mode=high`：高清压缩，优先清晰度

响应：

```json
{
  "code": 0,
  "msg": "success",
  "data": {
    "compressedFileId": "xxx",
    "originSize": 12345678,
    "compressedSize": 5242880,
    "compressedSizeMb": "5.00",
    "compressRate": "57.60%",
    "downloadUrl": "/api/pdf/download/xxx"
  }
}
```

### 下载 PDF

```http
GET /api/pdf/download/{compressedFileId}
```

返回：

- `Content-Type: application/pdf`
- `Content-Disposition: attachment`
- PDF 文件流

## 6. 常见问题

### 为什么有些 PDF 压缩不明显？

第一版主要压缩 PDF 中的图片资源。如果 PDF 主要由文本、矢量图或已经压缩过的图片组成，可压缩空间会比较有限，接口会返回实际结果并在 `msg` 中提示。

### 上传后重启服务还能压缩吗？

不能。第一版使用内存 Map 保存 `fileId` 与文件路径映射，服务重启后映射会丢失，需要重新上传。

### 前端如何修改后端地址？

修改：

```text
frontend/src/api/pdf.js
```

中的：

```js
export const API_BASE_URL = 'http://localhost:8080'
```

## 7. 第一版限制说明

- 暂不支持登录、会员、支付和后台管理。
- 暂不使用数据库，文件索引仅保存在内存中。
- PDF 压缩能力以图片降质和缩放为主，不保证所有文件都能压到目标大小以下。
- 本地文件没有定时清理策略，生产使用前需要增加过期清理任务。
- 暂未实现病毒扫描和内容安全检测，公网部署前需要补充安全防护。
