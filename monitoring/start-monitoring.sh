#!/bin/bash

# 财富管理平台监控系统启动脚本
# 用于启动Prometheus、Grafana、Alertmanager等监控组件

set -e

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# 日志函数
log_info() {
    echo -e "${BLUE}[INFO]${NC} $1"
}

log_success() {
    echo -e "${GREEN}[SUCCESS]${NC} $1"
}

log_warning() {
    echo -e "${YELLOW}[WARNING]${NC} $1"
}

log_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

# 检查Docker和Docker Compose
check_prerequisites() {
    log_info "检查系统依赖..."
    
    if ! command -v docker &> /dev/null; then
        log_error "Docker未安装，请先安装Docker"
        exit 1
    fi
    
    if ! command -v docker-compose &> /dev/null; then
        log_error "Docker Compose未安装，请先安装Docker Compose"
        exit 1
    fi
    
    # 检查Docker是否运行
    if ! docker info &> /dev/null; then
        log_error "Docker服务未运行，请启动Docker服务"
        exit 1
    fi
    
    log_success "系统依赖检查通过"
}

# 创建网络
create_network() {
    log_info "创建Docker网络..."
    
    if ! docker network ls | grep -q "wmp-network"; then
        docker network create wmp-network
        log_success "Docker网络 wmp-network 创建成功"
    else
        log_info "Docker网络 wmp-network 已存在"
    fi
}

# 创建必要的目录
create_directories() {
    log_info "创建必要的目录..."
    
    mkdir -p /var/log/wmp
    mkdir -p /var/log/wmp/product-service
    mkdir -p /var/log/wmp/trading-service
    mkdir -p /var/log/wmp/account-service
    mkdir -p /var/log/wmp/risk-service
    mkdir -p /var/log/wmp/notification-service
    
    # 设置目录权限
    chmod 755 /var/log/wmp
    chmod 755 /var/log/wmp/*
    
    log_success "目录创建完成"
}

# 启动基础设施服务（如果需要）
start_infrastructure() {
    log_info "检查基础设施服务..."
    
    # 检查是否需要启动基础设施
    if [ "$1" = "--with-infra" ]; then
        log_info "启动基础设施服务..."
        cd ..
        docker-compose up -d postgres mongodb redis rabbitmq consul
        cd monitoring
        log_success "基础设施服务启动完成"
    else
        log_info "跳过基础设施服务启动（使用 --with-infra 参数可同时启动）"
    fi
}

# 启动监控服务
start_monitoring() {
    log_info "启动监控服务..."
    
    # 启动监控组件
    docker-compose -f docker-compose.monitoring.yml up -d
    
    log_success "监控服务启动完成"
}

# 等待服务就绪
wait_for_services() {
    log_info "等待服务启动..."
    
    # 等待Prometheus
    log_info "等待Prometheus启动..."
    timeout=60
    while [ $timeout -gt 0 ]; do
        if curl -s http://localhost:9090/-/healthy > /dev/null 2>&1; then
            log_success "Prometheus已就绪"
            break
        fi
        sleep 2
        timeout=$((timeout-2))
    done
    
    if [ $timeout -le 0 ]; then
        log_warning "Prometheus启动超时，请检查日志"
    fi
    
    # 等待Grafana
    log_info "等待Grafana启动..."
    timeout=60
    while [ $timeout -gt 0 ]; do
        if curl -s http://localhost:3000/api/health > /dev/null 2>&1; then
            log_success "Grafana已就绪"
            break
        fi
        sleep 2
        timeout=$((timeout-2))
    done
    
    if [ $timeout -le 0 ]; then
        log_warning "Grafana启动超时，请检查日志"
    fi
    
    # 等待Alertmanager
    log_info "等待Alertmanager启动..."
    timeout=60
    while [ $timeout -gt 0 ]; do
        if curl -s http://localhost:9093/-/healthy > /dev/null 2>&1; then
            log_success "Alertmanager已就绪"
            break
        fi
        sleep 2
        timeout=$((timeout-2))
    done
    
    if [ $timeout -le 0 ]; then
        log_warning "Alertmanager启动超时，请检查日志"
    fi
}

# 显示服务状态
show_status() {
    log_info "监控服务状态:"
    echo
    docker-compose -f docker-compose.monitoring.yml ps
    echo
}

# 显示访问信息
show_access_info() {
    log_success "监控系统启动完成！"
    echo
    echo "=== 服务访问地址 ==="
    echo "📊 Grafana (可视化):     http://localhost:3000"
    echo "   用户名: admin"
    echo "   密码: admin123"
    echo
    echo "📈 Prometheus (指标):    http://localhost:9090"
    echo "🚨 Alertmanager (告警):  http://localhost:9093"
    echo "🔍 Jaeger (链路追踪):    http://localhost:16686"
    echo "📋 Loki (日志):          http://localhost:3100"
    echo
    echo "=== 导出器地址 ==="
    echo "🖥️  Node Exporter:       http://localhost:9100"
    echo "🐳 cAdvisor:             http://localhost:8080"
    echo "🔴 Redis Exporter:       http://localhost:9121"
    echo "🐘 PostgreSQL Exporter:  http://localhost:9187"
    echo "🍃 MongoDB Exporter:     http://localhost:9216"
    echo "🐰 RabbitMQ Exporter:    http://localhost:9419"
    echo
    echo "=== 常用命令 ==="
    echo "查看日志: docker-compose -f docker-compose.monitoring.yml logs -f [service_name]"
    echo "停止服务: docker-compose -f docker-compose.monitoring.yml down"
    echo "重启服务: docker-compose -f docker-compose.monitoring.yml restart [service_name]"
    echo
}

# 主函数
main() {
    echo "=== 财富管理平台监控系统启动脚本 ==="
    echo
    
    check_prerequisites
    create_network
    create_directories
    start_infrastructure "$1"
    start_monitoring
    wait_for_services
    show_status
    show_access_info
    
    log_success "监控系统启动完成！"
}

# 脚本入口
if [ "$1" = "--help" ] || [ "$1" = "-h" ]; then
    echo "用法: $0 [选项]"
    echo
    echo "选项:"
    echo "  --with-infra    同时启动基础设施服务"
    echo "  --help, -h      显示帮助信息"
    echo
    echo "示例:"
    echo "  $0                启动监控服务"
    echo "  $0 --with-infra   启动监控服务和基础设施"
    exit 0
fi

main "$@"