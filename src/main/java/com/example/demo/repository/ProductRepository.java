package com.example.demo.repository;

import com.example.demo.model.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {

    Page<Product> findByCategoryId(Long categoryId, Pageable pageable);

    List<Product> findByStockQuantityGreaterThan(Integer stockQuantity);

    @EntityGraph(attributePaths = {"category"})
    @Query("SELECT p FROM Product p")
    List<Product> findAllWithCategory();

    @EntityGraph(attributePaths = {"category"})
    @Override
    Optional<Product> findById(Long id);

    @Query("SELECT p FROM Product p WHERE " +
       "(:name IS NULL OR UPPER(CAST(p.name AS string)) LIKE UPPER(CONCAT('%', CAST(:name AS string), '%'))) AND " +
       "(:minPrice IS NULL OR p.price >= :minPrice) AND " +
       "(:maxPrice IS NULL OR p.price <= :maxPrice) AND " +
       "(:categoryId IS NULL OR p.category.id = :categoryId)")
    Page<Product> searchProducts(@Param("name") String name,
                                @Param("minPrice") Double minPrice,
                                @Param("maxPrice") Double maxPrice,
                                @Param("categoryId") Long categoryId,
                                Pageable pageable);
    @Query("SELECT COUNT(o) FROM OrderItem o WHERE o.product.id = :productId")
    Long countOrderItemsByProductId(@Param("productId") Long productId);
}