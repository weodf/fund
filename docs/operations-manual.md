# 财富管理平台运维手册

本手册详细说明财富管理平台的日常运维操作、监控管理、故障处理和应急响应流程。

## 📋 运维概览

### 系统架构

```
┌─────────────────────────────────────────────────────────────┐
│                      监控层                                │
│  Prometheus │ Grafana │ Alertmanager │ Loki │ Jaeger      │
└─────────────────────────────────────────────────────────────┘
┌─────────────────────────────────────────────────────────────┐
│                      应用层                                │
│  Product │ Trading │ Account │ Risk │ Notification         │
└─────────────────────────────────────────────────────────────┘
┌─────────────────────────────────────────────────────────────┐
│                    基础设施层                              │
│  PostgreSQL │ MongoDB │ Redis │ RabbitMQ │ Consul         │
└─────────────────────────────────────────────────────────────┘
┌─────────────────────────────────────────────────────────────┐
│                    容器编排层                              │
│                    Docker Compose                          │
└─────────────────────────────────────────────────────────────┘
```

### 运维团队职责

| 角色 | 职责 | 联系方式 |
|------|------|----------|
| 运维主管 | 整体运维管理、重大事故处理 | ops-manager@wmp.com |
| 系统工程师 | 系统监控、性能优化 | sys-engineer@wmp.com |
| 数据库管理员 | 数据库维护、备份恢复 | dba@wmp.com |
| 网络工程师 | 网络配置、安全管理 | network@wmp.com |
| 值班工程师 | 7x24小时监控、应急响应 | oncall@wmp.com |

## 🔍 日常监控

### 监控检查清单

#### 每日检查 (09:00)

- [ ] **系统状态检查**
  ```bash
  # 检查所有服务状态
  ./scripts/daily-health-check.sh
  
  # 检查系统资源使用
  docker stats --no-stream
  
  # 检查磁盘空间
  df -h
  ```

- [ ] **应用服务检查**
  ```bash
  # 检查微服务健康状态
  curl -s http://localhost:8081/actuator/health | jq '.status'
  curl -s http://localhost:8082/actuator/health | jq '.status'
  curl -s http://localhost:8083/actuator/health | jq '.status'
  curl -s http://localhost:8084/actuator/health | jq '.status'
  curl -s http://localhost:8085/actuator/health | jq '.status'
  ```

- [ ] **数据库状态检查**
  ```bash
  # PostgreSQL连接检查
  docker exec wmp_postgres_1 pg_isready
  
  # MongoDB状态检查
  docker exec wmp_mongodb_1 mongo --eval "db.adminCommand('ismaster')"
  
  # Redis状态检查
  docker exec wmp_redis_1 redis-cli ping
  ```

- [ ] **监控系统检查**
  - 访问Grafana仪表板: http://localhost:3000
  - 检查Prometheus目标状态: http://localhost:9090/targets
  - 查看Alertmanager告警: http://localhost:9093

#### 每周检查 (周一 09:00)

- [ ] **性能分析**
  ```bash
  # 生成性能报告
  ./scripts/weekly-performance-report.sh
  
  # 检查慢查询
  ./scripts/check-slow-queries.sh
  
  # 分析错误日志
  ./scripts/analyze-error-logs.sh
  ```

- [ ] **安全检查**
  ```bash
  # 检查安全更新
  ./scripts/security-update-check.sh
  
  # 审计用户权限
  ./scripts/audit-user-permissions.sh
  
  # 检查SSL证书有效期
  ./scripts/check-ssl-certificates.sh
  ```

- [ ] **备份验证**
  ```bash
  # 验证数据备份完整性
  ./scripts/verify-backups.sh
  
  # 测试备份恢复流程
  ./scripts/test-backup-restore.sh
  ```

#### 每月检查 (月初第一个工作日)

- [ ] **容量规划**
  - 分析资源使用趋势
  - 评估扩容需求
  - 更新容量规划文档

- [ ] **灾备演练**
  - 执行灾备切换演练
  - 验证RTO/RPO指标
  - 更新灾备流程文档

- [ ] **安全审计**
  - 执行安全扫描
  - 审查访问日志
  - 更新安全策略

### 关键指标监控

#### 系统指标

