# 财富管理平台开发者指南

欢迎加入财富管理平台的开发团队！本指南将帮助您快速了解项目结构、开发流程和最佳实践。

## 📋 目录

- [项目概述](#项目概述)
- [开发环境搭建](#开发环境搭建)
- [项目结构](#项目结构)
- [开发规范](#开发规范)
- [API开发指南](#api开发指南)
- [数据库开发](#数据库开发)
- [测试指南](#测试指南)
- [部署流程](#部署流程)
- [故障排除](#故障排除)
- [贡献指南](#贡献指南)

## 🏗️ 项目概述

### 技术栈

**后端技术栈:**
- **框架**: Spring Boot 3.x
- **语言**: Java 17+
- **构建工具**: Maven 3.8+
- **数据库**: PostgreSQL 14+, MongoDB 5.0+
- **缓存**: Redis 7.0+
- **消息队列**: RabbitMQ 3.11+
- **服务发现**: Consul 1.15+

**监控和运维:**
- **监控**: Prometheus + Grafana
- **日志**: Loki + Promtail
- **链路追踪**: Jaeger
- **告警**: Alertmanager
- **容器化**: Docker + Docker Compose

### 微服务架构

```
┌─────────────────────────────────────────────────────────────┐
│                    API Gateway                             │
└─────────┬─────────┬─────────┬─────────┬─────────┬───────────┘
          │         │         │         │         │
    ┌─────▼───┐ ┌───▼───┐ ┌───▼───┐ ┌───▼───┐ ┌───▼───────┐
    │Product  │ │Trading│ │Account│ │ Risk  │ │Notification│
    │Service  │ │Service│ │Service│ │Service│ │  Service   │
    │:8081    │ │:8082  │ │:8083  │ │:8084  │ │   :8085    │
    └─────────┘ └───────┘ └───────┘ └───────┘ └───────────┘
```

## 🛠️ 开发环境搭建

### 前置要求

1. **Java 17+**
   ```bash
   # macOS
   brew install openjdk@17
   
   # Ubuntu
   sudo apt install openjdk-17-jdk
   
   # 验证安装
   java -version
   ```

2. **Maven 3.8+**
   ```bash
   # macOS
   brew install maven
   
   # Ubuntu
   sudo apt install maven
   
   # 验证安装
   mvn -version
   ```

3. **Docker & Docker Compose**
   ```bash
   # macOS
   brew install docker docker-compose
   
   # Ubuntu
   curl -fsSL https://get.docker.com -o get-docker.sh
   sudo sh get-docker.sh
   sudo curl -L "https://github.com/docker/compose/releases/latest/download/docker-compose-$(uname -s)-$(uname -m)" -o /usr/local/bin/docker-compose
   sudo chmod +x /usr/local/bin/docker-compose
   ```

4. **IDE推荐**
   - IntelliJ IDEA Ultimate (推荐)
   - Visual Studio Code + Java Extension Pack
   - Eclipse IDE for Enterprise Java Developers

### 项目克隆和初始化

```bash
# 1. 克隆项目
git clone <repository-url>
cd wealth-management-platform

# 2. 启动基础设施
docker-compose -f docker-compose.infrastructure.yml up -d

# 3. 等待服务就绪
./scripts/wait-for-services.sh infrastructure

# 4. 初始化数据库
./scripts/init-databases.sh

# 5. 构建项目
mvn clean install

# 6. 启动微服务（开发模式）
./scripts/start-dev-services.sh
```

### IDE配置

#### IntelliJ IDEA配置

1. **导入项目**
   - File → Open → 选择项目根目录
   - 选择 "Import as Maven project"

2. **配置JDK**
   - File → Project Structure → Project → Project SDK → 选择Java 17

3. **安装推荐插件**
   ```
   - Lombok
   - Spring Boot
   - Docker
   - Database Navigator
   - SonarLint
   - CheckStyle-IDEA
   ```

4. **代码格式化配置**
   - File → Settings → Editor → Code Style → Java
   - 导入项目根目录下的 `intellij-code-style.xml`

5. **运行配置**
   ```
   # 每个微服务的运行配置
   Main class: com.wmp.product.ProductServiceApplication
   VM options: -Dspring.profiles.active=dev
   Environment variables: 
     SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/wealth_management
     SPRING_REDIS_HOST=localhost
     SPRING_RABBITMQ_HOST=localhost
   ```

## 📁 项目结构

```
wealth-management-platform/
├── product-service/                 # 产品服务
│   ├── src/main/java/com/wmp/product/
│   │   ├── controller/             # REST控制器
│   │   ├── service/                # 业务逻辑层
│   │   ├── repository/             # 数据访问层
│   │   ├── model/                  # 数据模型
│   │   ├── dto/                    # 数据传输对象
│   │   ├── config/                 # 配置类
│   │   └── ProductServiceApplication.java
│   ├── src/main/resources/
│   │   ├── application.yml         # 应用配置
│   │   ├── application-dev.yml     # 开发环境配置
│   │   └── application-prod.yml    # 生产环境配置
│   ├── src/test/                   # 测试代码
│   ├── Dockerfile                  # Docker构建文件
│   └── pom.xml                     # Maven配置
├── trading-service/                # 交易服务
├── account-service/                # 账户服务
├── risk-service/                   # 风险服务
├── notification-service/           # 通知服务
├── common/                         # 公共模块
│   ├── common-core/                # 核心公共组件
│   ├── common-security/            # 安全公共组件
│   ├── common-data/                # 数据公共组件
│   └── common-web/                 # Web公共组件
├── infrastructure/                 # 基础设施配置
│   ├── docker-compose.infrastructure.yml
│   ├── docker-compose.services.yml
│   └── nginx/                      # Nginx配置
├── monitoring/                     # 监控配置
├── scripts/                        # 脚本文件
├── docs/                          # 文档
├── .env.example                   # 环境变量模板
├── docker-compose.yml             # Docker Compose配置
└── pom.xml                        # 根Maven配置
```

### 模块说明

#### 微服务模块

每个微服务都遵循相同的结构模式：

```
service-name/
├── controller/          # REST API控制器
│   ├── ProductController.java
│   └── ProductManagementController.java
├── service/            # 业务逻辑层
│   ├── ProductService.java
│   ├── impl/
│   │   └── ProductServiceImpl.java
│   └── external/       # 外部服务调用
├── repository/         # 数据访问层
│   ├── ProductRepository.java
│   └── custom/         # 自定义查询
├── model/             # 数据模型
│   ├── entity/        # JPA实体
│   ├── vo/            # 值对象
│   └── enums/         # 枚举类
├── dto/               # 数据传输对象
│   ├── request/       # 请求DTO
│   ├── response/      # 响应DTO
│   └── internal/      # 内部传输DTO
├── config/            # 配置类
│   ├── DatabaseConfig.java
│   ├── SecurityConfig.java
│   └── SwaggerConfig.java
├── exception/         # 异常处理
│   ├── ProductException.java
│   └── GlobalExceptionHandler.java
└── util/              # 工具类
```

#### 公共模块

```
common/
├── common-core/
│   ├── exception/      # 通用异常
│   ├── util/          # 工具类
│   ├── constant/      # 常量定义
│   └── model/         # 通用模型
├── common-security/
│   ├── jwt/           # JWT处理
│   ├── auth/          # 认证授权
│   └── crypto/        # 加密解密
├── common-data/
│   ├── config/        # 数据源配置
│   ├── audit/         # 审计功能
│   └── converter/     # 数据转换
└── common-web/
    ├── filter/        # Web过滤器
    ├── interceptor/   # 拦截器
    └── response/      # 统一响应
```

## 📝 开发规范

### 代码规范

#### 命名规范

1. **类命名**: 使用PascalCase
   ```java
   // ✅ 正确
   public class ProductService {}
   public class UserAccountController {}
   
   // ❌ 错误
   public class productService {}
   public class user_account_controller {}
   ```

2. **方法命名**: 使用camelCase
   ```java
   // ✅ 正确
   public Product findProductById(String id) {}
   public void updateProductStatus(String id, ProductStatus status) {}
   
   // ❌ 错误
   public Product FindProductById(String id) {}
   public void update_product_status(String id, ProductStatus status) {}
   ```

3. **变量命名**: 使用camelCase
   ```java
   // ✅ 正确
   private String productName;
   private BigDecimal expectedReturn;
   
   // ❌ 错误
   private String ProductName;
   private BigDecimal expected_return;
   ```

4. **常量命名**: 使用UPPER_SNAKE_CASE
   ```java
   // ✅ 正确
   public static final String DEFAULT_CURRENCY = "CNY";
   public static final int MAX_RETRY_ATTEMPTS = 3;
   
   // ❌ 错误
   public static final String defaultCurrency = "CNY";
   public static final int maxRetryAttempts = 3;
   ```

#### 注释规范

1. **类注释**
   ```java
   /**
    * 产品服务实现类
    * 
    * 提供产品的CRUD操作和业务逻辑处理
    * 
    * @author 张三
    * @version 1.0
    * @since 2024-01-15
    */
   @Service
   public class ProductServiceImpl implements ProductService {
   ```

2. **方法注释**
   ```java
   /**
    * 根据产品ID查询产品详情
    * 
    * @param productId 产品ID，不能为空
    * @return 产品详情，如果不存在则抛出异常
    * @throws ProductNotFoundException 当产品不存在时
    * @throws IllegalArgumentException 当参数无效时
    */
   public Product findProductById(String productId) {
   ```

3. **复杂业务逻辑注释**
   ```java
   // 计算产品的风险评分
   // 评分规则：基础分数50 + 历史收益率权重30% + 波动率权重20%
   double riskScore = BASE_SCORE + 
       (historicalReturn * RETURN_WEIGHT) + 
       (volatility * VOLATILITY_WEIGHT);
   ```

### Git规范

#### 分支管理

```
master/main     # 主分支，生产环境代码
├── develop     # 开发分支，集成测试
├── feature/*   # 功能分支
├── bugfix/*    # 缺陷修复分支
├── hotfix/*    # 紧急修复分支
└── release/*   # 发布分支
```

#### 提交信息规范

```
<type>(<scope>): <subject>

<body>

<footer>
```

**Type类型:**
- `feat`: 新功能
- `fix`: 缺陷修复
- `docs`: 文档更新
- `style`: 代码格式化
- `refactor`: 代码重构
- `test`: 测试相关
- `chore`: 构建过程或辅助工具的变动

**示例:**
```
feat(product): 添加产品风险评估功能

- 实现产品风险评分算法
- 添加风险等级枚举
- 集成风险评估服务

Closes #123
```

### 代码质量

#### SonarQube规则

1. **代码复杂度**: 圈复杂度不超过10
2. **方法长度**: 不超过50行
3. **类长度**: 不超过500行
4. **测试覆盖率**: 不低于80%
5. **重复代码**: 不超过3%

#### CheckStyle配置

```xml
<!-- checkstyle.xml -->
<module name="Checker">
    <module name="TreeWalker">
        <module name="LineLength">
            <property name="max" value="120"/>
        </module>
        <module name="MethodLength">
            <property name="max" value="50"/>
        </module>
        <module name="ParameterNumber">
            <property name="max" value="7"/>
        </module>
    </module>
</module>
```

## 🔌 API开发指南

### RESTful API设计

#### URL设计规范

```
# 资源命名使用复数名词
GET    /api/v1/products           # 获取产品列表
GET    /api/v1/products/{id}      # 获取单个产品
POST   /api/v1/products           # 创建产品
PUT    /api/v1/products/{id}      # 更新产品
DELETE /api/v1/products/{id}      # 删除产品

# 嵌套资源
GET    /api/v1/accounts/{id}/transactions  # 获取账户交易记录
POST   /api/v1/accounts/{id}/deposit       # 账户充值

# 查询参数
GET    /api/v1/products?category=FUND&riskLevel=LOW&page=1&size=20
```

#### 控制器实现

```java
@RestController
@RequestMapping("/api/v1/products")
@Validated
@Slf4j
public class ProductController {
    
    private final ProductService productService;
    
    public ProductController(ProductService productService) {
        this.productService = productService;
    }
    
    /**
     * 获取产品列表
     */
    @GetMapping
    public ResponseEntity<ApiResponse<PageResult<ProductDTO>>> getProducts(
            @Valid ProductQueryRequest request) {
        
        log.info("获取产品列表，查询条件: {}", request);
        
        PageResult<ProductDTO> result = productService.findProducts(request);
        
        return ResponseEntity.ok(ApiResponse.success(result));
    }
    
    /**
     * 获取产品详情
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductDetailDTO>> getProduct(
            @PathVariable @NotBlank String id) {
        
        log.info("获取产品详情，产品ID: {}", id);
        
        ProductDetailDTO product = productService.findProductById(id);
        
        return ResponseEntity.ok(ApiResponse.success(product));
    }
    
    /**
     * 创建产品
     */
    @PostMapping
    @PreAuthorize("hasAuthority('product:create')")
    public ResponseEntity<ApiResponse<ProductDTO>> createProduct(
            @Valid @RequestBody CreateProductRequest request) {
        
        log.info("创建产品，请求参数: {}", request);
        
        ProductDTO product = productService.createProduct(request);
        
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(product));
    }
    
    /**
     * 更新产品
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('product:update')")
    public ResponseEntity<ApiResponse<ProductDTO>> updateProduct(
            @PathVariable @NotBlank String id,
            @Valid @RequestBody UpdateProductRequest request) {
        
        log.info("更新产品，产品ID: {}，请求参数: {}", id, request);
        
        ProductDTO product = productService.updateProduct(id, request);
        
        return ResponseEntity.ok(ApiResponse.success(product));
    }
    
    /**
     * 删除产品
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('product:delete')")
    public ResponseEntity<ApiResponse<Void>> deleteProduct(
            @PathVariable @NotBlank String id) {
        
        log.info("删除产品，产品ID: {}", id);
        
        productService.deleteProduct(id);
        
        return ResponseEntity.ok(ApiResponse.success());
    }
}
```

### 统一响应格式

```java
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApiResponse<T> {
    
    private int code;
    private String message;
    private T data;
    private String timestamp;
    private String requestId;
    
    public static <T> ApiResponse<T> success() {
        return success(null);
    }
    
    public static <T> ApiResponse<T> success(T data) {
        return ApiResponse.<T>builder()
                .code(200)
                .message("Success")
                .data(data)
                .timestamp(Instant.now().toString())
                .requestId(RequestContextHolder.getRequestId())
                .build();
    }
    
    public static <T> ApiResponse<T> error(int code, String message) {
        return ApiResponse.<T>builder()
                .code(code)
                .message(message)
                .timestamp(Instant.now().toString())
                .requestId(RequestContextHolder.getRequestId())
                .build();
    }
}
```

### 参数验证

```java
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateProductRequest {
    
    @NotBlank(message = "产品名称不能为空")
    @Size(max = 100, message = "产品名称长度不能超过100个字符")
    private String name;
    
    @NotNull(message = "产品类别不能为空")
    private ProductCategory category;
    
    @NotNull(message = "风险等级不能为空")
    private RiskLevel riskLevel;
    
    @DecimalMin(value = "0.0", message = "预期收益率不能为负数")
    @DecimalMax(value = "1.0", message = "预期收益率不能超过100%")
    private BigDecimal expectedReturn;
    
    @DecimalMin(value = "1.0", message = "最小投资金额不能小于1元")
    private BigDecimal minInvestment;
    
    @DecimalMin(value = "1.0", message = "最大投资金额不能小于1元")
    private BigDecimal maxInvestment;
    
    @NotBlank(message = "货币类型不能为空")
    @Pattern(regexp = "^(CNY|USD|EUR|JPY)$", message = "不支持的货币类型")
    private String currency;
    
    @Size(max = 1000, message = "产品描述长度不能超过1000个字符")
    private String description;
    
    @Valid
    private List<String> features;
    
    @AssertTrue(message = "最大投资金额必须大于最小投资金额")
    public boolean isValidInvestmentRange() {
        if (minInvestment == null || maxInvestment == null) {
            return true;
        }
        return maxInvestment.compareTo(minInvestment) >= 0;
    }
}
```

### 异常处理

```java
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {
    
    /**
     * 参数验证异常
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Void>> handleValidationException(
            MethodArgumentNotValidException ex) {
        
        String message = ex.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining(", "));
        
        log.warn("参数验证失败: {}", message);
        
        return ResponseEntity.badRequest()
                .body(ApiResponse.error(400, message));
    }
    
    /**
     * 业务异常
     */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiResponse<Void>> handleBusinessException(
            BusinessException ex) {
        
        log.warn("业务异常: {}", ex.getMessage());
        
        return ResponseEntity.status(ex.getHttpStatus())
                .body(ApiResponse.error(ex.getCode(), ex.getMessage()));
    }
    
    /**
     * 系统异常
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleException(Exception ex) {
        
        log.error("系统异常", ex);
        
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error(500, "系统内部错误"));
    }
}
```

## 🗄️ 数据库开发

### JPA实体设计

```java
@Entity
@Table(name = "products")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class Product {
    
    @Id
    @Column(name = "id", length = 32)
    private String id;
    
    @Column(name = "name", nullable = false, length = 100)
    private String name;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false, length = 20)
    private ProductCategory category;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "risk_level", nullable = false, length = 10)
    private RiskLevel riskLevel;
    
    @Column(name = "expected_return", precision = 10, scale = 4)
    private BigDecimal expectedReturn;
    
    @Column(name = "min_investment", precision = 15, scale = 2)
    private BigDecimal minInvestment;
    
    @Column(name = "max_investment", precision = 15, scale = 2)
    private BigDecimal maxInvestment;
    
    @Column(name = "currency", length = 3)
    private String currency;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 10)
    private ProductStatus status;
    
    @Column(name = "description", length = 1000)
    private String description;
    
    @ElementCollection
    @CollectionTable(name = "product_features", 
                    joinColumns = @JoinColumn(name = "product_id"))
    @Column(name = "feature")
    private List<String> features;
    
    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
    
    @CreatedBy
    @Column(name = "created_by", length = 32, updatable = false)
    private String createdBy;
    
    @LastModifiedBy
    @Column(name = "updated_by", length = 32)
    private String updatedBy;
    
    @Version
    @Column(name = "version")
    private Long version;
    
    @PrePersist
    public void prePersist() {
        if (id == null) {
            id = IdGenerator.generateId();
        }
        if (status == null) {
            status = ProductStatus.DRAFT;
        }
    }
}
```

### Repository接口

```java
@Repository
public interface ProductRepository extends JpaRepository<Product, String>, 
                                          JpaSpecificationExecutor<Product> {
    
    /**
     * 根据类别和状态查询产品
     */
    List<Product> findByCategoryAndStatus(ProductCategory category, ProductStatus status);
    
    /**
     * 根据风险等级查询产品数量
     */
    @Query("SELECT COUNT(p) FROM Product p WHERE p.riskLevel = :riskLevel")
    long countByRiskLevel(@Param("riskLevel") RiskLevel riskLevel);
    
    /**
     * 查询指定投资金额范围内的产品
     */
    @Query("SELECT p FROM Product p WHERE p.minInvestment <= :amount AND p.maxInvestment >= :amount")
    List<Product> findByInvestmentAmount(@Param("amount") BigDecimal amount);
    
    /**
     * 更新产品状态
     */
    @Modifying
    @Query("UPDATE Product p SET p.status = :status WHERE p.id = :id")
    int updateStatus(@Param("id") String id, @Param("status") ProductStatus status);
    
    /**
     * 查询热门产品（自定义查询）
     */
    @Query(value = """
        SELECT p.* FROM products p 
        JOIN (
            SELECT product_id, COUNT(*) as order_count 
            FROM orders 
            WHERE created_at >= :startDate 
            GROUP BY product_id 
            ORDER BY order_count DESC 
            LIMIT :limit
        ) hot ON p.id = hot.product_id
        """, nativeQuery = true)
    List<Product> findHotProducts(@Param("startDate") LocalDateTime startDate, 
                                 @Param("limit") int limit);
}
```

### 自定义查询实现

```java
@Component
public class ProductRepositoryCustomImpl implements ProductRepositoryCustom {
    
    @PersistenceContext
    private EntityManager entityManager;
    
    @Override
    public Page<Product> findProductsWithCriteria(ProductSearchCriteria criteria, Pageable pageable) {
        
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Product> query = cb.createQuery(Product.class);
        Root<Product> root = query.from(Product.class);
        
        List<Predicate> predicates = new ArrayList<>();
        
        // 类别过滤
        if (criteria.getCategory() != null) {
            predicates.add(cb.equal(root.get("category"), criteria.getCategory()));
        }
        
        // 风险等级过滤
        if (criteria.getRiskLevel() != null) {
            predicates.add(cb.equal(root.get("riskLevel"), criteria.getRiskLevel()));
        }
        
        // 投资金额范围过滤
        if (criteria.getMinAmount() != null) {
            predicates.add(cb.lessThanOrEqualTo(root.get("minInvestment"), criteria.getMinAmount()));
        }
        
        if (criteria.getMaxAmount() != null) {
            predicates.add(cb.greaterThanOrEqualTo(root.get("maxInvestment"), criteria.getMaxAmount()));
        }
        
        // 名称模糊查询
        if (StringUtils.hasText(criteria.getName())) {
            predicates.add(cb.like(root.get("name"), "%" + criteria.getName() + "%"));
        }
        
        query.where(predicates.toArray(new Predicate[0]));
        
        // 排序
        if (pageable.getSort().isSorted()) {
            List<Order> orders = pageable.getSort().stream()
                    .map(order -> order.isAscending() 
                            ? cb.asc(root.get(order.getProperty()))
                            : cb.desc(root.get(order.getProperty())))
                    .collect(Collectors.toList());
            query.orderBy(orders);
        }
        
        TypedQuery<Product> typedQuery = entityManager.createQuery(query);
        typedQuery.setFirstResult((int) pageable.getOffset());
        typedQuery.setMaxResults(pageable.getPageSize());
        
        List<Product> products = typedQuery.getResultList();
        
        // 计算总数
        CriteriaQuery<Long> countQuery = cb.createQuery(Long.class);
        Root<Product> countRoot = countQuery.from(Product.class);
        countQuery.select(cb.count(countRoot));
        countQuery.where(predicates.toArray(new Predicate[0]));
        
        Long total = entityManager.createQuery(countQuery).getSingleResult();
        
        return new PageImpl<>(products, pageable, total);
    }
}
```

### 数据库迁移

使用Flyway进行数据库版本管理：

```sql
-- V1__Create_products_table.sql
CREATE TABLE products (
    id VARCHAR(32) PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    category VARCHAR(20) NOT NULL,
    risk_level VARCHAR(10) NOT NULL,
    expected_return DECIMAL(10,4),
    min_investment DECIMAL(15,2),
    max_investment DECIMAL(15,2),
    currency VARCHAR(3),
    status VARCHAR(10) NOT NULL DEFAULT 'DRAFT',
    description TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(32),
    updated_by VARCHAR(32),
    version BIGINT DEFAULT 0
);

CREATE INDEX idx_products_category ON products(category);
CREATE INDEX idx_products_risk_level ON products(risk_level);
CREATE INDEX idx_products_status ON products(status);
CREATE INDEX idx_products_created_at ON products(created_at);

-- V2__Create_product_features_table.sql
CREATE TABLE product_features (
    product_id VARCHAR(32) NOT NULL,
    feature VARCHAR(255) NOT NULL,
    FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE
);

CREATE INDEX idx_product_features_product_id ON product_features(product_id);
```

## 🧪 测试指南

### 测试策略

```
测试金字塔:
    ┌─────────────────┐
    │   E2E Tests     │  <- 少量，关键业务流程
    │     (5%)        │
    ├─────────────────┤
    │ Integration     │  <- 适量，服务间集成
    │   Tests (15%)   │
    ├─────────────────┤
    │   Unit Tests    │  <- 大量，业务逻辑覆盖
    │     (80%)       │
    └─────────────────┘
```

### 单元测试

```java
@ExtendWith(MockitoExtension.class)
class ProductServiceImplTest {
    
    @Mock
    private ProductRepository productRepository;
    
    @Mock
    private ProductMapper productMapper;
    
    @InjectMocks
    private ProductServiceImpl productService;
    
    @Test
    @DisplayName("根据ID查询产品 - 成功")
    void findProductById_Success() {
        // Given
        String productId = "prod-001";
        Product product = Product.builder()
                .id(productId)
                .name("测试产品")
                .category(ProductCategory.FUND)
                .status(ProductStatus.ACTIVE)
                .build();
        
        ProductDetailDTO expectedDto = ProductDetailDTO.builder()
                .id(productId)
                .name("测试产品")
                .category(ProductCategory.FUND)
                .build();
        
        when(productRepository.findById(productId)).thenReturn(Optional.of(product));
        when(productMapper.toDetailDTO(product)).thenReturn(expectedDto);
        
        // When
        ProductDetailDTO result = productService.findProductById(productId);
        
        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(productId);
        assertThat(result.getName()).isEqualTo("测试产品");
        
        verify(productRepository).findById(productId);
        verify(productMapper).toDetailDTO(product);
    }
    
    @Test
    @DisplayName("根据ID查询产品 - 产品不存在")
    void findProductById_NotFound() {
        // Given
        String productId = "non-existent";
        when(productRepository.findById(productId)).thenReturn(Optional.empty());
        
        // When & Then
        assertThatThrownBy(() -> productService.findProductById(productId))
                .isInstanceOf(ProductNotFoundException.class)
                .hasMessage("产品不存在: " + productId);
        
        verify(productRepository).findById(productId);
        verifyNoInteractions(productMapper);
    }
    
    @Test
    @DisplayName("创建产品 - 成功")
    void createProduct_Success() {
        // Given
        CreateProductRequest request = CreateProductRequest.builder()
                .name("新产品")
                .category(ProductCategory.FUND)
                .riskLevel(RiskLevel.MEDIUM)
                .expectedReturn(new BigDecimal("0.08"))
                .minInvestment(new BigDecimal("1000"))
                .maxInvestment(new BigDecimal("100000"))
                .currency("CNY")
                .build();
        
        Product product = Product.builder()
                .id("prod-002")
                .name("新产品")
                .category(ProductCategory.FUND)
                .status(ProductStatus.DRAFT)
                .build();
        
        ProductDTO expectedDto = ProductDTO.builder()
                .id("prod-002")
                .name("新产品")
                .category(ProductCategory.FUND)
                .build();
        
        when(productMapper.toEntity(request)).thenReturn(product);
        when(productRepository.save(product)).thenReturn(product);
        when(productMapper.toDTO(product)).thenReturn(expectedDto);
        
        // When
        ProductDTO result = productService.createProduct(request);
        
        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo("prod-002");
        assertThat(result.getName()).isEqualTo("新产品");
        
        verify(productMapper).toEntity(request);
        verify(productRepository).save(product);
        verify(productMapper).toDTO(product);
    }
}
```

### 集成测试

```java
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:h2:mem:testdb",
    "spring.jpa.hibernate.ddl-auto=create-drop"
})
@Transactional
class ProductControllerIntegrationTest {
    
    @Autowired
    private TestRestTemplate restTemplate;
    
    @Autowired
    private ProductRepository productRepository;
    
    @Test
    @DisplayName("获取产品列表 - 集成测试")
    void getProducts_IntegrationTest() {
        // Given
        Product product1 = createTestProduct("产品1", ProductCategory.FUND);
        Product product2 = createTestProduct("产品2", ProductCategory.STOCK);
        productRepository.saveAll(Arrays.asList(product1, product2));
        
        // When
        ResponseEntity<String> response = restTemplate.getForEntity(
                "/api/v1/products?page=0&size=10", String.class);
        
        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        
        JsonNode jsonNode = JsonUtils.parseJson(response.getBody());
        assertThat(jsonNode.get("code").asInt()).isEqualTo(200);
        assertThat(jsonNode.get("data").get("totalElements").asInt()).isEqualTo(2);
    }
    
    @Test
    @DisplayName("创建产品 - 集成测试")
    void createProduct_IntegrationTest() {
        // Given
        CreateProductRequest request = CreateProductRequest.builder()
                .name("集成测试产品")
                .category(ProductCategory.FUND)
                .riskLevel(RiskLevel.MEDIUM)
                .expectedReturn(new BigDecimal("0.08"))
                .minInvestment(new BigDecimal("1000"))
                .maxInvestment(new BigDecimal("100000"))
                .currency("CNY")
                .build();
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<CreateProductRequest> entity = new HttpEntity<>(request, headers);
        
        // When
        ResponseEntity<String> response = restTemplate.postForEntity(
                "/api/v1/products", entity, String.class);
        
        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        
        JsonNode jsonNode = JsonUtils.parseJson(response.getBody());
        assertThat(jsonNode.get("code").asInt()).isEqualTo(200);
        assertThat(jsonNode.get("data").get("name").asText()).isEqualTo("集成测试产品");
        
        // 验证数据库中的数据
        List<Product> products = productRepository.findAll();
        assertThat(products).hasSize(1);
        assertThat(products.get(0).getName()).isEqualTo("集成测试产品");
    }
    
    private Product createTestProduct(String name, ProductCategory category) {
        return Product.builder()
                .id(IdGenerator.generateId())
                .name(name)
                .category(category)
                .riskLevel(RiskLevel.MEDIUM)
                .status(ProductStatus.ACTIVE)
                .currency("CNY")
                .build();
    }
}
```

### 测试配置

```yaml
# application-test.yml
spring:
  datasource:
    url: jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE
    driver-class-name: org.h2.Driver
    username: sa
    password: 
  
  jpa:
    hibernate:
      ddl-auto: create-drop
    show-sql: true
    properties:
      hibernate:
        format_sql: true
  
  redis:
    host: localhost
    port: 6379
    database: 1
  
  rabbitmq:
    host: localhost
    port: 5672
    username: guest
    password: guest

logging:
  level:
    com.wmp: DEBUG
    org.springframework.web: DEBUG
```

## 🚀 部署流程

### 本地开发部署

```bash
# 1. 启动基础设施
docker-compose -f docker-compose.infrastructure.yml up -d

# 2. 等待服务就绪
./scripts/wait-for-services.sh infrastructure

# 3. 启动微服务（开发模式）
./scripts/start-dev-services.sh

# 4. 验证服务状态
./scripts/health-check.sh
```

### 测试环境部署

```bash
# 1. 构建镜像
./scripts/build-images.sh test

# 2. 部署到测试环境
./scripts/deploy-test.sh

# 3. 运行集成测试
./scripts/run-integration-tests.sh

# 4. 生成测试报告
./scripts/generate-test-report.sh
```

### 生产环境部署

```bash
# 1. 代码审查通过后，合并到master分支
git checkout master
git pull origin master

# 2. 创建发布标签
git tag -a v1.0.0 -m "Release version 1.0.0"
git push origin v1.0.0

# 3. 构建生产镜像
./scripts/build-images.sh prod v1.0.0

# 4. 部署到生产环境
./scripts/deploy-prod.sh v1.0.0

# 5. 验证部署结果
./scripts/verify-deployment.sh
```

## 🔧 故障排除

### 常见问题

#### 1. 服务启动失败

**问题**: 微服务启动时报错

**排查步骤**:
```bash
# 查看服务日志
docker-compose logs product-service

# 检查端口占用
netstat -tulpn | grep 8081

# 检查环境变量
docker-compose config

# 检查依赖服务状态
docker-compose ps
```

**常见原因**:
- 端口被占用
- 数据库连接失败
- 配置文件错误
- 依赖服务未启动

#### 2. 数据库连接问题

**问题**: 应用无法连接数据库

**排查步骤**:
```bash
# 检查数据库状态
docker-compose ps postgres

# 测试数据库连接
docker exec wmp_postgres_1 pg_isready

# 检查数据库日志
docker-compose logs postgres

# 手动连接测试
docker exec -it wmp_postgres_1 psql -U wmp_user -d wealth_management
```

#### 3. 内存不足

**问题**: 应用运行时内存不足

**排查步骤**:
```bash
# 检查系统内存
free -h

# 检查容器内存使用
docker stats

# 检查JVM内存配置
echo $JAVA_OPTS

# 生成内存转储
jcmd <pid> GC.run_finalization
jcmd <pid> VM.classloader_stats
```

**解决方案**:
- 调整JVM内存参数
- 优化代码减少内存使用
- 增加系统内存
- 使用内存分析工具

## 🤝 贡献指南

### 贡献流程

1. **Fork项目**
   ```bash
   # 在GitHub上Fork项目
   # 克隆你的Fork
   git clone https://github.com/your-username/wealth-management-platform.git
   ```

2. **创建功能分支**
   ```bash
   git checkout -b feature/your-feature-name
   ```

3. **开发和测试**
   ```bash
   # 编写代码
   # 运行测试
   mvn test
   
   # 代码质量检查
   mvn sonar:sonar
   ```

4. **提交代码**
   ```bash
   git add .
   git commit -m "feat: 添加新功能描述"
   git push origin feature/your-feature-name
   ```

5. **创建Pull Request**
   - 在GitHub上创建PR
   - 填写PR模板
   - 等待代码审查

### 代码审查清单

#### 功能性
- [ ] 功能是否按需求实现
- [ ] 边界条件是否处理
- [ ] 错误处理是否完善
- [ ] 性能是否满足要求

#### 代码质量
- [ ] 代码是否遵循规范
- [ ] 命名是否清晰
- [ ] 注释是否充分
- [ ] 是否有重复代码

#### 测试
- [ ] 单元测试覆盖率 >= 80%
- [ ] 集成测试是否通过
- [ ] 是否有必要的边界测试

#### 安全性
- [ ] 是否有SQL注入风险
- [ ] 敏感信息是否加密
- [ ] 权限控制是否正确

### 发布流程

1. **版本规划**
   - 确定版本号（遵循语义化版本）
   - 整理发布说明
   - 确认发布时间

2. **发布准备**
   ```bash
   # 更新版本号
   mvn versions:set -DnewVersion=1.1.0
   
   # 更新CHANGELOG
   vim CHANGELOG.md
   
   # 提交版本更新
   git commit -am "chore: bump version to 1.1.0"
   ```

3. **创建发布**
   ```bash
   # 创建标签
   git tag -a v1.1.0 -m "Release version 1.1.0"
   
   # 推送标签
   git push origin v1.1.0
   ```

4. **部署发布**
   - 部署到测试环境验证
   - 部署到生产环境
   - 监控系统状态

---

## 📞 技术支持

如有开发相关问题，请联系：

- **开发团队**: dev-team@wmp.com
- **架构师**: architect@wmp.com
- **技术文档**: https://docs.wmp.com
- **开发者社区**: https://community.wmp.com

**欢迎贡献代码，让我们一起构建更好的财富管理平台！** 🚀