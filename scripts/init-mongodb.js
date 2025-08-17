// 财富管理平台 MongoDB 初始化脚本
// Database: Wealth Management Platform (WMP) - Notification Service
// Version: 1.0
// Created: 2024

// ============================================================================
// 1. 创建数据库和用户
// ============================================================================

// 切换到admin数据库
db = db.getSiblingDB('admin');

// 创建通知服务用户
db.createUser({
  user: "wmp_notification_user",
  pwd: "wmp_notification_2024!",
  roles: [
    {
      role: "readWrite",
      db: "wmp_notification"
    },
    {
      role: "dbAdmin",
      db: "wmp_notification"
    }
  ]
});

// 切换到通知服务数据库
db = db.getSiblingDB('wmp_notification');

// ============================================================================
// 2. 创建集合和索引
// ============================================================================

// 2.1 通知集合 (notifications)
db.createCollection("notifications", {
  validator: {
    $jsonSchema: {
      bsonType: "object",
      required: ["notificationId", "userId", "notificationType", "category", "priority", "status", "title", "content"],
      properties: {
        notificationId: {
          bsonType: "string",
          description: "通知唯一标识，必填"
        },
        userId: {
          bsonType: "string",
          description: "用户ID，必填"
        },
        accountId: {
          bsonType: "string",
          description: "账户ID"
        },
        notificationType: {
          bsonType: "string",
          enum: ["EMAIL", "SMS", "PUSH", "IN_APP", "WECHAT", "WEBHOOK"],
          description: "通知类型，必填"
        },
        category: {
          bsonType: "string",
          enum: ["SYSTEM", "TRANSACTION", "RISK", "MARKETING", "COMPLIANCE", "ACCOUNT", "PRODUCT"],
          description: "通知分类，必填"
        },
        priority: {
          bsonType: "string",
          enum: ["LOW", "MEDIUM", "HIGH", "URGENT"],
          description: "优先级，必填"
        },
        status: {
          bsonType: "string",
          enum: ["PENDING", "SENDING", "SENT", "DELIVERED", "READ", "FAILED", "CANCELLED", "EXPIRED"],
          description: "通知状态，必填"
        },
        title: {
          bsonType: "string",
          maxLength: 200,
          description: "通知标题，必填"
        },
        content: {
          bsonType: "string",
          description: "通知内容，必填"
        },
        templateId: {
          bsonType: "string",
          description: "模板ID"
        },
        templateData: {
          bsonType: "object",
          description: "模板数据"
        },
        channels: {
          bsonType: "array",
          items: {
            bsonType: "string"
          },
          description: "发送渠道列表"
        },
        scheduledTime: {
          bsonType: "date",
          description: "计划发送时间"
        },
        sentTime: {
          bsonType: "date",
          description: "实际发送时间"
        },
        deliveredTime: {
          bsonType: "date",
          description: "送达时间"
        },
        readTime: {
          bsonType: "date",
          description: "阅读时间"
        },
        expiryTime: {
          bsonType: "date",
          description: "过期时间"
        },
        retryCount: {
          bsonType: "int",
          minimum: 0,
          description: "重试次数"
        },
        maxRetries: {
          bsonType: "int",
          minimum: 0,
          description: "最大重试次数"
        },
        failureReason: {
          bsonType: "string",
          description: "失败原因"
        },
        relatedEntityType: {
          bsonType: "string",
          enum: ["ORDER", "ACCOUNT", "PRODUCT", "RISK_ASSESSMENT", "RISK_MONITORING", "TRANSACTION"],
          description: "关联实体类型"
        },
        relatedEntityId: {
          bsonType: "string",
          description: "关联实体ID"
        },
        sourceSystem: {
          bsonType: "string",
          description: "来源系统"
        },
        tags: {
          bsonType: "array",
          items: {
            bsonType: "string"
          },
          description: "标签列表"
        },
        extendedProperties: {
          bsonType: "object",
          description: "扩展属性"
        },
        createdAt: {
          bsonType: "date",
          description: "创建时间"
        },
        createdBy: {
          bsonType: "string",
          description: "创建人"
        },
        updatedAt: {
          bsonType: "date",
          description: "更新时间"
        },
        updatedBy: {
          bsonType: "string",
          description: "更新人"
        },
        version: {
          bsonType: "int",
          minimum: 1,
          description: "版本号"
        }
      }
    }
  }
});

