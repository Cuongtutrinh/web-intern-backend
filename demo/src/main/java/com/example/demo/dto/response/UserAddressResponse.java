package com.example.demo.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UserAddressResponse {
    private Long id;
    private String fullName;
    private String phoneNumber;
    private String address;
    private String city;
    private String district;
    private String ward;
    private Boolean isDefault;
    private String fullAddress;
}