# 财富管理平台部署指南

## 概述

本文档描述了如何使用 Docker Compose 部署财富管理平台（WMP）的完整开发环境。该部署包含所有必要的基础设施组件和微服务。

## 系统要求

### 硬件要求
- CPU: 4核心以上
- 内存: 8GB以上
- 磁盘: 20GB可用空间
- 网络: 稳定的互联网连接

### 软件要求
- Docker Engine 20.10+
- Docker Compose 2.0+
- Git
- Java 17+ (用于本地开发)
- Maven 3.8+ (用于构建)

## 快速开始

### 1. 克隆项目

```bash
git clone <repository-url>
cd wealth-management-platform
```

### 2. 环境准备

创建必要的目录：

```bash
mkdir -p logs data/postgres data/mongodb data/redis
```

设置权限：

```bash
sudo chown -R 1000:1000 data/
sudo chmod -R 755 data/
```

### 3. 启动基础设施

首先启动基础设施组件（数据库、缓存、消息队列等）：

```bash
docker-compose up -d postgres mongodb redis rabbitmq consul
```

等待服务启动完成（约2-3分钟）：

```bash
docker-compose ps
```

### 4. 初始化数据库

数据库初始化脚本会在容器启动时自动执行。可以通过以下命令验证：

```bash
# 检查 PostgreSQL
docker-compose exec postgres psql -U wmp_admin -d wmp_main -c "\dt"

# 检查 MongoDB
docker-compose exec mongodb mongosh wmp_notification --eval "show collections"
```

### 5. 启动监控服务

```bash
docker-compose up -d prometheus grafana elasticsearch kibana
```

### 6. 启动 API 网关

```bash
docker-compose up -d kong-database kong-migration kong
```

### 7. 构建和启动微服务

```bash
# 构建所有微服务
./scripts/build-services.sh

# 启动微服务
docker-compose --profile services up -d
```

## 服务访问地址

### 基础设施服务

| 服务 | 地址 | 用户名/密码 | 说明 |
|------|------|-------------|------|
| PostgreSQL | localhost:5432 | wmp_admin/wmp_admin_2024! | 主数据库 |
| MongoDB | localhost:27017 | admin/admin_2024! | 通知服务数据库 |
| Redis | localhost:6379 | - | 缓存服务 |
| RabbitMQ Management | http://localhost:15672 | wmp_admin/wmp_admin_2024! | 消息队列管理 |
| Consul | http://localhost:8500 | - | 服务注册中心 |

### 监控服务

| 服务 | 地址 | 用户名/密码 | 说明 |
|------|------|-------------|------|
| Prometheus | http://localhost:9090 | - | 监控数据收集 |
| Grafana | http://localhost:3000 | admin/admin_2024! | 监控面板 |
| Kibana | http://localhost:5601 | - | 日志分析 |
| Elasticsearch | http://localhost:9200 | - | 日志存储 |

### API 网关

| 服务 | 地址 | 说明 |
|------|------|------|
| Kong Proxy | http://localhost:8000 | API 代理 |
| Kong Admin API | http://localhost:8001 | 管理 API |
| Kong Manager | http://localhost:8002 | Web 管理界面 |

### 微服务

| 服务 | 地址 | 说明 |
|------|------|------|
| Product Service | http://localhost:8081 | 产品服务 |
| Trading Service | http://localhost:8082 | 交易服务 |
| Account Service | http://localhost:8083 | 账户服务 |
| Risk Service | http://localhost:8084 | 风险管理服务 |
| Notification Service | http://localhost:8085 | 通知服务 |

## 配置说明

### 环境变量

可以通过创建 `.env` 文件来覆盖默认配置：

```bash
# 数据库配置
POSTGRES_PASSWORD=your_secure_password
MONGO_ROOT_PASSWORD=your_secure_password

# Redis 配置
REDIS_PASSWORD=your_secure_password

# RabbitMQ 配置
RABBITMQ_DEFAULT_PASS=your_secure_password

# 监控配置
GRAFANA_ADMIN_PASSWORD=your_secure_password
```

### 网络配置

所有服务都运行在 `wmp-network` 网络中，使用 `172.20.0.0/16` 子网。