// 创建通知集合索引
db.notifications.createIndex({ "notificationId": 1 }, { unique: true, name: "idx_notifications_id" });
db.notifications.createIndex({ "userId": 1 }, { name: "idx_notifications_user" });
db.notifications.createIndex({ "accountId": 1 }, { name: "idx_notifications_account" });
db.notifications.createIndex({ "notificationType": 1 }, { name: "idx_notifications_type" });
db.notifications.createIndex({ "category": 1 }, { name: "idx_notifications_category" });
db.notifications.createIndex({ "status": 1 }, { name: "idx_notifications_status" });
db.notifications.createIndex({ "priority": 1 }, { name: "idx_notifications_priority" });
db.notifications.createIndex({ "scheduledTime": 1 }, { name: "idx_notifications_scheduled" });
db.notifications.createIndex({ "sentTime": 1 }, { name: "idx_notifications_sent" });
db.notifications.createIndex({ "createdAt": 1 }, { name: "idx_notifications_created" });
db.notifications.createIndex({ "expiryTime": 1 }, { name: "idx_notifications_expiry" });
db.notifications.createIndex({ "tags": 1 }, { name: "idx_notifications_tags" });
db.notifications.createIndex({ "relatedEntityType": 1, "relatedEntityId": 1 }, { name: "idx_notifications_related_entity" });
db.notifications.createIndex({ "userId": 1, "status": 1 }, { name: "idx_notifications_user_status" });
db.notifications.createIndex({ "userId": 1, "category": 1 }, { name: "idx_notifications_user_category" });
db.notifications.createIndex({ "status": 1, "scheduledTime": 1 }, { name: "idx_notifications_status_scheduled" });
db.notifications.createIndex({ "createdAt": 1, "status": 1 }, { name: "idx_notifications_created_status" });

// 2.2 通知模板集合 (notification_templates)
db.createCollection("notification_templates", {
  validator: {
    $jsonSchema: {
      bsonType: "object",
      required: ["templateCode", "templateName", "notificationType", "channel", "language", "category", "status", "content"],
      properties: {
        templateCode: {
          bsonType: "string",
          description: "模板编码，必填"
        },
        templateName: {
          bsonType: "string",
          maxLength: 200,
          description: "模板名称，必填"
        },
        description: {
          bsonType: "string",
          description: "模板描述"
        },
        notificationType: {
          bsonType: "string",
          enum: ["EMAIL", "SMS", "PUSH", "IN_APP", "WECHAT", "WEBHOOK"],
          description: "通知类型，必填"
        },
        channel: {
          bsonType: "string",
          description: "发送渠道，必填"
        },
        language: {
          bsonType: "string",
          enum: ["zh-CN", "en-US", "zh-TW"],
          description: "语言，必填"
        },
        category: {
          bsonType: "string",
          enum: ["SYSTEM", "TRANSACTION", "RISK", "MARKETING", "COMPLIANCE", "ACCOUNT", "PRODUCT"],
          description: "模板分类，必填"
        },
        status: {
          bsonType: "string",
          enum: ["ACTIVE", "INACTIVE", "DRAFT", "ARCHIVED"],
          description: "模板状态，必填"
        },
        subject: {
          bsonType: "string",
          maxLength: 200,
          description: "主题"
        },
        content: {
          bsonType: "string",
          description: "模板内容，必填"
        },
        contentType: {
          bsonType: "string",
          enum: ["TEXT", "HTML", "MARKDOWN"],
          description: "内容类型"
        },
        templateEngine: {
          bsonType: "string",
          enum: ["FREEMARKER", "VELOCITY", "THYMELEAF", "MUSTACHE"],
          description: "模板引擎"
        },
        variables: {
          bsonType: "array",
          items: {
            bsonType: "object",
            properties: {
              name: { bsonType: "string" },
              type: { bsonType: "string" },
              required: { bsonType: "bool" },
              defaultValue: { bsonType: "string" },
              description: { bsonType: "string" }
            }
          },
          description: "模板变量定义"
        },
        validationRules: {
          bsonType: "object",
          description: "验证规则"
        },
        priority: {
          bsonType: "int",
          minimum: 1,
          maximum: 10,
          description: "优先级"
        },
        effectiveTime: {
          bsonType: "date",
          description: "生效时间"
        },
        expiryTime: {
          bsonType: "date",
          description: "过期时间"
        },
        usageCount: {
          bsonType: "int",
          minimum: 0,
          description: "使用次数"
        },
        lastUsedTime: {
          bsonType: "date",
          description: "最后使用时间"
        },
        version: {
          bsonType: "int",
          minimum: 1,
          description: "版本号"
        },
        isDefault: {
          bsonType: "bool",
          description: "是否默认模板"
        },
        approvalStatus: {
          bsonType: "string",
          enum: ["PENDING", "APPROVED", "REJECTED"],
          description: "审核状态"
        },
        approvedBy: {
          bsonType: "string",
          description: "审核人"
        },
        approvedAt: {
          bsonType: "date",
          description: "审核时间"
        },
        tags: {
          bsonType: "array",
          items: {
            bsonType: "string"
          },
          description: "标签列表"
        },
        extendedProperties: {
          bsonType: "object",
          description: "扩展属性"
        },
        createdAt: {
          bsonType: "date",
          description: "创建时间"
        },
        createdBy: {
          bsonType: "string",
          description: "创建人"
        },
        updatedAt: {
          bsonType: "date",
          description: "更新时间"
        },
        updatedBy: {
          bsonType: "string",
          description: "更新人"
        }
      }
    }
  }
});