| 指标 | 正常范围 | 警告阈值 | 严重阈值 | 检查频率 |
|------|----------|----------|----------|----------|
| CPU使用率 | < 70% | 70-85% | > 85% | 1分钟 |
| 内存使用率 | < 80% | 80-90% | > 90% | 1分钟 |
| 磁盘使用率 | < 80% | 80-90% | > 90% | 5分钟 |
| 网络延迟 | < 10ms | 10-50ms | > 50ms | 1分钟 |
| 磁盘I/O | < 80% | 80-90% | > 90% | 1分钟 |

#### 应用指标

| 指标 | 正常范围 | 警告阈值 | 严重阈值 | 检查频率 |
|------|----------|----------|----------|----------|
| 响应时间 | < 200ms | 200-500ms | > 500ms | 1分钟 |
| 错误率 | < 1% | 1-5% | > 5% | 1分钟 |
| QPS | 正常波动 | 异常波动 | 服务不可用 | 1分钟 |
| 连接数 | < 80% | 80-90% | > 90% | 1分钟 |
| 队列长度 | < 100 | 100-500 | > 500 | 1分钟 |

#### 业务指标

| 指标 | 正常范围 | 警告阈值 | 严重阈值 | 检查频率 |
|------|----------|----------|----------|----------|
| 交易成功率 | > 99% | 95-99% | < 95% | 5分钟 |
| 用户登录成功率 | > 98% | 95-98% | < 95% | 5分钟 |
| 资金到账时间 | < 2小时 | 2-4小时 | > 4小时 | 15分钟 |
| 风险评估延迟 | < 30秒 | 30-60秒 | > 60秒 | 1分钟 |

## 🚨 告警处理

### 告警级别定义

#### P0 - 严重 (Critical)
- **定义**: 系统完全不可用或核心功能受到严重影响
- **响应时间**: 5分钟内
- **处理时间**: 1小时内恢复
- **通知方式**: 电话 + 短信 + 邮件 + 钉钉
- **升级机制**: 15分钟无响应自动升级

#### P1 - 高 (High)
- **定义**: 重要功能受影响，但系统基本可用
- **响应时间**: 15分钟内
- **处理时间**: 4小时内恢复
- **通知方式**: 短信 + 邮件 + 钉钉
- **升级机制**: 30分钟无响应自动升级

#### P2 - 中 (Medium)
- **定义**: 非核心功能受影响或性能下降
- **响应时间**: 1小时内
- **处理时间**: 24小时内恢复
- **通知方式**: 邮件 + 钉钉
- **升级机制**: 2小时无响应自动升级

#### P3 - 低 (Low)
- **定义**: 轻微问题，不影响用户使用
- **响应时间**: 4小时内
- **处理时间**: 72小时内恢复
- **通知方式**: 邮件
- **升级机制**: 无自动升级

### 告警处理流程

```mermaid
flowchart TD
    A[告警触发] --> B[自动通知]
    B --> C[值班工程师确认]
    C --> D{告警级别}
    D -->|P0| E[立即处理]
    D -->|P1| F[15分钟内响应]
    D -->|P2| G[1小时内响应]
    D -->|P3| H[4小时内响应]
    E --> I[问题诊断]
    F --> I
    G --> I
    H --> I
    I --> J{能否快速解决}
    J -->|是| K[执行解决方案]
    J -->|否| L[升级处理]
    K --> M[验证修复]
    L --> N[通知上级]
    M --> O{修复成功}
    O -->|是| P[关闭告警]
    O -->|否| Q[继续处理]
    P --> R[事后分析]
    Q --> I
    N --> I
```

### 常见告警处理

#### 1. 服务不可用

**告警**: `ServiceDown: product-service is down`

**处理步骤**:
```bash
# 1. 检查服务状态
docker-compose ps product-service

# 2. 查看服务日志
docker-compose logs --tail=100 product-service

# 3. 检查资源使用
docker stats product-service

# 4. 重启服务
docker-compose restart product-service

# 5. 验证服务恢复
curl -s http://localhost:8081/actuator/health
```

#### 2. 数据库连接失败

**告警**: `DatabaseConnectionFailed: Cannot connect to PostgreSQL`

**处理步骤**:
```bash
# 1. 检查数据库状态
docker-compose ps postgres

# 2. 检查数据库连接
docker exec wmp_postgres_1 pg_isready

# 3. 查看数据库日志
docker-compose logs --tail=100 postgres

# 4. 检查连接数
docker exec wmp_postgres_1 psql -U wmp_user -d wealth_management -c "SELECT count(*) FROM pg_stat_activity;"

# 5. 如需重启数据库
docker-compose restart postgres
```

