package com.citi.wmp.account.listener;

import com.citi.wmp.account.service.AccountService;
import com.citi.wmp.common.event.AccountEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * 账户服务消息监听器
 */
@Component
@RequiredArgsConstructor
public class AccountMessageListener {

    private final AccountService accountService;

    private static final String ACCOUNT_UPDATE_TOPIC = "wmp.account.update";
    private static final String ACCOUNT_BALANCE_TOPIC = "wmp.account.balance";
    private static final String ACCOUNT_STATUS_TOPIC = "wmp.account.status";

    /**
     * 处理账户更新事件
     */
    @KafkaListener(topics = ACCOUNT_UPDATE_TOPIC)
    public void handleAccountUpdate(AccountEvent event) {
        System.out.println("Received account update event: " + event);
        try {
            switch (event.getEventType()) {
                case ACCOUNT_CREATED:
                    accountService.handleAccountCreated(event.getAccountId());
                    break;
                case ACCOUNT_CLOSED:
                    accountService.handleAccountClosed(event.getAccountId(), event.getReason());
                    break;
                case ACCOUNT_FROZEN:
                    accountService.handleAccountFrozen(event.getAccountId(), event.getReason());
                    break;
                case ACCOUNT_UNFROZEN:
                    accountService.handleAccountUnfrozen(event.getAccountId());
                    break;
                default:
                    System.out.println("Unknown account event type: " + event.getEventType());
            }
        } catch (Exception e) {
            System.out.println("Failed to handle account update event: " + event + ", error: " + e);
            throw e; // 重新抛出异常，触发消息重试机制
        }
    }

    /**
     * 处理账户余额变更事件
     */
    @KafkaListener(topics = ACCOUNT_BALANCE_TOPIC)
    public void handleBalanceChange(AccountEvent event) {
        System.out.println("Received balance change event: " + event);
        try {
            switch (event.getEventType()) {
                case BALANCE_INCREASED:
                    accountService.handleBalanceIncrease(
                            event.getAccountId(),
                            event.getAmount(),
                            event.getTransactionId());
                    break;
                case BALANCE_DECREASED:
                    accountService.handleBalanceDecrease(
                            event.getAccountId(),
                            event.getAmount(),
                            event.getTransactionId());
                    break;
                case BALANCE_FROZEN:
                    accountService.handleBalanceFrozen(
                            event.getAccountId(),
                            event.getAmount(),
                            event.getTransactionId());
                    break;
                case BALANCE_UNFROZEN:
                    accountService.handleBalanceUnfrozen(
                            event.getAccountId(),
                            event.getAmount(),
                            event.getTransactionId());
                    break;
                default:
                    System.out.println("Unknown balance event type: " + event.getEventType());
            }
        } catch (Exception e) {
            System.out.println("Failed to handle balance change event: " + event + ", error: " + e);
            throw e; // 重新抛出异常，触发消息重试机制
        }
    }

    /**
     * 处理账户状态变更事件
     */
    @KafkaListener(topics = ACCOUNT_STATUS_TOPIC)
    public void handleStatusChange(AccountEvent event) {
        System.out.println("Received status change event: " + event);
        try {
            switch (event.getEventType()) {
                case STATUS_CHANGED:
                    accountService.handleStatusChange(
                            event.getAccountId(),
                            event.getNewStatus(),
                            event.getReason());
                    break;
                case RISK_LEVEL_CHANGED:
                    accountService.handleRiskLevelChange(
                            event.getAccountId(),
                            event.getNewRiskLevel(),
                            event.getReason());
                    break;
                default:
                    System.out.println("Unknown status event type: " + event.getEventType());
            }
        } catch (Exception e) {
            System.out.println("Failed to handle status change event: " + event + ", error: " + e);
            throw e; // 重新抛出异常，触发消息重试机制
        }
    }
}