// 创建通知模板集合索引
db.notification_templates.createIndex({ "templateCode": 1 }, { unique: true, name: "idx_templates_code" });
db.notification_templates.createIndex({ "templateName": 1 }, { name: "idx_templates_name" });
db.notification_templates.createIndex({ "notificationType": 1 }, { name: "idx_templates_type" });
db.notification_templates.createIndex({ "channel": 1 }, { name: "idx_templates_channel" });
db.notification_templates.createIndex({ "language": 1 }, { name: "idx_templates_language" });
db.notification_templates.createIndex({ "category": 1 }, { name: "idx_templates_category" });
db.notification_templates.createIndex({ "status": 1 }, { name: "idx_templates_status" });
db.notification_templates.createIndex({ "approvalStatus": 1 }, { name: "idx_templates_approval" });
db.notification_templates.createIndex({ "isDefault": 1 }, { name: "idx_templates_default" });
db.notification_templates.createIndex({ "effectiveTime": 1 }, { name: "idx_templates_effective" });
db.notification_templates.createIndex({ "expiryTime": 1 }, { name: "idx_templates_expiry" });
db.notification_templates.createIndex({ "usageCount": 1 }, { name: "idx_templates_usage" });
db.notification_templates.createIndex({ "lastUsedTime": 1 }, { name: "idx_templates_last_used" });
db.notification_templates.createIndex({ "createdAt": 1 }, { name: "idx_templates_created" });
db.notification_templates.createIndex({ "tags": 1 }, { name: "idx_templates_tags" });
db.notification_templates.createIndex({ "notificationType": 1, "category": 1 }, { name: "idx_templates_type_category" });
db.notification_templates.createIndex({ "status": 1, "effectiveTime": 1 }, { name: "idx_templates_status_effective" });

// 2.3 通知日志集合 (notification_logs)
db.createCollection("notification_logs", {
  validator: {
    $jsonSchema: {
      bsonType: "object",
      required: ["logId", "notificationId", "operationType", "operationStatus", "operationTime"],
      properties: {
        logId: {
          bsonType: "string",
          description: "日志ID，必填"
        },
        notificationId: {
          bsonType: "string",
          description: "通知ID，必填"
        },
        userId: {
          bsonType: "string",
          description: "用户ID"
        },
        operationType: {
          bsonType: "string",
          enum: ["CREATE", "SEND", "DELIVER", "READ", "RETRY", "CANCEL", "EXPIRE", "UPDATE", "DELETE"],
          description: "操作类型，必填"
        },
        operationStatus: {
          bsonType: "string",
          enum: ["SUCCESS", "FAILED", "PENDING", "TIMEOUT", "CANCELLED"],
          description: "操作状态，必填"
        },
        notificationChannel: {
          bsonType: "string",
          enum: ["EMAIL", "SMS", "PUSH", "IN_APP", "WECHAT", "WEBHOOK"],
          description: "通知渠道"
        },
        operationTime: {
          bsonType: "date",
          description: "操作时间，必填"
        },
        processingTime: {
          bsonType: "int",
          minimum: 0,
          description: "处理时间（毫秒）"
        },
        operator: {
          bsonType: "string",
          description: "操作员"
        },
        operationSource: {
          bsonType: "string",
          enum: ["SYSTEM", "USER", "API", "SCHEDULER", "WEBHOOK"],
          description: "操作来源"
        },
        sessionId: {
          bsonType: "string",
          description: "会话ID"
        },
        traceId: {
          bsonType: "string",
          description: "跟踪ID"
        },
        errorCode: {
          bsonType: "string",
          description: "错误代码"
        },
        errorMessage: {
          bsonType: "string",
          description: "错误消息"
        },
        requestData: {
          bsonType: "object",
          description: "请求数据"
        },
        responseData: {
          bsonType: "object",
          description: "响应数据"
        },
        externalSystemResponse: {
          bsonType: "object",
          description: "外部系统响应"
        },
        deliveryReceipt: {
          bsonType: "object",
          description: "投递回执"
        },
        userInteraction: {
          bsonType: "object",
          description: "用户交互信息"
        },
        extendedProperties: {
          bsonType: "object",
          description: "扩展属性"
        },
        createdAt: {
          bsonType: "date",
          description: "创建时间"
        }
      }
    }
  }
});

