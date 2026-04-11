package com.example.demo.repository;

import com.example.demo.entity.Danhmuc;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DanhmucRepository extends JpaRepository<Danhmuc, Long> {
    @Query("SELECT d FROM Danhmuc d WHERE d.expiredAt IS NULL")
    List<Danhmuc> findAllActive();

    // ← Tìm categories đã bị xóa
    @Query("SELECT d FROM Danhmuc d WHERE d.expiredAt IS NOT NULL")
    List<Danhmuc> findAllDeleted();

    // ← Tìm by ID và chưa bị xóa
    @Query("SELECT d FROM Danhmuc d WHERE d.id = :id AND d.expiredAt IS NULL")
    Optional<Danhmuc> findByIdAndNotDeleted(Long id);

    @Query("SELECT d FROM Danhmuc d WHERE d.expiredAt IS NULL AND LOWER(d.name) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Danhmuc> searchActiveByName(String keyword);
}
