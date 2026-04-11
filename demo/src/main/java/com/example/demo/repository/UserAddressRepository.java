package com.example.demo.repository;

import com.example.demo.entity.User;
import com.example.demo.entity.UserAddress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserAddressRepository extends JpaRepository<UserAddress, Long> {
    List<UserAddress> findByUserOrderByIsDefaultDescIdDesc(User user);
    Optional<UserAddress> findByUserAndIsDefaultTrue(User user);
}