// 创建通知日志集合索引
db.notification_logs.createIndex({ "logId": 1 }, { unique: true, name: "idx_logs_id" });
db.notification_logs.createIndex({ "notificationId": 1 }, { name: "idx_logs_notification" });
db.notification_logs.createIndex({ "userId": 1 }, { name: "idx_logs_user" });
db.notification_logs.createIndex({ "operationType": 1 }, { name: "idx_logs_operation_type" });
db.notification_logs.createIndex({ "operationStatus": 1 }, { name: "idx_logs_operation_status" });
db.notification_logs.createIndex({ "notificationChannel": 1 }, { name: "idx_logs_channel" });
db.notification_logs.createIndex({ "operationTime": 1 }, { name: "idx_logs_operation_time" });
db.notification_logs.createIndex({ "operator": 1 }, { name: "idx_logs_operator" });
db.notification_logs.createIndex({ "operationSource": 1 }, { name: "idx_logs_source" });
db.notification_logs.createIndex({ "sessionId": 1 }, { name: "idx_logs_session" });
db.notification_logs.createIndex({ "traceId": 1 }, { name: "idx_logs_trace" });
db.notification_logs.createIndex({ "createdAt": 1 }, { name: "idx_logs_created" });
db.notification_logs.createIndex({ "notificationId": 1, "operationType": 1 }, { name: "idx_logs_notification_operation" });
db.notification_logs.createIndex({ "operationStatus": 1, "operationTime": 1 }, { name: "idx_logs_status_time" });
db.notification_logs.createIndex({ "operationType": 1, "operationTime": 1 }, { name: "idx_logs_type_time" });

// 2.4 通知配置集合 (notification_configs)
db.createCollection("notification_configs", {
  validator: {
    $jsonSchema: {
      bsonType: "object",
      required: ["configCode", "configName", "category", "type", "value", "level", "scope"],
      properties: {
        configCode: {
          bsonType: "string",
          description: "配置编码，必填"
        },
        configName: {
          bsonType: "string",
          maxLength: 200,
          description: "配置名称，必填"
        },
        description: {
          bsonType: "string",
          description: "配置描述"
        },
        category: {
          bsonType: "string",
          enum: ["SYSTEM", "CHANNEL", "TEMPLATE", "RATE_LIMIT", "RETRY", "SECURITY", "MONITORING"],
          description: "配置分类，必填"
        },
        type: {
          bsonType: "string",
          enum: ["STRING", "INTEGER", "DECIMAL", "BOOLEAN", "JSON", "LIST", "ENUM"],
          description: "配置类型，必填"
        },
        value: {
          description: "配置值，必填"
        },
        defaultValue: {
          description: "默认值"
        },
        options: {
          bsonType: "array",
          description: "可选值列表"
        },
        minValue: {
          description: "最小值"
        },
        maxValue: {
          description: "最大值"
        },
        unit: {
          bsonType: "string",
          description: "单位"
        },
        isRequired: {
          bsonType: "bool",
          description: "是否必需"
        },
        isEnabled: {
          bsonType: "bool",
          description: "是否启用"
        },
        isReadonly: {
          bsonType: "bool",
          description: "是否只读"
        },
        isSensitive: {
          bsonType: "bool",
          description: "是否敏感"
        },
        level: {
          bsonType: "string",
          enum: ["SYSTEM", "APPLICATION", "SERVICE", "USER"],
          description: "配置级别，必填"
        },
        scope: {
          bsonType: "string",
          enum: ["GLOBAL", "TENANT", "USER", "CHANNEL", "TEMPLATE"],
          description: "适用范围，必填"
        },
        effectiveTime: {
          bsonType: "date",
          description: "生效时间"
        },
        expiryTime: {
          bsonType: "date",
          description: "失效时间"
        },
        version: {
          bsonType: "int",
          minimum: 1,
          description: "版本号"
        },
        sortOrder: {
          bsonType: "int",
          description: "排序"
        },
        validationRule: {
          bsonType: "string",
          description: "验证规则"
        },
        validationMessage: {
          bsonType: "string",
          description: "验证消息"
        },
        dependencies: {
          bsonType: "array",
          items: {
            bsonType: "string"
          },
          description: "依赖配置"
        },
        extendedProperties: {
          bsonType: "object",
          description: "扩展属性"
        },
        tags: {
          bsonType: "array",
          items: {
            bsonType: "string"
          },
          description: "标签列表"
        },
        createdAt: {
          bsonType: "date",
          description: "创建时间"
        },
        createdBy: {
          bsonType: "string",
          description: "创建人"
        },
        updatedAt: {
          bsonType: "date",
          description: "更新时间"
        },
        updatedBy: {
          bsonType: "string",
          description: "更新人"
        },
        remarks: {
          bsonType: "string",
          description: "备注"
        }
      }
    }
  }
});

