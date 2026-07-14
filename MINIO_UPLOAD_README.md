# MinIO 文件上传功能说明

## 功能概述

本项目已集成 MinIO 对象存储，支持文件上传功能，主要用于：
- 音乐服务：歌曲封面、音频文件、歌手头像
- 用户服务：用户头像

## 架构设计

### 共享组件（common-core 模块）
- `MinioUtils`：MinIO 工具类（Spring Bean），提供文件上传、删除等方法
- `MinioConfig`：MinIO 配置类

### 音乐服务（music-server）
- `FileUploadController`：文件上传控制器
  - POST `/upload/cover` - 上传歌曲封面
  - POST `/upload/audio` - 上传音频文件
  - POST `/upload/singer/avatar` - 上传歌手头像
  - POST `/upload/playlist/cover` - 上传歌单封面
  - DELETE `/upload/delete` - 删除文件

### 用户服务（user-server）
- `UserFileUploadController`：用户文件上传控制器
  - POST `/user/upload/avatar` - 上传用户头像
  - DELETE `/user/upload/avatar` - 删除用户头像

## MinIO 部署

### Docker 部署（推荐）

```bash
docker run -d \
  --name minio \
  -p 9000:9000 \
  -p 9001:9001 \
  -e "MINIO_ROOT_USER=minioadmin" \
  -e "MINIO_ROOT_PASSWORD=minioadmin" \
  -v /data/minio:/data \
  minio/minio server /data --console-address ":9001"
```

访问管理控制台：http://192.168.94.167:9001
- 用户名：minioadmin
- 密码：minioadmin

## 配置说明

在 Nacos 配置中心创建 `minioConfig.yml` 配置文件：

```yaml
minio:
  endpoint: http://192.168.94.167:9000
  access-key: minioadmin
  secret-key: minioadmin
  bucket-name: muse-music
  url-prefix: http://192.168.94.167:9000/muse-music/
```

各服务已在 `application.yml` 中导入该配置。

## 使用示例

### 前端调用示例

#### 上传歌曲封面
```javascript
const uploadCover = async (file) => {
  const formData = new FormData();
  formData.append('file', file);
  
  const response = await fetch('/upload/cover', {
    method: 'POST',
    headers: {
      'Authorization': `Bearer ${token}`
    },
    body: formData
  });
  
  const result = await response.json();
  if (result.code === 0) {
    return result.data; // 返回文件URL
  } else {
    throw new Error(result.message);
  }
};
```

#### 上传音频文件
```javascript
const uploadAudio = async (file) => {
  const formData = new FormData();
  formData.append('file', file);
  
  const response = await fetch('/upload/audio', {
    method: 'POST',
    headers: {
      'Authorization': `Bearer ${token}`
    },
    body: formData
  });
  
  const result = await response.json();
  return result.data;
};
```

#### 上传用户头像
```javascript
const uploadAvatar = async (file) => {
  const formData = new FormData();
  formData.append('file', file);
  
  const response = await fetch('/user/upload/avatar', {
    method: 'POST',
    headers: {
      'Authorization': `Bearer ${token}`
    },
    body: formData
  });
  
  const result = await response.json();
  return result.data;
};
```

## 文件存储结构

MinIO 存储桶中的文件按以下目录组织：
```
muse/
├── artists/           # 歌手头像
│   └── {uuid}.jpg
├── banners/           # 横幅/轮播图（预留）
│   └── {uuid}.jpg
├── playlists/         # 歌单封面
│   └── {uuid}.jpg
├── songCovers/        # 歌曲封面
│   └── {uuid}.jpg
├── songs/             # 音频文件
│   └── {uuid}.mp3
└── userAvatar/        # 用户头像
    └── {uuid}.jpg
```

## 安全特性

1. **文件类型验证**：只允许指定的图片格式和音频格式
2. **文件大小限制**：最大 10MB
3. **唯一文件名**：使用 UUID 生成文件名，避免冲突
4. **JWT 认证**：通过网关进行身份验证（可在白名单中配置）

## 注意事项

1. 确保 MinIO 服务已启动并可访问
2. 首次运行时会自动创建存储桶
3. 文件 URL 可直接用于前端展示
4. 删除文件时需提供完整的文件 URL

## 扩展建议

1. **生产环境**：建议使用独立的域名访问 MinIO
2. **CDN 加速**：可为静态资源配置 CDN
3. **图片压缩**：上传时可集成图片压缩功能
4. **音频转码**：统一音频格式和比特率
5. **病毒扫描**：集成病毒扫描确保文件安全