#### 3. 内存使用率过高

**告警**: `HighMemoryUsage: Memory usage > 90%`

**处理步骤**:
```bash
# 1. 检查内存使用详情
free -h
docker stats --no-stream

# 2. 找出内存占用最高的容器
docker stats --format "table {{.Container}}\t{{.MemUsage}}\t{{.MemPerc}}" --no-stream | sort -k3 -nr

# 3. 检查是否有内存泄漏
./scripts/check-memory-leak.sh

# 4. 清理系统缓存（谨慎操作）
sudo sync && sudo echo 3 > /proc/sys/vm/drop_caches

# 5. 考虑扩容或优化应用
```

#### 4. 磁盘空间不足

**告警**: `DiskSpaceLow: Disk usage > 90%`

**处理步骤**:
```bash
# 1. 检查磁盘使用情况
df -h
du -sh /* | sort -hr | head -10

# 2. 清理Docker资源
docker system prune -a
docker volume prune

# 3. 清理日志文件
./scripts/cleanup-logs.sh

# 4. 清理临时文件
sudo find /tmp -type f -atime +7 -delete

# 5. 检查大文件
sudo find / -type f -size +1G 2>/dev/null
```

## 🔧 日常维护

### 数据库维护

#### PostgreSQL维护

```bash
# 每日维护脚本
#!/bin/bash

# 1. 检查数据库连接
docker exec wmp_postgres_1 pg_isready

# 2. 更新统计信息
docker exec wmp_postgres_1 psql -U wmp_user -d wealth_management -c "ANALYZE;"

# 3. 检查慢查询
docker exec wmp_postgres_1 psql -U wmp_user -d wealth_management -c "
SELECT query, mean_time, calls 
FROM pg_stat_statements 
ORDER BY mean_time DESC 
LIMIT 10;"

# 4. 检查数据库大小
docker exec wmp_postgres_1 psql -U wmp_user -d wealth_management -c "
SELECT pg_size_pretty(pg_database_size('wealth_management'));"

# 5. 检查连接数
docker exec wmp_postgres_1 psql -U wmp_user -d wealth_management -c "
SELECT count(*) as connections, state 
FROM pg_stat_activity 
GROUP BY state;"
```

#### MongoDB维护

```bash
# MongoDB维护脚本
#!/bin/bash

# 1. 检查MongoDB状态
docker exec wmp_mongodb_1 mongo --eval "db.adminCommand('ismaster')"

# 2. 检查数据库大小
docker exec wmp_mongodb_1 mongo wealth_management --eval "db.stats()"

# 3. 检查慢查询
docker exec wmp_mongodb_1 mongo wealth_management --eval "
db.setProfilingLevel(1, { slowms: 100 });
db.system.profile.find().limit(5).sort({ ts: -1 }).pretty();"

# 4. 压缩数据库
docker exec wmp_mongodb_1 mongo wealth_management --eval "db.runCommand({compact: 'collection_name'})"
```

#### Redis维护

```bash
# Redis维护脚本
#!/bin/bash

# 1. 检查Redis状态
docker exec wmp_redis_1 redis-cli ping

# 2. 检查内存使用
docker exec wmp_redis_1 redis-cli info memory

# 3. 检查键空间
docker exec wmp_redis_1 redis-cli info keyspace

# 4. 检查慢查询
docker exec wmp_redis_1 redis-cli slowlog get 10

# 5. 清理过期键（如果需要）
docker exec wmp_redis_1 redis-cli --scan --pattern "expired:*" | xargs -r docker exec wmp_redis_1 redis-cli del
```

### 日志管理

#### 日志轮转配置

```bash
# /etc/logrotate.d/wmp
/opt/wealth-management-platform/logs/*.log {
    daily
    missingok
    rotate 30
    compress
    delaycompress
    notifempty
    create 644 root root
    postrotate
        docker-compose -f /opt/wealth-management-platform/docker-compose.yml restart promtail
    endscript
}
```

#### 日志清理脚本

```bash
#!/bin/bash
# cleanup-logs.sh

LOG_DIR="/opt/wealth-management-platform/logs"
RETENTION_DAYS=30

# 清理应用日志
find $LOG_DIR -name "*.log" -type f -mtime +$RETENTION_DAYS -delete

# 清理Docker日志
docker system prune -f

# 清理系统日志
journalctl --vacuum-time=30d

echo "日志清理完成: $(date)"
```

