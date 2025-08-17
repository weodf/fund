# 财富管理平台监控系统

本目录包含财富管理平台的完整监控解决方案，包括指标收集、日志聚合、链路追踪、告警管理和可视化仪表板。

## 🏗️ 架构概览

### 监控组件

- **Prometheus** - 指标收集和存储
- **Grafana** - 数据可视化和仪表板
- **Alertmanager** - 告警管理和通知
- **Loki** - 日志聚合和查询
- **Promtail** - 日志收集代理
- **Jaeger** - 分布式链路追踪
- **Node Exporter** - 系统指标导出
- **cAdvisor** - 容器指标导出

### 专用导出器

- **Redis Exporter** - Redis指标
- **PostgreSQL Exporter** - PostgreSQL指标
- **MongoDB Exporter** - MongoDB指标
- **RabbitMQ Exporter** - RabbitMQ指标

## 🚀 快速开始

### 1. 启动监控系统

```bash
# 仅启动监控服务
./start-monitoring.sh

# 同时启动基础设施和监控服务
./start-monitoring.sh --with-infra
```

### 2. 访问监控界面

| 服务 | 地址 | 用户名/密码 | 说明 |
|------|------|-------------|------|
| Grafana | http://localhost:3000 | admin/admin123 | 数据可视化 |
| Prometheus | http://localhost:9090 | - | 指标查询 |
| Alertmanager | http://localhost:9093 | - | 告警管理 |
| Jaeger | http://localhost:16686 | - | 链路追踪 |
| Loki | http://localhost:3100 | - | 日志查询 |

### 3. 查看服务状态

```bash
# 查看所有监控服务状态
docker-compose -f docker-compose.monitoring.yml ps

# 查看特定服务日志
docker-compose -f docker-compose.monitoring.yml logs -f prometheus
docker-compose -f docker-compose.monitoring.yml logs -f grafana
```

## 📊 仪表板说明

### 1. 微服务概览 (microservices-overview.json)

监控所有微服务的关键指标：
- CPU使用率
- 内存使用情况
- HTTP请求速率
- 响应时间(P95)
- 服务健康状态

### 2. 业务指标 (business-metrics.json)

监控核心业务指标：
- 交易订单速率和交易量
- 账户操作统计
- 风险评估统计
- 通知发送统计
- 活跃用户数

### 3. 基础设施监控 (infrastructure-monitoring.json)

监控基础设施组件：
- 数据库连接数和性能
- 缓存和消息队列状态
- 内存和磁盘使用情况
- 网络和I/O指标

## 🚨 告警配置

### 告警规则类别

1. **微服务告警** (`microservices.rules`)
   - 服务下线告警
   - CPU/内存使用率过高
   - 响应时间过长
   - 错误率过高

2. **业务告警** (`business.rules`)
   - 交易失败率过高
   - 风险评估延迟
   - 通知发送失败
   - 账户余额异常

3. **基础设施告警** (`infrastructure.rules`)
   - 数据库连接失败
   - 磁盘空间不足
   - 网络连接异常

4. **安全告警** (`security.rules`)
   - 登录失败率异常
   - API调用频率异常
   - 权限拒绝率过高

### 告警通知渠道

- **邮件通知** - 发送到相关团队邮箱
- **钉钉机器人** - 实时推送到钉钉群
- **分级通知** - 根据告警级别选择不同通知方式

## 📝 日志管理

### 日志收集范围

1. **系统日志** - 操作系统和基础服务日志
2. **容器日志** - Docker容器运行日志
3. **应用日志** - 微服务应用日志
4. **错误日志** - 异常和错误信息
5. **审计日志** - 用户操作和安全事件

### 日志查询示例

```logql
# 查看特定服务的错误日志
{service="trading-service"} |= "ERROR"

# 查看特定用户的操作日志
{job="audit-logs"} | json | user_id="12345"

# 查看最近1小时的异常日志
{level="ERROR"} [1h]

# 统计错误日志数量
sum(count_over_time({level="ERROR"}[5m]))
```

## 🔍 链路追踪

### 追踪配置

