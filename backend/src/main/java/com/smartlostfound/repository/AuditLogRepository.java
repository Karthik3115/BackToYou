package com.smartlostfound.repository;

import com.smartlostfound.entity.AuditLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    Page<AuditLog> findAllByOrderByCreatedAtDesc(Pageable pageable);

    List<AuditLog> findTop10ByPerformedByIdOrderByCreatedAtDesc(Long userId);

    Page<AuditLog> findByPerformedByIdOrderByCreatedAtDesc(Long userId, Pageable pageable);
}