### 备份管理

#### 数据备份脚本

```bash
#!/bin/bash
# backup-daily.sh

BACKUP_DIR="/backup/$(date +%Y%m%d)"
mkdir -p $BACKUP_DIR

# 1. PostgreSQL备份
docker exec wmp_postgres_1 pg_dump -U wmp_user wealth_management | gzip > $BACKUP_DIR/postgres_$(date +%H%M).sql.gz

# 2. MongoDB备份
docker exec wmp_mongodb_1 mongodump --db wealth_management --archive | gzip > $BACKUP_DIR/mongodb_$(date +%H%M).archive.gz

# 3. Redis备份
docker exec wmp_redis_1 redis-cli BGSAVE
sleep 10
docker cp wmp_redis_1:/data/dump.rdb $BACKUP_DIR/redis_$(date +%H%M).rdb

# 4. 配置文件备份
tar -czf $BACKUP_DIR/configs_$(date +%H%M).tar.gz /opt/wealth-management-platform/configs/

# 5. 上传到远程存储
./scripts/upload-backup.sh $BACKUP_DIR

echo "备份完成: $(date)"
```

#### 备份恢复脚本

```bash
#!/bin/bash
# restore-backup.sh

BACKUP_DATE=$1
BACKUP_TIME=$2

if [ -z "$BACKUP_DATE" ] || [ -z "$BACKUP_TIME" ]; then
    echo "用法: $0 <备份日期YYYYMMDD> <备份时间HHMM>"
    exit 1
fi

BACKUP_DIR="/backup/$BACKUP_DATE"

# 1. 停止服务
docker-compose down

# 2. 恢复PostgreSQL
zcat $BACKUP_DIR/postgres_$BACKUP_TIME.sql.gz | docker exec -i wmp_postgres_1 psql -U wmp_user -d wealth_management

# 3. 恢复MongoDB
zcat $BACKUP_DIR/mongodb_$BACKUP_TIME.archive.gz | docker exec -i wmp_mongodb_1 mongorestore --archive --db wealth_management

# 4. 恢复Redis
docker cp $BACKUP_DIR/redis_$BACKUP_TIME.rdb wmp_redis_1:/data/dump.rdb

# 5. 启动服务
docker-compose up -d

echo "恢复完成: $(date)"
```

## 🔄 部署管理

### 滚动更新流程

```bash
#!/bin/bash
# rolling-update.sh

SERVICE_NAME=$1
NEW_VERSION=$2

if [ -z "$SERVICE_NAME" ] || [ -z "$NEW_VERSION" ]; then
    echo "用法: $0 <服务名> <新版本>"
    exit 1
fi

# 1. 预检查
echo "开始滚动更新: $SERVICE_NAME -> $NEW_VERSION"

# 2. 拉取新镜像
docker pull wmp/$SERVICE_NAME:$NEW_VERSION

# 3. 更新docker-compose.yml
sed -i "s|wmp/$SERVICE_NAME:.*|wmp/$SERVICE_NAME:$NEW_VERSION|g" docker-compose.yml

# 4. 执行滚动更新
docker-compose up -d --no-deps $SERVICE_NAME

# 5. 健康检查
echo "等待服务启动..."
sleep 30

# 6. 验证服务健康
if curl -f http://localhost:8081/actuator/health > /dev/null 2>&1; then
    echo "服务更新成功"
else
    echo "服务更新失败，开始回滚"
    ./scripts/rollback.sh $SERVICE_NAME
    exit 1
fi

echo "滚动更新完成: $(date)"
```

### 回滚流程

```bash
#!/bin/bash
# rollback.sh

SERVICE_NAME=$1
TARGET_VERSION=$2

# 1. 获取上一个版本（如果未指定）
if [ -z "$TARGET_VERSION" ]; then
    TARGET_VERSION=$(docker images wmp/$SERVICE_NAME --format "table {{.Tag}}" | sed -n '2p')
fi

echo "开始回滚: $SERVICE_NAME -> $TARGET_VERSION"

# 2. 更新配置
sed -i "s|wmp/$SERVICE_NAME:.*|wmp/$SERVICE_NAME:$TARGET_VERSION|g" docker-compose.yml

# 3. 执行回滚
docker-compose up -d --no-deps $SERVICE_NAME

# 4. 验证回滚
sleep 30
if curl -f http://localhost:8081/actuator/health > /dev/null 2>&1; then
    echo "回滚成功"
else
    echo "回滚失败，需要人工介入"
    exit 1
fi

echo "回滚完成: $(date)"
```

