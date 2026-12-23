package com.example.demo.service;

import com.example.demo.dto.request.ForgotPasswordRequest;
import com.example.demo.dto.request.ResetPasswordRequest;
import com.example.demo.dto.request.VerifyOtpRequest;
import com.example.demo.dto.response.OtpResponse;
import com.example.demo.entity.PasswordResetToken;
import com.example.demo.entity.User;
import com.example.demo.repository.PasswordResetTokenRepository;
import com.example.demo.repository.UserRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import java.security.SecureRandom;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class ForgotPasswordService {

    UserRepository userRepository;
    PasswordResetTokenRepository passwordResetTokenRepository;
    JavaMailSender mailSender;
    PasswordEncoder passwordEncoder;

    private static final int OTP_EXPIRY_MINUTES = 3;

    @Transactional
    public OtpResponse sendOtp(ForgotPasswordRequest request) {
        // Check if user exists
        Optional<User> userOptional = userRepository.findByEmail(request.getEmail());

        if (userOptional.isEmpty()) {
            return OtpResponse.builder()
                    .message("Email không tồn tại trong hệ thống")
                    .email(request.getEmail())
                    .build();
        }

        User user = userOptional.get();

        // Generate 6-digit OTP
        String otp = generateOTP();

        // Save OTP to database
        PasswordResetToken resetToken = PasswordResetToken.builder()
                .email(request.getEmail())
                .otp(otp)
                .createdAt(LocalDateTime.now())
                .expiryDate(LocalDateTime.now().plusMinutes(OTP_EXPIRY_MINUTES))
                .used(false)
                .build();

        passwordResetTokenRepository.save(resetToken);

        // Send email
        boolean emailSent = sendOtpEmail(request.getEmail(), otp, user.getUsername());

        if (emailSent) {
            log.info("OTP sent to email: {}", request.getEmail());
            return OtpResponse.builder()
                    .message("Mã OTP đã được gửi đến email của bạn")
                    .email(request.getEmail())
                    .build();
        } else {
            log.error("Failed to send OTP to email: {}", request.getEmail());
            return OtpResponse.builder()
                    .message("Không thể gửi email. Vui lòng thử lại")
                    .email(request.getEmail())
                    .build();
        }
    }

    @Transactional
    public OtpResponse verifyOtp(VerifyOtpRequest request) {
        Optional<PasswordResetToken> tokenOptional = passwordResetTokenRepository
                .findByEmailAndOtpAndUsedFalse(request.getEmail(), request.getOtp());

        if (tokenOptional.isEmpty()) {
            log.warn("Invalid OTP for email: {}", request.getEmail());
            return OtpResponse.builder()
                    .message("Mã OTP không đúng")
                    .email(request.getEmail())
                    .build();
        }

        PasswordResetToken resetToken = tokenOptional.get();

        if (resetToken.isExpired()) {
            log.warn("Expired OTP for email: {}", request.getEmail());
            return OtpResponse.builder()
                    .message("Mã OTP đã hết hạn")
                    .email(request.getEmail())
                    .build();
        }

        log.info("OTP verified for email: {}", request.getEmail());

        return OtpResponse.builder()
                .message("Xác minh OTP thành công")
                .email(request.getEmail())
                .build();
    }

    @Transactional
    public OtpResponse resetPassword(ResetPasswordRequest request) {
        // Verify OTP again
        Optional<PasswordResetToken> tokenOptional = passwordResetTokenRepository
                .findByEmailAndOtpAndUsedFalse(request.getEmail(), request.getOtp());

        if (tokenOptional.isEmpty()) {
            log.warn("Invalid OTP for password reset: {}", request.getEmail());
            return OtpResponse.builder()
                    .message("Mã OTP không đúng hoặc đã được sử dụng")
                    .email(request.getEmail())
                    .build();
        }

        PasswordResetToken resetToken = tokenOptional.get();

        if (resetToken.isExpired()) {
            log.warn("Expired OTP for password reset: {}", request.getEmail());
            return OtpResponse.builder()
                    .message("Mã OTP đã hết hạn")
                    .email(request.getEmail())
                    .build();
        }

        // Validate new password
        if (request.getNewPassword() == null || request.getNewPassword().length() < 6) {
            log.warn("Invalid password length for email: {}", request.getEmail());
            return OtpResponse.builder()
                    .message("Mật khẩu phải có ít nhất 6 ký tự")
                    .email(request.getEmail())
                    .build();
        }

        // Update user password
        Optional<User> userOptional = userRepository.findByEmail(request.getEmail());

        if (userOptional.isEmpty()) {
            log.warn("User not found for password reset: {}", request.getEmail());
            return OtpResponse.builder()
                    .message("Không tìm thấy người dùng")
                    .email(request.getEmail())
                    .build();
        }

        User user = userOptional.get();
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        // Mark OTP as used
        resetToken.setUsed(true);
        passwordResetTokenRepository.save(resetToken);

        log.info("Password reset successfully for email: {}", request.getEmail());

        return OtpResponse.builder()
                .message("Đặt lại mật khẩu thành công")
                .email(request.getEmail())
                .build();
    }

    private String generateOTP() {
        SecureRandom random = new SecureRandom();
        int otp = 100000 + random.nextInt(900000);
        return String.valueOf(otp);
    }

    private boolean sendOtpEmail(String toEmail, String otp, String username) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom("noreply@shopapp.com");
            message.setTo(toEmail);
            message.setSubject("Mã xác minh đặt lại mật khẩu - ShopApp");
            message.setText(String.format(
                    "Xin chào %s,\n\n" +
                            "Bạn đã yêu cầu đặt lại mật khẩu.\n\n" +
                            "Mã OTP của bạn là: %s\n\n" +
                            "Mã này sẽ hết hạn sau %d phút.\n\n" +
                            "Nếu bạn không yêu cầu đặt lại mật khẩu, vui lòng bỏ qua email này.\n\n" +
                            "Trân trọng,\n" +
                            "Đội ngũ ShopApp",
                    username, otp, OTP_EXPIRY_MINUTES
            ));

            mailSender.send(message);
            log.info("Email sent successfully to: {}", toEmail);
            return true;
        } catch (Exception e) {
            log.error("Failed to send email to: {}", toEmail, e);
            return false;
        }
    }

    // Clean up expired tokens (schedule this to run periodically)
    @Transactional
    public void cleanupExpiredTokens() {
        passwordResetTokenRepository.deleteByExpiryDateBefore(LocalDateTime.now());
        log.info("Cleaned up expired password reset tokens");
    }
}