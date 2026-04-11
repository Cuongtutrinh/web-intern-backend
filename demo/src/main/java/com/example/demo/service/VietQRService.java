package com.example.demo.service;

import com.example.demo.dto.response.VietQRResponse;
import com.example.demo.entity.Order;
import com.example.demo.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Service
@RequiredArgsConstructor
@Slf4j
public class VietQRService {

    private final OrderRepository orderRepository;

    @Value("${vietqr.bank.id}")
    private String bankId;

    @Value("${vietqr.bank.name}")
    private String bankName;

    @Value("${vietqr.account.number}")
    private String accountNumber;

    @Value("${vietqr.account.name}")
    private String accountName;

    public VietQRResponse generateQRCode(String orderCode) {
        Order order = orderRepository.findByOrderCode(orderCode)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        String transferContent = "Thanh toan don hang " + orderCode;

        String qrCodeUrl = buildVietQRUrl(
                order.getTotalPrice().longValue() + 15000,
                transferContent
        );

        log.info("Generated VietQR for order: {}, amount: {}", orderCode, order.getTotalPrice());

        return VietQRResponse.builder()
                .orderCode(orderCode)
                .amount(BigDecimal.valueOf(order.getTotalPrice().longValue() + 15000))
                .qrCodeUrl(qrCodeUrl)
                .bankName(bankName)
                .accountNumber(accountNumber)
                .accountName(accountName)
                .transferContent(transferContent)
                .build();
    }

    private String buildVietQRUrl(Long amount, String description) {
        try {
            String encodedDescription = URLEncoder.encode(description, StandardCharsets.UTF_8.toString());
            String encodedAccountName = URLEncoder.encode(accountName, StandardCharsets.UTF_8.toString());

            return String.format(
                    "https://img.vietqr.io/image/%s-%s-compact2.jpg?amount=%d&addInfo=%s&accountName=%s",
                    bankId,
                    accountNumber,
                    amount,
                    encodedDescription,
                    encodedAccountName
            );
        } catch (UnsupportedEncodingException e) {
            log.error("Error encoding URL: ", e);
            throw new RuntimeException("Error generating QR code");
        }
    }
}