## 🔒 安全管理

### 安全检查清单

#### 每日安全检查

- [ ] **访问日志审计**
  ```bash
  # 检查异常登录
  ./scripts/check-suspicious-logins.sh
  
  # 检查API调用异常
  ./scripts/check-api-anomalies.sh
  
  # 检查权限变更
  ./scripts/check-permission-changes.sh
  ```

- [ ] **系统安全状态**
  ```bash
  # 检查开放端口
  nmap -sT localhost
  
  # 检查进程状态
  ps aux | grep -E '(postgres|mongo|redis|java)'
  
  # 检查文件权限
  ./scripts/check-file-permissions.sh
  ```

#### 每周安全检查

- [ ] **漏洞扫描**
  ```bash
  # Docker镜像安全扫描
  docker scan wmp/product-service:latest
  
  # 依赖漏洞检查
  ./scripts/dependency-vulnerability-scan.sh
  
  # 系统漏洞检查
  sudo apt list --upgradable
  ```

- [ ] **证书检查**
  ```bash
  # 检查SSL证书有效期
  openssl x509 -in /etc/ssl/certs/wmp.crt -text -noout | grep "Not After"
  
  # 检查证书链
  openssl verify -CAfile /etc/ssl/certs/ca-certificates.crt /etc/ssl/certs/wmp.crt
  ```

### 安全事件响应

#### 安全事件分类

| 级别 | 描述 | 响应时间 | 处理流程 |
|------|------|----------|----------|
| S1 | 数据泄露、系统被入侵 | 立即 | 隔离系统、通知管理层、启动应急预案 |
| S2 | 恶意攻击、权限滥用 | 15分钟 | 阻断攻击、分析日志、加强防护 |
| S3 | 异常访问、可疑行为 | 1小时 | 监控观察、记录分析、预防措施 |
| S4 | 安全配置问题 | 4小时 | 修复配置、更新策略、文档记录 |

#### 安全事件处理流程

```bash
#!/bin/bash
# security-incident-response.sh

INCIDENT_TYPE=$1
SEVERITY=$2

case $SEVERITY in
    "S1")
        echo "严重安全事件，立即隔离系统"
        # 隔离受影响的服务
        docker-compose stop
        # 通知安全团队
        ./scripts/notify-security-team.sh "S1" "$INCIDENT_TYPE"
        # 保存现场
        ./scripts/preserve-evidence.sh
        ;;
    "S2")
        echo "高级安全事件，阻断攻击"
        # 更新防火墙规则
        ./scripts/block-malicious-ips.sh
        # 分析攻击模式
        ./scripts/analyze-attack-pattern.sh
        ;;
    "S3")
        echo "中级安全事件，加强监控"
        # 增加监控频率
        ./scripts/enhance-monitoring.sh
        # 记录可疑行为
        ./scripts/log-suspicious-activity.sh
        ;;
    "S4")
        echo "低级安全事件，修复配置"
        # 修复安全配置
        ./scripts/fix-security-config.sh
        ;;
esac
```

## 📊 性能优化

### 性能监控指标

#### 应用性能指标

```bash
# 生成性能报告
#!/bin/bash
# performance-report.sh

REPORT_DATE=$(date +%Y%m%d)
REPORT_FILE="/tmp/performance_report_$REPORT_DATE.txt"

echo "=== 财富管理平台性能报告 ===" > $REPORT_FILE
echo "生成时间: $(date)" >> $REPORT_FILE
echo "" >> $REPORT_FILE

# 1. 系统资源使用
echo "=== 系统资源使用 ===" >> $REPORT_FILE
top -bn1 | head -20 >> $REPORT_FILE
echo "" >> $REPORT_FILE

# 2. 容器资源使用
echo "=== 容器资源使用 ===" >> $REPORT_FILE
docker stats --no-stream >> $REPORT_FILE
echo "" >> $REPORT_FILE

# 3. 数据库性能
echo "=== 数据库性能 ===" >> $REPORT_FILE
docker exec wmp_postgres_1 psql -U wmp_user -d wealth_management -c "
SELECT query, mean_time, calls 
FROM pg_stat_statements 
ORDER BY mean_time DESC 
LIMIT 10;" >> $REPORT_FILE

# 4. 应用响应时间
echo "=== 应用响应时间 ===" >> $REPORT_FILE
for service in product trading account risk notification; do
    response_time=$(curl -o /dev/null -s -w '%{time_total}' http://localhost:808${service:0:1}/actuator/health)
    echo "$service-service: ${response_time}s" >> $REPORT_FILE
done

echo "性能报告已生成: $REPORT_FILE"
```

