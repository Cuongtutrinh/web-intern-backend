package com.example.demo.controller;

import com.example.demo.dto.request.ApiResponse;
import com.example.demo.dto.request.ForgotPasswordRequest;
import com.example.demo.dto.request.ResetPasswordRequest;
import com.example.demo.dto.request.VerifyOtpRequest;
import com.example.demo.dto.response.OtpResponse;
import com.example.demo.service.ForgotPasswordService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth/forgot-password")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ForgotPasswordController {

    ForgotPasswordService forgotPasswordService;

    @PostMapping("/send-otp")
    public ApiResponse<OtpResponse> sendOtp(@RequestBody ForgotPasswordRequest request) {
        return ApiResponse.<OtpResponse>builder()
                .result(forgotPasswordService.sendOtp(request))
                .build();
    }

    @PostMapping("/verify-otp")
    public ApiResponse<OtpResponse> verifyOtp(@RequestBody VerifyOtpRequest request) {
        return ApiResponse.<OtpResponse>builder()
                .result(forgotPasswordService.verifyOtp(request))
                .build();
    }

    @PostMapping("/reset")
    public ApiResponse<OtpResponse> resetPassword(@RequestBody ResetPasswordRequest request) {
        return ApiResponse.<OtpResponse>builder()
                .result(forgotPasswordService.resetPassword(request))
                .build();
    }
}