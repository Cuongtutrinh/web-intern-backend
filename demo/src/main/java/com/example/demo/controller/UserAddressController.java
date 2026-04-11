package com.example.demo.controller;

import com.example.demo.dto.request.AddAddressRequest;
import com.example.demo.dto.request.ApiResponse;
import com.example.demo.dto.response.UserAddressResponse;
import com.example.demo.service.UserAddressService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/user/addresses")
@RequiredArgsConstructor
public class UserAddressController {

    private final UserAddressService addressService;

    @PostMapping
    public ResponseEntity<ApiResponse<UserAddressResponse>> addAddress(
            @Valid @RequestBody AddAddressRequest request) {
        UserAddressResponse response = addressService.addAddress(request);
        return ResponseEntity.ok(ApiResponse.<UserAddressResponse>builder()
                .code(0)
                .message("Address added successfully")
                .result(response)
                .build());
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<UserAddressResponse>>> getUserAddresses() {
        List<UserAddressResponse> addresses = addressService.getUserAddresses();
        return ResponseEntity.ok(ApiResponse.<List<UserAddressResponse>>builder()
                .code(0)
                .message("Success")
                .result(addresses)
                .build());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<UserAddressResponse>> getAddress(@PathVariable Long id) {
        UserAddressResponse address = addressService.getAddressById(id);
        return ResponseEntity.ok(ApiResponse.<UserAddressResponse>builder()
                .code(0)
                .message("Success")
                .result(address)
                .build());
    }

    @PutMapping("/{id}/set-default")
    public ResponseEntity<ApiResponse<UserAddressResponse>> setDefaultAddress(@PathVariable Long id) {
        UserAddressResponse response = addressService.setDefaultAddress(id);
        return ResponseEntity.ok(ApiResponse.<UserAddressResponse>builder()
                .code(0)
                .message("Default address updated")
                .result(response)
                .build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<UserAddressResponse>> updateAddress( @PathVariable Long id, @Valid @RequestBody AddAddressRequest request) {
        UserAddressResponse response = addressService.updateAddress(id, request);
        return ResponseEntity.ok(ApiResponse.<UserAddressResponse>builder()
                .code(0)
                .message("Address updated successfully")
                .result(response)
                .build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteAddress(@PathVariable Long id) {
        addressService.deleteAddress(id);
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .code(0)
                .message("Address deleted successfully")
                .build());
    }
}