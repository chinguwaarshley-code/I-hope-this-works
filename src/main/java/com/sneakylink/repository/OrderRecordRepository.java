package com.sneakylink.repository;

import com.sneakylink.model.OrderRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface OrderRecordRepository extends JpaRepository<OrderRecord, Long> {
    List<OrderRecord> findBySessionIdOrderByCreatedAtDesc(String sessionId);
    List<OrderRecord> findAllByOrderByCreatedAtDesc();
}