// 创建通知配置集合索引
db.notification_configs.createIndex({ "configCode": 1 }, { unique: true, name: "idx_configs_code" });
db.notification_configs.createIndex({ "configName": 1 }, { name: "idx_configs_name" });
db.notification_configs.createIndex({ "category": 1 }, { name: "idx_configs_category" });
db.notification_configs.createIndex({ "type": 1 }, { name: "idx_configs_type" });
db.notification_configs.createIndex({ "level": 1 }, { name: "idx_configs_level" });
db.notification_configs.createIndex({ "scope": 1 }, { name: "idx_configs_scope" });
db.notification_configs.createIndex({ "isEnabled": 1 }, { name: "idx_configs_enabled" });
db.notification_configs.createIndex({ "effectiveTime": 1 }, { name: "idx_configs_effective" });
db.notification_configs.createIndex({ "expiryTime": 1 }, { name: "idx_configs_expiry" });
db.notification_configs.createIndex({ "createdAt": 1 }, { name: "idx_configs_created" });
db.notification_configs.createIndex({ "tags": 1 }, { name: "idx_configs_tags" });
db.notification_configs.createIndex({ "category": 1, "level": 1 }, { name: "idx_configs_category_level" });
db.notification_configs.createIndex({ "scope": 1, "isEnabled": 1 }, { name: "idx_configs_scope_enabled" });

// 2.5 通知渠道集合 (notification_channels)
db.createCollection("notification_channels", {
  validator: {
    $jsonSchema: {
      bsonType: "object",
      required: ["channelCode", "channelName", "channelType", "category", "status", "isEnabled"],
      properties: {
        channelCode: {
          bsonType: "string",
          description: "渠道编码，必填"
        },
        channelName: {
          bsonType: "string",
          maxLength: 200,
          description: "渠道名称，必填"
        },
        description: {
          bsonType: "string",
          description: "渠道描述"
        },
        channelType: {
          bsonType: "string",
          enum: ["EMAIL", "SMS", "PUSH", "IN_APP", "WECHAT", "WEBHOOK", "VOICE"],
          description: "渠道类型，必填"
        },
        category: {
          bsonType: "string",
          enum: ["INTERNAL", "EXTERNAL", "THIRD_PARTY"],
          description: "渠道分类，必填"
        },
        status: {
          bsonType: "string",
          enum: ["ACTIVE", "INACTIVE", "MAINTENANCE", "DEPRECATED"],
          description: "渠道状态，必填"
        },
        isEnabled: {
          bsonType: "bool",
          description: "是否启用，必填"
        },
        priority: {
          bsonType: "int",
          minimum: 1,
          maximum: 10,
          description: "优先级"
        },
        weight: {
          bsonType: "int",
          minimum: 0,
          maximum: 100,
          description: "权重"
        },
        configParams: {
          bsonType: "object",
          description: "配置参数"
        },
        connectionConfig: {
          bsonType: "object",
          description: "连接配置"
        },
        authConfig: {
          bsonType: "object",
          description: "认证配置"
        },
        rateLimitConfig: {
          bsonType: "object",
          description: "限流配置"
        },
        retryConfig: {
          bsonType: "object",
          description: "重试配置"
        },
        timeoutMs: {
          bsonType: "int",
          minimum: 0,
          description: "超时时间（毫秒）"
        },
        supportedNotificationTypes: {
          bsonType: "array",
          items: {
            bsonType: "string"
          },
          description: "支持的通知类型"
        },
        supportedContentFormats: {
          bsonType: "array",
          items: {
            bsonType: "string"
          },
          description: "支持的内容格式"
        },
        maxMessageSize: {
          bsonType: "int",
          minimum: 0,
          description: "最大消息大小"
        },
        supportsBatch: {
          bsonType: "bool",
          description: "是否支持批量发送"
        },
        supportsTemplate: {
          bsonType: "bool",
          description: "是否支持模板"
        },
        supportsAttachment: {
          bsonType: "bool",
          description: "是否支持附件"
        },
        supportsRichText: {
          bsonType: "bool",
          description: "是否支持富文本"
        },
        supportsDeliveryReceipt: {
          bsonType: "bool",
          description: "是否支持回执"
        },
        healthCheckUrl: {
          bsonType: "string",
          description: "健康检查URL"
        },
        healthCheckInterval: {
          bsonType: "int",
          minimum: 0,
          description: "健康检查间隔（秒）"
        },
        lastHealthCheckTime: {
          bsonType: "date",
          description: "最后健康检查时间"
        },
        healthStatus: {
          bsonType: "string",
          enum: ["HEALTHY", "UNHEALTHY", "UNKNOWN"],
          description: "健康状态"
        },
        errorInfo: {
          bsonType: "string",
          description: "错误信息"
        },
        statistics: {
          bsonType: "object",
          description: "统计信息"
        },
        extendedProperties: {
          bsonType: "object",
          description: "扩展属性"
        },
        tags: {
          bsonType: "array",
          items: {
            bsonType: "string"
          },
          description: "标签列表"
        },
        createdAt: {
          bsonType: "date",
          description: "创建时间"
        },
        createdBy: {
          bsonType: "string",
          description: "创建人"
        },
        updatedAt: {
          bsonType: "date",
          description: "更新时间"
        },
        updatedBy: {
          bsonType: "string",
          description: "更新人"
        },
        version: {
          bsonType: "int",
          minimum: 1,
          description: "版本号"
        },
        remarks: {
          bsonType: "string",
          description: "备注"
        }
      }
    }
  }
});

