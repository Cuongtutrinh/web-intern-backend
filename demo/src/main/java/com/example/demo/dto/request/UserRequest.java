package com.example.demo.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.util.Date;
import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = lombok.AccessLevel.PRIVATE)
public class UserRequest {
    @NotBlank(message = "Username khong duoc de trong")
    @Size(min = 3, message = "Username phai lon hon 3 ky tu")
    String username;

    @NotBlank(message = "Password khong duoc de trong")
    @Size(min = 6, message = "Password phai lon hon 6 ky tu")
    String password;

    @NotBlank(message = "Email khong duoc de trong")
    @Email(message = "Email khong hop le")
    String email;

    boolean status;

    Set<String> roles;

    Date createdAt;

    public boolean getStatus() {
        return status;
    }
}
