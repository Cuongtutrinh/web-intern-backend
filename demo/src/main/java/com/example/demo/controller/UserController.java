package com.example.demo.controller;

import com.example.demo.dto.request.ApiResponse;
import com.example.demo.dto.request.ChangePasswordRequest;
import com.example.demo.dto.request.UserRequest;
import com.example.demo.entity.User;
import com.example.demo.service.UserService;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserController {
    UserService userService;

    @GetMapping
    ApiResponse<List<User>> getAllUsers() {
        ApiResponse<List<User>> apiResponse = new ApiResponse<>();
        apiResponse.setResult(userService.getAllUsers());
        return apiResponse;
    }

    @GetMapping("/{id}")
    ApiResponse<User> getUserById(@PathVariable String id) {
        ApiResponse<User> apiResponse = new ApiResponse<>();
        apiResponse.setResult(userService.getUserById(id));
        return apiResponse;
    }

    @PostMapping("/createUser")
    ApiResponse<User> createUser(@RequestBody @Valid UserRequest request) {
        ApiResponse<User> apiResponse = new ApiResponse<>();
        apiResponse.setResult(userService.createUser(request));
        return apiResponse;
    }

    @DeleteMapping("/deleteUsers/{id}")
    ApiResponse<User> deleteUser(@PathVariable String id){
        ApiResponse<User> apiResponse = new ApiResponse<>();
        apiResponse.setResult(userService.deleteUser(id));
        return apiResponse;
    }

    @PutMapping("/editUsers/{id}")
    ApiResponse<User> editUser(@PathVariable String id, @RequestBody @Valid UserRequest request){
        ApiResponse<User> apiResponse = new ApiResponse<>();
        apiResponse.setResult(userService.updateUser(id, request));
        return apiResponse;
    }

    @GetMapping("/myinfo")
    ApiResponse<User> getMyInfo() {
        ApiResponse<User> apiResponse = new ApiResponse<>();
        apiResponse.setResult(userService.getMyInfo());
        return apiResponse;
    }

    @PutMapping("/change-password")
    public ApiResponse<String> changePassword(
            @RequestBody ChangePasswordRequest request,
            Authentication authentication
    ) {
        try {
            String username = authentication.getName();
            userService.changePassword(username, request);
            return ApiResponse.<String>builder()
                    .code(0)
                    .message("Password changed successfully")
                    .result("OK")
                    .build();
        } catch (Exception e) {
            return ApiResponse.<String>builder()
                    .code(1)
                    .message(e.getMessage())
                    .build();
        }
    }
}