- **采样率** - 生产环境建议1-10%
- **标签配置** - 包含服务名、操作名、用户ID等
- **关联配置** - 日志和指标关联

### 常用查询

1. **服务依赖图** - 查看服务间调用关系
2. **慢请求分析** - 找出响应时间较长的请求
3. **错误追踪** - 定位错误发生的具体位置
4. **性能瓶颈** - 识别系统性能瓶颈

## ⚙️ 配置说明

### Prometheus配置

- **抓取间隔** - 15秒
- **数据保留** - 30天
- **告警规则** - 自动加载`alerts/alert-rules.yml`

### Grafana配置

- **数据源** - 自动配置Prometheus、Loki、Jaeger
- **仪表板** - 自动导入预定义仪表板
- **告警** - 集成Alertmanager

### Alertmanager配置

- **分组规则** - 按服务和告警类型分组
- **抑制规则** - 避免重复告警
- **通知模板** - 自定义告警消息格式

## 🛠️ 运维操作

### 启动和停止

```bash
# 启动所有监控服务
docker-compose -f docker-compose.monitoring.yml up -d

# 停止所有监控服务
docker-compose -f docker-compose.monitoring.yml down

# 重启特定服务
docker-compose -f docker-compose.monitoring.yml restart prometheus
```

### 数据备份

```bash
# 备份Prometheus数据
docker run --rm -v wmp_prometheus_data:/data -v $(pwd):/backup alpine tar czf /backup/prometheus-backup.tar.gz /data

# 备份Grafana数据
docker run --rm -v wmp_grafana_data:/data -v $(pwd):/backup alpine tar czf /backup/grafana-backup.tar.gz /data
```

### 配置更新

```bash
# 重新加载Prometheus配置
curl -X POST http://localhost:9090/-/reload

# 重新加载Alertmanager配置
curl -X POST http://localhost:9093/-/reload
```

### 清理数据

```bash
# 清理所有监控数据
docker-compose -f docker-compose.monitoring.yml down -v

# 清理特定数据卷
docker volume rm wmp_prometheus_data
docker volume rm wmp_grafana_data
```

## 📈 性能优化

### Prometheus优化

1. **存储优化**
   - 调整数据保留期
   - 配置压缩参数
   - 使用远程存储

2. **查询优化**
   - 使用记录规则
   - 优化PromQL查询
   - 配置查询超时

### Grafana优化

1. **仪表板优化**
   - 减少面板数量
   - 优化查询间隔
   - 使用变量和模板

2. **缓存配置**
   - 启用查询缓存
   - 配置数据源缓存
   - 优化刷新间隔

## 🔧 故障排除

### 常见问题

1. **服务无法启动**
   ```bash
   # 检查端口占用
   netstat -tulpn | grep :9090
   
   # 检查Docker网络
   docker network ls
   docker network inspect wmp-network
   ```

2. **数据源连接失败**
   ```bash
   # 检查服务状态
   docker-compose -f docker-compose.monitoring.yml ps
   
   # 检查网络连通性
   docker exec wmp-grafana ping prometheus
   ```

3. **告警不工作**
   ```bash
   # 检查告警规则
   curl http://localhost:9090/api/v1/rules
   
   # 检查Alertmanager状态
   curl http://localhost:9093/api/v1/status
   ```

### 日志查看

```bash
# 查看所有服务日志
docker-compose -f docker-compose.monitoring.yml logs

# 查看特定服务日志
docker-compose -f docker-compose.monitoring.yml logs prometheus
docker-compose -f docker-compose.monitoring.yml logs grafana
docker-compose -f docker-compose.monitoring.yml logs alertmanager
```

## 📚 参考资料

- [Prometheus官方文档](https://prometheus.io/docs/)
- [Grafana官方文档](https://grafana.com/docs/)
- [Alertmanager配置指南](https://prometheus.io/docs/alerting/latest/alertmanager/)
- [Loki日志查询语法](https://grafana.com/docs/loki/latest/logql/)
- [Jaeger链路追踪](https://www.jaegertracing.io/docs/)

## 🤝 支持

如有问题或建议，请联系：
- 运维团队：ops-team@wmp.com
- 开发团队：dev-team@wmp.com