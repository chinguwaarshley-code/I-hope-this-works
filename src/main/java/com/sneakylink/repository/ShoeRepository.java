package com.sneakylink.repository;

import com.sneakylink.model.Shoe;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface ShoeRepository extends JpaRepository<Shoe, Long> {

    Optional<Shoe> findBySkuIgnoreCase(String sku);

    @Query("SELECT DISTINCT s.colorway FROM Shoe s ORDER BY s.colorway ASC")
    List<String> findDistinctColorways();

    @Query("SELECT DISTINCT s.material FROM Shoe s ORDER BY s.material ASC")
    List<String> findDistinctMaterials();

    @Query("SELECT DISTINCT s.category FROM Shoe s ORDER BY s.category ASC")
    List<String> findDistinctCategories();

    @Query("SELECT s FROM Shoe s " +
           "WHERE (:q IS NULL OR :q = '' OR " +
           "       LOWER(s.name) LIKE LOWER(CONCAT('%', :q, '%')) OR " +
           "       LOWER(s.brand) LIKE LOWER(CONCAT('%', :q, '%')) OR " +
           "       LOWER(s.sku) LIKE LOWER(CONCAT('%', :q, '%'))) " +
           "  AND (:colorway IS NULL OR :colorway = '' OR :colorway = 'ALL' OR LOWER(s.colorway) = LOWER(:colorway)) " +
           "  AND (:material IS NULL OR :material = '' OR :material = 'ALL' OR LOWER(s.material) = LOWER(:material)) " +
           "  AND (:category IS NULL OR :category = '' OR :category = 'ALL' OR LOWER(s.category) = LOWER(:category)) " +
           "  AND (:size IS NULL OR (s.minSize <= :size AND s.maxSize >= :size)) " +
           "ORDER BY s.featured DESC, s.id ASC")
    List<Shoe> searchShoes(
            @Param("q") String q,
            @Param("colorway") String colorway,
            @Param("material") String material,
            @Param("category") String category,
            @Param("size") Double size
    );
}
