package com.example.demo.dto.response;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class VietQRResponse {
    private String orderCode;
    private BigDecimal amount;
    private String qrCodeUrl;
    private String bankName;
    private String accountNumber;
    private String accountName;
    private String transferContent;
}