// 创建通知渠道集合索引
db.notification_channels.createIndex({ "channelCode": 1 }, { unique: true, name: "idx_channels_code" });
db.notification_channels.createIndex({ "channelName": 1 }, { name: "idx_channels_name" });
db.notification_channels.createIndex({ "channelType": 1 }, { name: "idx_channels_type" });
db.notification_channels.createIndex({ "category": 1 }, { name: "idx_channels_category" });
db.notification_channels.createIndex({ "status": 1 }, { name: "idx_channels_status" });
db.notification_channels.createIndex({ "isEnabled": 1 }, { name: "idx_channels_enabled" });
db.notification_channels.createIndex({ "priority": 1 }, { name: "idx_channels_priority" });
db.notification_channels.createIndex({ "healthStatus": 1 }, { name: "idx_channels_health" });
db.notification_channels.createIndex({ "lastHealthCheckTime": 1 }, { name: "idx_channels_health_time" });
db.notification_channels.createIndex({ "createdAt": 1 }, { name: "idx_channels_created" });
db.notification_channels.createIndex({ "tags": 1 }, { name: "idx_channels_tags" });
db.notification_channels.createIndex({ "channelType": 1, "status": 1 }, { name: "idx_channels_type_status" });
db.notification_channels.createIndex({ "isEnabled": 1, "priority": 1 }, { name: "idx_channels_enabled_priority" });

// ============================================================================
// 3. 插入初始数据
// ============================================================================

// 3.1 插入通知模板
db.notification_templates.insertMany([
  {
    templateCode: "WELCOME_EMAIL",
    templateName: "欢迎邮件模板",
    description: "用户注册成功后的欢迎邮件",
    notificationType: "EMAIL",
    channel: "EMAIL_SYSTEM",
    language: "zh-CN",
    category: "SYSTEM",
    status: "ACTIVE",
    subject: "欢迎加入财富管理平台",
    content: "尊敬的 ${userName}，欢迎您加入我们的财富管理平台！您的账户 ${accountNo} 已成功创建。",
    contentType: "HTML",
    templateEngine: "FREEMARKER",
    variables: [
      { name: "userName", type: "STRING", required: true, description: "用户姓名" },
      { name: "accountNo", type: "STRING", required: true, description: "账户号码" }
    ],
    priority: 5,
    effectiveTime: new Date(),
    version: 1,
    isDefault: true,
    approvalStatus: "APPROVED",
    tags: ["welcome", "email", "system"],
    createdAt: new Date(),
    createdBy: "SYSTEM",
    updatedAt: new Date(),
    updatedBy: "SYSTEM"
  },
  {
    templateCode: "TRADE_CONFIRM_SMS",
    templateName: "交易确认短信模板",
    description: "交易成功后的确认短信",
    notificationType: "SMS",
    channel: "SMS_SYSTEM",
    language: "zh-CN",
    category: "TRANSACTION",
    status: "ACTIVE",
    content: "您的交易已成功执行：${transactionType} ${productName} ${amount}元，订单号：${orderNo}。",
    contentType: "TEXT",
    templateEngine: "FREEMARKER",
    variables: [
      { name: "transactionType", type: "STRING", required: true, description: "交易类型" },
      { name: "productName", type: "STRING", required: true, description: "产品名称" },
      { name: "amount", type: "DECIMAL", required: true, description: "交易金额" },
      { name: "orderNo", type: "STRING", required: true, description: "订单号" }
    ],
    priority: 8,
    effectiveTime: new Date(),
    version: 1,
    isDefault: true,
    approvalStatus: "APPROVED",
    tags: ["trade", "sms", "transaction"],
    createdAt: new Date(),
    createdBy: "SYSTEM",
    updatedAt: new Date(),
    updatedBy: "SYSTEM"
  },
  {
    templateCode: "RISK_ALERT_PUSH",
    templateName: "风险预警推送模板",
    description: "风险预警的推送通知",
    notificationType: "PUSH",
    channel: "PUSH_SYSTEM",
    language: "zh-CN",
    category: "RISK",
    status: "ACTIVE",
    subject: "风险预警",
    content: "您的账户 ${accountNo} 触发了 ${riskType} 风险预警，当前风险值：${riskValue}，请及时关注。",
    contentType: "TEXT",
    templateEngine: "FREEMARKER",
    variables: [
      { name: "accountNo", type: "STRING", required: true, description: "账户号码" },
      { name: "riskType", type: "STRING", required: true, description: "风险类型" },
      { name: "riskValue", type: "DECIMAL", required: true, description: "风险值" }
    ],
    priority: 9,
    effectiveTime: new Date(),
    version: 1,
    isDefault: true,
    approvalStatus: "APPROVED",
    tags: ["risk", "push", "alert"],
    createdAt: new Date(),
    createdBy: "SYSTEM",
    updatedAt: new Date(),
    updatedBy: "SYSTEM"
  }
]);

