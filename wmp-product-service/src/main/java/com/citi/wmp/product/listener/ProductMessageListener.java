package com.citi.wmp.product.listener;

import com.citi.wmp.product.service.ProductService;
import com.citi.wmp.common.event.ProductEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * 产品服务消息监听器
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ProductMessageListener {

    private final ProductService productService;

    private static final String PRODUCT_UPDATE_TOPIC = "wmp.product.update";
    private static final String PRODUCT_NAV_TOPIC = "wmp.product.nav";
    private static final String PRODUCT_SALES_TOPIC = "wmp.product.sales";

    /**
     * 处理产品更新事件
     */
    @KafkaListener(topics = PRODUCT_UPDATE_TOPIC)
    public void handleProductUpdate(ProductEvent event) {
        log.info("Received product update event: {}", event);
        try {
            switch (event.getEventType()) {
                case PRODUCT_CREATED:
                    productService.handleProductCreated(event.getProductId());
                    break;
                case PRODUCT_UPDATED:
                    productService.handleProductUpdated(event.getProductId());
                    break;
                case PRODUCT_STATUS_CHANGED:
                    productService.updateProductStatus(
                            event.getProductId(),
                            event.getNewStatus());
                    break;
                case PRODUCT_DELETED:
                    productService.deleteProduct(event.getProductId());
                    break;
                default:
                    log.warn("Unknown product event type: {}", event.getEventType());
            }
        } catch (Exception e) {
            log.error("Failed to handle product update event: {}", event, e);
            throw e; // 重新抛出异常，触发消息重试机制
        }
    }

    /**
     * 处理产品净值更新事件
     */
    @KafkaListener(topics = PRODUCT_NAV_TOPIC)
    public void handleNavUpdate(ProductEvent event) {
        log.info("Received NAV update event: {}", event);
        try {
            productService.updateProductNav(
                    event.getProductId(),
                    event.getUnitNav(),
                    event.getAccumulatedNav());
        } catch (Exception e) {
            log.error("Failed to handle NAV update event: {}", event, e);
            throw e; // 重新抛出异常，触发消息重试机制
        }
    }

    /**
     * 处理产品销售更新事件
     */
    @KafkaListener(topics = PRODUCT_SALES_TOPIC)
    public void handleSalesUpdate(ProductEvent event) {
        log.info("Received sales update event: {}", event);
        try {
            productService.updateProductSoldAmount(
                    event.getProductId(),
                    event.getSoldAmount());
        } catch (Exception e) {
            log.error("Failed to handle sales update event: {}", event, e);
            throw e; // 重新抛出异常，触发消息重试机制
        }
    }
}