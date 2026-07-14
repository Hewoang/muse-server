# Recommend Server - 推荐服务

基于协同过滤算法的歌曲推荐微服务

## 📋 功能特性

- ✅ 基于用户点赞数据的协同过滤推荐
- ✅ 热门推荐（冷启动方案）
- ✅ Redis 缓存优化
- ✅ 完整的日志记录

## 🚀 快速开始

### 1. 编译项目

```bash
mvn clean install -DskipTests
```

### 2. 启动服务

在 IDE 中运行 `RecommendServerApplication`，或在命令行执行：

```bash
java -jar recommend-server/target/recommend-server-1.0-SNAPSHOT.jar
```

服务将在端口 **9093** 启动

### 3. 测试接口

#### 个性化推荐
```bash
GET http://localhost:80/recommend/personalized?limit=10
Authorization: Bearer <your_access_token>
```

返回示例：
```json
{
  "code": 0,
  "message": "成功",
  "data": [
    {
      "songId": 123456,
      "score": 15
    },
    {
      "songId": 789012,
      "score": 12
    }
  ]
}
```

#### 热门推荐
```bash
GET http://localhost:80/recommend/popular?limit=10
```

返回示例：
```json
{
  "code": 0,
  "message": "成功",
  "data": [
    {
      "songId": 123456,
      "likeCount": 100
    }
  ]
}
```

## 🎯 算法说明

### 协同过滤流程

1. **获取用户点赞列表**：查询当前用户点赞的所有歌曲
2. **寻找相似用户**：找到也点赞了这些歌曲的其他用户
3. **计算相似度**：统计共同点赞的歌曲数量
4. **生成推荐**：统计相似用户点赞但当前用户未点赞的歌曲
5. **排序返回**：按得分排序，返回 Top N

### 缓存策略

- 缓存 Key：`RECOMMEND:USER:{userId}`
- 过期时间：1 小时
- 缓存内容：JSON 格式的推荐结果

## 📊 性能优化建议

### 当前实现
- ✅ 实时计算 + Redis 缓存
- ✅ 适合中小规模数据（< 10万用户）

### 后续优化
1. **定时预计算**：每2小时离线计算所有用户的推荐
2. **分布式缓存**：使用 Redis Cluster
3. **引入向量数据库**：用于更复杂的相似度计算
4. **机器学习模型**：使用 ALS、SVD 等算法

## 🔧 配置说明

### application.yml
```yaml
server:
  port: 9093
spring:
  application:
    name: recommend-server
  cloud:
    nacos:
      server-addr: 192.168.94.167:8848
```

### 依赖服务
- Nacos（服务注册与配置中心）
- MySQL（like_record 表）
- Redis（缓存）

## 📝 注意事项

1. **首次请求较慢**：需要实时计算，后续请求会从缓存读取
2. **冷启动问题**：新用户没有点赞记录时，返回热门推荐
3. **数据一致性**：用户点赞后，缓存会在1小时后自动更新

## 🎨 扩展方向

1. **添加推荐理由**：解释为什么推荐这首歌
2. **多样性控制**：避免推荐过于单一
3. **时效性加权**：最近的点赞权重更高
4. **A/B 测试**：对比不同算法效果