### 性能优化建议

#### JVM调优

```bash
# 微服务JVM优化参数
JAVA_OPTS="
-Xms1g -Xmx2g
-XX:+UseG1GC
-XX:MaxGCPauseMillis=200
-XX:+HeapDumpOnOutOfMemoryError
-XX:HeapDumpPath=/tmp/heapdump
-XX:+PrintGCDetails
-XX:+PrintGCTimeStamps
-XX:+PrintGCApplicationStoppedTime
-Xloggc:/tmp/gc.log
-XX:+UseGCLogFileRotation
-XX:NumberOfGCLogFiles=5
-XX:GCLogFileSize=10M
"
```

#### 数据库优化

```sql
-- PostgreSQL性能优化
-- postgresql.conf 关键参数
shared_buffers = 256MB                 -- 共享缓冲区
effective_cache_size = 1GB             -- 有效缓存大小
maintenance_work_mem = 64MB            -- 维护工作内存
checkpoint_completion_target = 0.9     -- 检查点完成目标
wal_buffers = 16MB                     -- WAL缓冲区
default_statistics_target = 100        -- 统计信息目标
random_page_cost = 1.1                 -- 随机页面成本
effective_io_concurrency = 200         -- 有效IO并发

-- 创建必要的索引
CREATE INDEX CONCURRENTLY idx_orders_account_id ON orders(account_id);
CREATE INDEX CONCURRENTLY idx_orders_created_at ON orders(created_at);
CREATE INDEX CONCURRENTLY idx_transactions_account_id ON transactions(account_id);
```

## 📋 运维脚本

### 健康检查脚本

```bash
#!/bin/bash
# health-check.sh

SERVICE_NAME=$1
EXIT_CODE=0

check_service() {
    local service=$1
    local port=$2
    local endpoint=$3
    
    echo "检查 $service..."
    
    # 检查容器状态
    if ! docker-compose ps $service | grep -q "Up"; then
        echo "❌ $service 容器未运行"
        EXIT_CODE=1
        return
    fi
    
    # 检查端口
    if ! nc -z localhost $port; then
        echo "❌ $service 端口 $port 不可达"
        EXIT_CODE=1
        return
    fi
    
    # 检查健康端点
    if [ -n "$endpoint" ]; then
        if curl -f -s "$endpoint" > /dev/null; then
            echo "✅ $service 健康检查通过"
        else
            echo "❌ $service 健康检查失败"
            EXIT_CODE=1
        fi
    else
        echo "✅ $service 基础检查通过"
    fi
}

if [ -n "$SERVICE_NAME" ]; then
    case $SERVICE_NAME in
        "product-service")
            check_service "product-service" 8081 "http://localhost:8081/actuator/health"
            ;;
        "trading-service")
            check_service "trading-service" 8082 "http://localhost:8082/actuator/health"
            ;;
        "account-service")
            check_service "account-service" 8083 "http://localhost:8083/actuator/health"
            ;;
        "risk-service")
            check_service "risk-service" 8084 "http://localhost:8084/actuator/health"
            ;;
        "notification-service")
            check_service "notification-service" 8085 "http://localhost:8085/actuator/health"
            ;;
        *)
            echo "未知服务: $SERVICE_NAME"
            exit 1
            ;;
    esac
else
    # 检查所有服务
    check_service "product-service" 8081 "http://localhost:8081/actuator/health"
    check_service "trading-service" 8082 "http://localhost:8082/actuator/health"
    check_service "account-service" 8083 "http://localhost:8083/actuator/health"
    check_service "risk-service" 8084 "http://localhost:8084/actuator/health"
    check_service "notification-service" 8085 "http://localhost:8085/actuator/health"
    
    # 检查基础设施
    check_service "postgres" 5432
    check_service "mongodb" 27017
    check_service "redis" 6379
    check_service "rabbitmq" 5672
    check_service "consul" 8500
fi

exit $EXIT_CODE
```

### 自动化运维脚本

