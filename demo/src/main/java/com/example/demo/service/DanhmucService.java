package com.example.demo.service;

import com.example.demo.entity.Danhmuc;
import com.example.demo.entity.Product;
import com.example.demo.repository.DanhmucRepository;
import com.example.demo.dto.request.DanhmucRequest;
import com.example.demo.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = lombok.AccessLevel.PRIVATE, makeFinal = true)
public class DanhmucService {

    DanhmucRepository danhmucRepository;
    ProductRepository productRepository;

    public List<Danhmuc> getAllDanhmucs() {
        return danhmucRepository.findAllActive();
    }

    public List<Danhmuc> getDeletedDanhmucs() {
        return danhmucRepository.findAllDeleted();
    }

    public Danhmuc findById(Long id) {
        return danhmucRepository.findByIdAndNotDeleted(id)
                .orElseThrow(() -> new RuntimeException("Danhmuc not found"));
    }

    public Danhmuc createDanhmuc( DanhmucRequest danhmucRequest) {
        Danhmuc danhmuc = new Danhmuc();
        danhmuc.setName(danhmucRequest.getName());
        danhmuc.setCreatedAt(danhmucRequest.getCreatedAt());
        danhmuc.setExpiredAt(null);
        danhmuc.setStatus("ACTIVE");
        danhmucRepository.save(danhmuc);
        return danhmuc;
    }

    public Danhmuc deleteDanhmuc(Long id) {
        Danhmuc danhmuc = danhmucRepository.findByIdAndNotDeleted(id)
                .orElseThrow(() -> new RuntimeException("Danh muc not found or already deleted"));

        List<Product> productsInCategory = productRepository.findByDanhmucId((id));

        if (!productsInCategory.isEmpty()) {
            String productNames = productsInCategory.stream()
                    .map(Product::getName)
                    .limit(5)
                    .reduce((a, b) -> a + ", " + b)
                    .orElse("");

            throw new RuntimeException("Cannot delete danh muc '" + danhmuc.getName() + "'. " +
                    "It is being used by " + productsInCategory.size() + " product(s): " + productNames +
                    (productsInCategory.size() > 5 ? "..." : "") +
                    ". Please reassign or delete these products first.");
        }

        danhmuc.setExpiredAt(LocalDateTime.now());
        danhmuc.setStatus("DELETED");

        return danhmucRepository.save(danhmuc);
    }

    public Danhmuc restoreDanhmuc(Long id) {
        Danhmuc danhmuc = danhmucRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Danh muc not found"));

        if (danhmuc.getExpiredAt() == null) {
            throw new RuntimeException("Danh muc is not deleted");
        }

        danhmuc.setExpiredAt(null);
        danhmuc.setStatus("ACTIVE");

        return danhmucRepository.save(danhmuc);
    }

    public Danhmuc permanentDeleteDanhmuc(Long id) {
        Danhmuc danhmuc = danhmucRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Danh muc not found"));

        if (danhmuc.getExpiredAt() == null) {
            throw new RuntimeException("Danh muc must be deleted first before permanent deletion");
        }

        danhmucRepository.deleteById(id);

        return danhmuc;
    }

    public Danhmuc updateDanhmuc(Long id, DanhmucRequest danhmucRequest) {
        Danhmuc danhmuc = danhmucRepository.findByIdAndNotDeleted(id)
                .orElseThrow(() -> new RuntimeException("Danh muc not found or has been deleted"));

        danhmuc.setName(danhmucRequest.getName());
        return danhmucRepository.save(danhmuc);
    }

    public List<Danhmuc> searchActiveDanhmucs(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return danhmucRepository.findAllActive();
        }
        return danhmucRepository.searchActiveByName(keyword.trim());
    }
}
