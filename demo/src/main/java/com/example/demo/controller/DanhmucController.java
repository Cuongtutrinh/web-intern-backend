package com.example.demo.controller;

import com.example.demo.dto.request.ApiResponse;
import com.example.demo.entity.Danhmuc;
import com.example.demo.dto.request.DanhmucRequest;
import com.example.demo.entity.Product;
import com.example.demo.service.DanhmucService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/danhmucs")
@RequiredArgsConstructor
@FieldDefaults(level = lombok.AccessLevel.PRIVATE, makeFinal = true)
public class DanhmucController {

    DanhmucService danhmucService;

    @GetMapping
    ApiResponse<List<Danhmuc>> getAllDanhmucs() {
        ApiResponse<List<Danhmuc>> apiResponse = new ApiResponse<>();
        apiResponse.setResult(danhmucService.getAllDanhmucs());
        return apiResponse;
    }

    @GetMapping("/trash")
    ApiResponse<List<Danhmuc>> getDeletedDanhmucs() {
        ApiResponse<List<Danhmuc>> apiResponse = new ApiResponse<>();
        apiResponse.setResult(danhmucService.getDeletedDanhmucs());
        return apiResponse;
    }

    @GetMapping("{id}")
    ApiResponse<Danhmuc> getById(@PathVariable Long id) {
        ApiResponse<Danhmuc> apiResponse = new ApiResponse<>();
        apiResponse.setResult(danhmucService.findById(id));
        return apiResponse;
    }

    @PostMapping("/createDanhmuc")
    ApiResponse<Danhmuc> createDanhmuc(@RequestBody DanhmucRequest danhmuc) {
        ApiResponse<Danhmuc> apiResponse = new ApiResponse<>();
        apiResponse.setResult(danhmucService.createDanhmuc(danhmuc));
        return apiResponse;
    }

    @PutMapping("/updateDanhmuc/{id}")
    ApiResponse<Danhmuc> updateDanhmuc(@PathVariable Long id, @RequestBody @Valid DanhmucRequest danhmucRequest) {
        ApiResponse<Danhmuc> apiResponse = new ApiResponse<>();
        apiResponse.setResult(danhmucService.updateDanhmuc(id, danhmucRequest));
        return apiResponse;
    }

    @DeleteMapping("/deleteDanhmuc/{id}")
    ApiResponse<Danhmuc> deleteDanhmuc(@PathVariable Long id) {
        ApiResponse<Danhmuc> apiResponse = new ApiResponse<>();
        apiResponse.setResult(danhmucService.deleteDanhmuc(id));
        return apiResponse;
    }

    @PutMapping("/restore/{id}")
    ApiResponse<Danhmuc> restoreDanhmuc(@PathVariable Long id) {
            ApiResponse<Danhmuc> apiResponse = new ApiResponse<>();
            apiResponse.setResult(danhmucService.restoreDanhmuc(id));
            return apiResponse;
    }

    @DeleteMapping("/permanent/{id}")
    ApiResponse<Danhmuc> permanentDeleteDanhmuc(@PathVariable Long id) {
        ApiResponse<Danhmuc> apiResponse = new ApiResponse<>();
        apiResponse.setResult(danhmucService.permanentDeleteDanhmuc(id));
        return apiResponse;
    }

    @GetMapping("/search")
    ApiResponse<List<Danhmuc>> searchActiveDanhmucs(@RequestParam(required = false) String keyword) {
        ApiResponse<List<Danhmuc>> apiResponse = new ApiResponse<>();
        apiResponse.setResult(danhmucService.searchActiveDanhmucs(keyword));
        return apiResponse;
    }
}
