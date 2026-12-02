package com.sneakylink.repository;

import com.sneakylink.model.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {
    List<CartItem> findBySessionIdOrderByIdAsc(String sessionId);
    Optional<CartItem> findBySessionIdAndShoeIdAndSelectedSize(String sessionId, Long shoeId, String selectedSize);
    void deleteBySessionId(String sessionId);
}