### 数据持久化

以下数据会持久化到 Docker 卷中：
- PostgreSQL 数据: `postgres_data`
- MongoDB 数据: `mongodb_data`
- Redis 数据: `redis_data`
- RabbitMQ 数据: `rabbitmq_data`
- Prometheus 数据: `prometheus_data`
- Grafana 数据: `grafana_data`
- Elasticsearch 数据: `elasticsearch_data`

## 开发模式

### 仅启动基础设施

如果只需要基础设施服务进行本地开发：

```bash
docker-compose up -d postgres mongodb redis rabbitmq consul prometheus grafana
```

### 热重载开发

对于微服务开发，可以在本地运行服务并连接到容器化的基础设施：

```bash
# 设置环境变量
export SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/wmp_product
export SPRING_REDIS_HOST=localhost
export CONSUL_HOST=localhost

# 启动服务
cd product-service
mvn spring-boot:run
```

## 监控和日志

### Grafana 仪表板

1. 访问 http://localhost:3000
2. 使用 admin/admin_2024! 登录
3. 导入预配置的仪表板

### 查看日志

```bash
# 查看所有服务日志
docker-compose logs -f

# 查看特定服务日志
docker-compose logs -f product-service

# 查看实时日志
docker-compose logs -f --tail=100 trading-service
```

### Kibana 日志分析

1. 访问 http://localhost:5601
2. 创建索引模式
3. 分析应用日志

## 故障排除

### 常见问题

#### 1. 端口冲突

如果遇到端口冲突，可以修改 `docker-compose.yml` 中的端口映射：

```yaml
ports:
  - "15432:5432"  # 将 PostgreSQL 映射到 15432
```

#### 2. 内存不足

如果系统内存不足，可以减少服务数量或调整内存限制：

```yaml
deploy:
  resources:
    limits:
      memory: 512M
```

#### 3. 数据库连接失败

检查数据库是否已启动并且健康：

```bash
docker-compose ps
docker-compose logs postgres
```

#### 4. 服务发现问题

检查 Consul 服务注册：

```bash
curl http://localhost:8500/v1/catalog/services
```

### 健康检查

所有服务都配置了健康检查，可以通过以下命令查看状态：

```bash
docker-compose ps
```

### 重置环境

如果需要完全重置环境：

```bash
# 停止所有服务
docker-compose down

# 删除所有数据卷
docker-compose down -v

# 删除所有镜像
docker-compose down --rmi all

# 重新启动
docker-compose up -d
```

## 生产部署注意事项

### 安全配置

1. **更改默认密码**: 所有默认密码都应该更改
2. **启用 SSL/TLS**: 为所有外部访问启用加密
3. **网络隔离**: 使用防火墙规则限制访问
4. **密钥管理**: 使用密钥管理服务存储敏感信息

### 性能优化

1. **资源限制**: 为每个服务设置适当的 CPU 和内存限制
2. **数据库调优**: 根据负载调整数据库配置
3. **缓存策略**: 优化 Redis 缓存配置
4. **负载均衡**: 使用多个实例和负载均衡器

### 高可用性

1. **数据库集群**: 配置 PostgreSQL 和 MongoDB 集群
2. **服务冗余**: 运行多个微服务实例
3. **故障转移**: 配置自动故障转移机制
4. **备份策略**: 实施定期备份和恢复测试

## 维护操作

### 备份

```bash
# PostgreSQL 备份
docker-compose exec postgres pg_dumpall -U wmp_admin > backup.sql

# MongoDB 备份
docker-compose exec mongodb mongodump --out /backup
```

### 更新服务

```bash
# 更新特定服务
docker-compose pull product-service
docker-compose up -d product-service

# 滚动更新所有服务
./scripts/rolling-update.sh
```

### 扩缩容

```bash
# 扩展服务实例
docker-compose up -d --scale product-service=3

# 缩减服务实例
docker-compose up -d --scale product-service=1
```

## 支持和联系

如果遇到问题或需要支持，请：

1. 查看日志文件
2. 检查健康检查状态
3. 参考故障排除部分
4. 联系开发团队

---

**注意**: 这是开发环境配置，生产环境需要额外的安全和性能配置。