// 3.2 插入通知配置
db.notification_configs.insertMany([
  {
    configCode: "EMAIL_SMTP_HOST",
    configName: "邮件SMTP服务器地址",
    description: "发送邮件使用的SMTP服务器地址",
    category: "CHANNEL",
    type: "STRING",
    value: "smtp.example.com",
    defaultValue: "smtp.example.com",
    level: "SYSTEM",
    scope: "GLOBAL",
    isRequired: true,
    isEnabled: true,
    isReadonly: false,
    isSensitive: false,
    effectiveTime: new Date(),
    version: 1,
    sortOrder: 1,
    tags: ["email", "smtp", "channel"],
    createdAt: new Date(),
    createdBy: "SYSTEM",
    updatedAt: new Date(),
    updatedBy: "SYSTEM"
  },
  {
    configCode: "SMS_RATE_LIMIT",
    configName: "短信发送频率限制",
    description: "每分钟最大短信发送数量",
    category: "RATE_LIMIT",
    type: "INTEGER",
    value: 100,
    defaultValue: 100,
    minValue: 1,
    maxValue: 1000,
    unit: "条/分钟",
    level: "SYSTEM",
    scope: "GLOBAL",
    isRequired: true,
    isEnabled: true,
    isReadonly: false,
    isSensitive: false,
    effectiveTime: new Date(),
    version: 1,
    sortOrder: 2,
    tags: ["sms", "rate-limit", "system"],
    createdAt: new Date(),
    createdBy: "SYSTEM",
    updatedAt: new Date(),
    updatedBy: "SYSTEM"
  },
  {
    configCode: "NOTIFICATION_RETRY_MAX",
    configName: "通知最大重试次数",
    description: "通知发送失败时的最大重试次数",
    category: "RETRY",
    type: "INTEGER",
    value: 3,
    defaultValue: 3,
    minValue: 0,
    maxValue: 10,
    unit: "次",
    level: "SYSTEM",
    scope: "GLOBAL",
    isRequired: true,
    isEnabled: true,
    isReadonly: false,
    isSensitive: false,
    effectiveTime: new Date(),
    version: 1,
    sortOrder: 3,
    tags: ["retry", "system", "notification"],
    createdAt: new Date(),
    createdBy: "SYSTEM",
    updatedAt: new Date(),
    updatedBy: "SYSTEM"
  }
]);

// 3.3 插入通知渠道
db.notification_channels.insertMany([
  {
    channelCode: "EMAIL_SYSTEM",
    channelName: "系统邮件渠道",
    description: "系统默认的邮件发送渠道",
    channelType: "EMAIL",
    category: "INTERNAL",
    status: "ACTIVE",
    isEnabled: true,
    priority: 5,
    weight: 80,
    configParams: {
      smtpHost: "smtp.example.com",
      smtpPort: 587,
      username: "system@example.com",
      enableTLS: true
    },
    timeoutMs: 30000,
    supportedNotificationTypes: ["SYSTEM", "TRANSACTION", "MARKETING"],
    supportedContentFormats: ["TEXT", "HTML"],
    maxMessageSize: 10485760,
    supportsBatch: true,
    supportsTemplate: true,
    supportsAttachment: true,
    supportsRichText: true,
    supportsDeliveryReceipt: false,
    healthCheckInterval: 300,
    healthStatus: "HEALTHY",
    statistics: {
      totalSent: 0,
      totalSuccess: 0,
      totalFailed: 0,
      successRate: 0.0
    },
    tags: ["email", "system", "internal"],
    createdAt: new Date(),
    createdBy: "SYSTEM",
    updatedAt: new Date(),
    updatedBy: "SYSTEM",
    version: 1
  },
  {
    channelCode: "SMS_SYSTEM",
    channelName: "系统短信渠道",
    description: "系统默认的短信发送渠道",
    channelType: "SMS",
    category: "THIRD_PARTY",
    status: "ACTIVE",
    isEnabled: true,
    priority: 8,
    weight: 90,
    configParams: {
      apiUrl: "https://sms.example.com/api/send",
      apiKey: "your-api-key",
      signName: "财富管理平台"
    },
    timeoutMs: 10000,
    supportedNotificationTypes: ["TRANSACTION", "RISK", "COMPLIANCE"],
    supportedContentFormats: ["TEXT"],
    maxMessageSize: 500,
    supportsBatch: true,
    supportsTemplate: true,
    supportsAttachment: false,
    supportsRichText: false,
    supportsDeliveryReceipt: true,
    healthCheckInterval: 180,
    healthStatus: "HEALTHY",
    statistics: {
      totalSent: 0,
      totalSuccess: 0,
      totalFailed: 0,
      successRate: 0.0
    },
    tags: ["sms", "system", "third-party"],
    createdAt: new Date(),
    createdBy: "SYSTEM",
    updatedAt: new Date(),
    updatedBy: "SYSTEM",
    version: 1
  },
  {
    channelCode: "PUSH_SYSTEM",
    channelName: "系统推送渠道",
    description: "系统默认的推送通知渠道",
    channelType: "PUSH",
    category: "INTERNAL",
    status: "ACTIVE",
    isEnabled: true,
    priority: 7,
    weight: 85,
    configParams: {
      fcmServerKey: "your-fcm-server-key",
      apnsCertPath: "/path/to/apns.p12",
      apnsPassword: "your-apns-password"
    },
    timeoutMs: 15000,
    supportedNotificationTypes: ["RISK", "SYSTEM", "TRANSACTION"],
    supportedContentFormats: ["TEXT", "JSON"],
    maxMessageSize: 4096,
    supportsBatch: true,
    supportsTemplate: true,
    supportsAttachment: false,
    supportsRichText: true,
    supportsDeliveryReceipt: true,
    healthCheckInterval: 240,
    healthStatus: "HEALTHY",
    statistics: {
      totalSent: 0,
      totalSuccess: 0,
      totalFailed: 0,
      successRate: 0.0
    },
    tags: ["push", "system", "mobile"],
    createdAt: new Date(),
    createdBy: "SYSTEM",
    updatedAt: new Date(),
    updatedBy: "SYSTEM",
    version: 1
  }
]);

