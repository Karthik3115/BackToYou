package com.smartlostfound.repository;

import com.smartlostfound.entity.Recovery;
import com.smartlostfound.entity.RecoveryStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RecoveryRepository extends JpaRepository<Recovery, Long> {

    Optional<Recovery> findByItemId(Long itemId);

    Page<Recovery> findByClaimantIdOrderByUpdatedAtDesc(Long claimantId, Pageable pageable);

    Page<Recovery> findAllByOrderByUpdatedAtDesc(Pageable pageable);

    long countByClaimantIdAndRecoveryStatus(Long claimantId, RecoveryStatus status);

    long countByRecoveryStatus(RecoveryStatus status);
}
