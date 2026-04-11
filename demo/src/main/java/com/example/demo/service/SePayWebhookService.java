package com.example.demo.service;

import com.example.demo.entity.Order;
import com.example.demo.repository.OrderRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
@Slf4j
@FieldDefaults(level = lombok.AccessLevel.PRIVATE, makeFinal = true)
public class SePayWebhookService {

    OrderRepository orderRepository;
    OrderService orderService;
    ObjectMapper objectMapper;

    @Transactional
    public void handleWebhook(String payload) {
        try {
            log.info("Received SePay webhook: {}", payload);

            JsonNode jsonNode = objectMapper.readTree(payload);

            String transactionId = jsonNode.has("id")
                    ? jsonNode.get("id").asText()
                    : null;

            long amount = jsonNode.has("transferAmount")
                    ? jsonNode.get("transferAmount").asLong()
                    : 0;

            String content = jsonNode.has("content")
                    ? jsonNode.get("content").asText()
                    : null;

            log.info("Transaction ID: {}, Amount: {}, Content: {}", transactionId, amount, content);

            // Validate data
            if (transactionId == null || amount == 0 || content == null) {
                log.error("Invalid webhook data: transactionId={}, amount={}, content={}",
                        transactionId, amount, content);
                return;
            }

            // Extract order code from content
            String orderCode = extractOrderCode(content);

            if (orderCode == null) {
                log.error("Cannot extract order code from content: {}", content);
                return;
            }

            // Find order
            Order order = orderRepository.findByOrderCode(orderCode).orElse(null);

            if (order == null) {
                log.error("Order not found: {}", orderCode);
                return;
            }

            // Verify amount
            BigDecimal expectedAmount = order.getTotalPrice().add(BigDecimal.valueOf(15000));;
            BigDecimal receivedAmount = BigDecimal.valueOf(amount);

            if (expectedAmount.compareTo(receivedAmount) != 0) {
                log.error("Amount mismatch for order {}: expected {}, received {}",
                        orderCode, expectedAmount, receivedAmount);
                return;
            }

            orderService.markOrderAsPaid(orderCode, transactionId);

            log.info("Order {} marked as PAID via SePay webhook", orderCode);

        } catch (Exception e) {
            log.error("Error processing SePay webhook: ", e);
        }
    }

    private String extractOrderCode(String description) {
        if (description == null) return null;

        java.util.regex.Pattern pattern = java.util.regex.Pattern.compile("ORD\\d{14}");
        java.util.regex.Matcher matcher = pattern.matcher(description);
        if (matcher.find()) {
            return matcher.group();
        }

        return null;
    }
}