// ============================================================================
// 4. 创建视图和聚合管道
// ============================================================================

// 4.1 创建通知统计视图（使用聚合管道）
db.createView("notification_stats", "notifications", [
  {
    $group: {
      _id: {
        status: "$status",
        notificationType: "$notificationType",
        category: "$category"
      },
      count: { $sum: 1 },
      avgRetryCount: { $avg: "$retryCount" }
    }
  },
  {
    $sort: {
      "_id.category": 1,
      "_id.notificationType": 1,
      "_id.status": 1
    }
  }
]);

// 4.2 创建每日通知发送统计视图
db.createView("daily_notification_stats", "notifications", [
  {
    $match: {
      sentTime: { $exists: true }
    }
  },
  {
    $group: {
      _id: {
        date: {
          $dateToString: {
            format: "%Y-%m-%d",
            date: "$sentTime"
          }
        },
        notificationType: "$notificationType",
        status: "$status"
      },
      count: { $sum: 1 }
    }
  },
  {
    $sort: {
      "_id.date": -1,
      "_id.notificationType": 1
    }
  }
]);

// ============================================================================
// 5. 创建索引优化
// ============================================================================

// 创建复合索引以优化常见查询
db.notifications.createIndex(
  { "userId": 1, "status": 1, "createdAt": -1 },
  { name: "idx_notifications_user_status_created_compound" }
);

db.notifications.createIndex(
  { "status": 1, "scheduledTime": 1, "priority": -1 },
  { name: "idx_notifications_status_scheduled_priority_compound" }
);

db.notification_logs.createIndex(
  { "notificationId": 1, "operationTime": -1 },
  { name: "idx_logs_notification_time_compound" }
);

// ============================================================================
// 6. 设置TTL索引（自动删除过期数据）
// ============================================================================

// 通知日志保留90天
db.notification_logs.createIndex(
  { "createdAt": 1 },
  { 
    expireAfterSeconds: 7776000, // 90天
    name: "idx_logs_ttl"
  }
);

// 已过期的通知自动删除
db.notifications.createIndex(
  { "expiryTime": 1 },
  { 
    expireAfterSeconds: 0,
    name: "idx_notifications_expiry_ttl",
    partialFilterExpression: {
      "expiryTime": { $exists: true }
    }
  }
);

// ============================================================================
// 7. 创建数据库函数（存储过程等效）
// ============================================================================

// 注意：MongoDB不支持存储过程，但可以使用JavaScript函数
// 这些函数可以在应用层调用

// ============================================================================
// 8. 设置分片（如果需要）
// ============================================================================

// 如果数据量很大，可以考虑分片
// sh.enableSharding("wmp_notification");
// sh.shardCollection("wmp_notification.notifications", { "userId": 1, "createdAt": 1 });
// sh.shardCollection("wmp_notification.notification_logs", { "notificationId": 1, "createdAt": 1 });

// ============================================================================
// 初始化完成
// ============================================================================

print("MongoDB notification service database initialization completed successfully!");
print("Collections created: notifications, notification_templates, notification_logs, notification_configs, notification_channels");
print("Indexes created for optimal query performance");
print("Initial data inserted for templates, configs, and channels");
print("Views created for statistics and reporting");
print("TTL indexes set for automatic data cleanup");