```bash
#!/bin/bash
# auto-ops.sh - 自动化运维脚本

LOG_FILE="/var/log/auto-ops.log"

log() {
    echo "$(date '+%Y-%m-%d %H:%M:%S') - $1" | tee -a $LOG_FILE
}

# 1. 系统资源检查
check_resources() {
    log "开始系统资源检查"
    
    # 检查磁盘空间
    DISK_USAGE=$(df / | awk 'NR==2 {print $5}' | sed 's/%//')
    if [ $DISK_USAGE -gt 85 ]; then
        log "警告: 磁盘使用率 ${DISK_USAGE}%，开始清理"
        ./scripts/cleanup-logs.sh
        docker system prune -f
    fi
    
    # 检查内存使用
    MEM_USAGE=$(free | awk 'NR==2{printf "%.0f", $3*100/$2}')
    if [ $MEM_USAGE -gt 90 ]; then
        log "警告: 内存使用率 ${MEM_USAGE}%"
        # 可以考虑重启某些服务或清理缓存
    fi
    
    log "系统资源检查完成"
}

# 2. 服务健康检查
check_services() {
    log "开始服务健康检查"
    
    if ! ./scripts/health-check.sh; then
        log "发现服务异常，尝试自动修复"
        
        # 重启异常服务
        docker-compose restart
        
        # 等待服务启动
        sleep 60
        
        # 再次检查
        if ./scripts/health-check.sh; then
            log "服务自动修复成功"
        else
            log "服务自动修复失败，需要人工介入"
            # 发送告警
            ./scripts/send-alert.sh "服务自动修复失败" "critical"
        fi
    else
        log "所有服务运行正常"
    fi
}

# 3. 数据库维护
maintain_databases() {
    log "开始数据库维护"
    
    # PostgreSQL维护
    docker exec wmp_postgres_1 psql -U wmp_user -d wealth_management -c "ANALYZE;"
    
    # 检查数据库连接数
    CONN_COUNT=$(docker exec wmp_postgres_1 psql -U wmp_user -d wealth_management -t -c "SELECT count(*) FROM pg_stat_activity;" | xargs)
    if [ $CONN_COUNT -gt 80 ]; then
        log "警告: 数据库连接数过多 ($CONN_COUNT)"
    fi
    
    log "数据库维护完成"
}

# 4. 备份检查
check_backups() {
    log "开始备份检查"
    
    BACKUP_DIR="/backup/$(date +%Y%m%d)"
    if [ ! -d "$BACKUP_DIR" ]; then
        log "今日备份不存在，开始执行备份"
        ./scripts/backup-daily.sh
    else
        log "今日备份已存在"
    fi
    
    # 清理旧备份
    find /backup -type d -mtime +30 -exec rm -rf {} \;
    
    log "备份检查完成"
}

# 主函数
main() {
    log "=== 开始自动化运维检查 ==="
    
    check_resources
    check_services
    maintain_databases
    check_backups
    
    log "=== 自动化运维检查完成 ==="
}

# 执行主函数
main
```

## 📞 应急联系

### 联系方式

| 角色 | 姓名 | 电话 | 邮箱 | 备注 |
|------|------|------|------|------|
| 运维主管 | 张三 | 138-0000-0001 | zhang.san@wmp.com | 7x24小时 |
| 系统工程师 | 李四 | 138-0000-0002 | li.si@wmp.com | 工作时间 |
| 数据库管理员 | 王五 | 138-0000-0003 | wang.wu@wmp.com | 7x24小时 |
| 网络工程师 | 赵六 | 138-0000-0004 | zhao.liu@wmp.com | 工作时间 |
| 安全工程师 | 钱七 | 138-0000-0005 | qian.qi@wmp.com | 7x24小时 |

### 升级流程

```
P0/P1告警 → 值班工程师(5分钟) → 运维主管(15分钟) → 技术总监(30分钟) → CTO(1小时)
```

### 外部支持

| 服务商 | 联系方式 | 服务内容 |
|--------|----------|----------|
| 阿里云 | 400-xxx-xxxx | 云服务支持 |
| 华为云 | 400-xxx-xxxx | 云服务支持 |
| Oracle | 400-xxx-xxxx | 数据库支持 |
| Redis Labs | support@redis.com | Redis支持 |

---

**注意**: 本运维手册需要定期更新，确保所有信息的准确性和时效性。所有运维人员都应熟悉本手册的内容和流程。