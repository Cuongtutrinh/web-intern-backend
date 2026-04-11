package com.example.demo.service;

import com.example.demo.dto.request.AddAddressRequest;
import com.example.demo.dto.response.UserAddressResponse;
import com.example.demo.entity.User;
import com.example.demo.entity.UserAddress;
import com.example.demo.repository.UserAddressRepository;
import com.example.demo.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserAddressService {

    private final UserAddressRepository addressRepository;
    private final UserRepository userRepository;

    @Transactional
    public UserAddressResponse addAddress(AddAddressRequest request) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Nếu set làm mặc định, bỏ default của các địa chỉ khác
        if (request.getIsDefault()) {
            addressRepository.findByUserAndIsDefaultTrue(user)
                    .ifPresent(addr -> {
                        addr.setIsDefault(false);
                        addressRepository.save(addr);
                    });
        }

        // Nếu là địa chỉ đầu tiên, tự động set làm mặc định
        List<UserAddress> existingAddresses = addressRepository.findByUserOrderByIsDefaultDescIdDesc(user);
        if (existingAddresses.isEmpty()) {
            request.setIsDefault(true);
        }

        UserAddress address = UserAddress.builder()
                .user(user)
                .fullName(request.getFullName())
                .phoneNumber(request.getPhoneNumber())
                .address(request.getAddress())
                .city(request.getCity())
                .district(request.getDistrict())
                .ward(request.getWard())
                .isDefault(request.getIsDefault())
                .build();

        address = addressRepository.save(address);
        log.info("Address added for user: {}, ID: {}", username, address.getId());

        return mapToResponse(address);
    }

    @Transactional(readOnly = true)
    public List<UserAddressResponse> getUserAddresses() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return addressRepository.findByUserOrderByIsDefaultDescIdDesc(user)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public UserAddressResponse setDefaultAddress(Long addressId) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        UserAddress address = addressRepository.findById(addressId)
                .orElseThrow(() -> new RuntimeException("Address not found"));

        if (!address.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized");
        }

        // Bỏ default của các địa chỉ khác
        addressRepository.findByUserAndIsDefaultTrue(user)
                .ifPresent(addr -> {
                    addr.setIsDefault(false);
                    addressRepository.save(addr);
                });

        address.setIsDefault(true);
        address = addressRepository.save(address);

        log.info("Set default address for user: {}, Address ID: {}", username, addressId);

        return mapToResponse(address);
    }

    @Transactional
    public UserAddressResponse updateAddress(Long addressId, AddAddressRequest request) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        UserAddress address = addressRepository.findById(addressId)
                .orElseThrow(() -> new RuntimeException("Address not found"));

        if (!address.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized");
        }

        if (request.getIsDefault() && !address.getIsDefault()) {
            addressRepository.findByUserAndIsDefaultTrue(user)
                    .ifPresent(addr -> {
                        addr.setIsDefault(false);
                        addressRepository.save(addr);
                    });
        }

        // Cập nhật thông tin địa chỉ
        address.setFullName(request.getFullName());
        address.setPhoneNumber(request.getPhoneNumber());
        address.setAddress(request.getAddress());
        address.setCity(request.getCity());
        address.setDistrict(request.getDistrict());
        address.setWard(request.getWard());
        address.setIsDefault(request.getIsDefault());

        address = addressRepository.save(address);

        log.info("Updated address for user: {}, Address ID: {}", username, addressId);

        return mapToResponse(address);
    }

    @Transactional
    public void deleteAddress(Long addressId) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        UserAddress address = addressRepository.findById(addressId)
                .orElseThrow(() -> new RuntimeException("Address not found"));

        if (!address.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized");
        }

        boolean wasDefault = address.getIsDefault();
        addressRepository.delete(address);

        // Nếu xóa địa chỉ mặc định, set địa chỉ đầu tiên làm mặc định
        if (wasDefault) {
            List<UserAddress> remainingAddresses = addressRepository.findByUserOrderByIsDefaultDescIdDesc(user);
            if (!remainingAddresses.isEmpty()) {
                UserAddress newDefault = remainingAddresses.get(0);
                newDefault.setIsDefault(true);
                addressRepository.save(newDefault);
            }
        }

        log.info("Deleted address for user: {}, Address ID: {}", username, addressId);
    }

    @Transactional(readOnly = true)
    public UserAddressResponse getAddressById(Long addressId) {
        UserAddress address = addressRepository.findById(addressId)
                .orElseThrow(() -> new RuntimeException("Address not found"));
        return mapToResponse(address);
    }

    private UserAddressResponse mapToResponse(UserAddress address) {
        return UserAddressResponse.builder()
                .id(address.getId())
                .fullName(address.getFullName())
                .phoneNumber(address.getPhoneNumber())
                .address(address.getAddress())
                .city(address.getCity())
                .district(address.getDistrict())
                .ward(address.getWard())
                .isDefault(address.getIsDefault())
                .fullAddress(String.format("%s, %s, %s, %s",
                        address.getAddress(),
                        address.getWard(),
                        address.getDistrict(),
                        address.getCity()))
                .build();
    }
}