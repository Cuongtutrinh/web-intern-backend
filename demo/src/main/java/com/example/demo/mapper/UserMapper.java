package com.example.demo.mapper;

import com.example.demo.dto.request.UserRequest;
import com.example.demo.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface UserMapper {
    User user(UserRequest request);

    void updateUser(@MappingTarget User user, UserRequest request);
}
