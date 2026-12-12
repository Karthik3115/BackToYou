package com.smartlostfound.repository;

import com.smartlostfound.entity.Claim;
import com.smartlostfound.entity.ClaimStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ClaimRepository extends JpaRepository<Claim, Long> {

    Optional<Claim> findByClaimReferenceId(String claimReferenceId);

    boolean existsByClaimReferenceId(String claimReferenceId);

    boolean existsByItemIdAndClaimantIdAndStatusIn(Long itemId, Long claimantId, List<ClaimStatus> statuses);

    List<Claim> findByItemIdAndStatusIn(Long itemId, List<ClaimStatus> statuses);

    Page<Claim> findByClaimantIdOrderByCreatedAtDesc(Long claimantId, Pageable pageable);

    Page<Claim> findByStatusOrderByCreatedAtDesc(ClaimStatus status, Pageable pageable);

    Page<Claim> findAllByOrderByCreatedAtDesc(Pageable pageable);

    long countByStatus(ClaimStatus status);

    long countByClaimantIdAndStatusIn(Long claimantId, List<ClaimStatus> statuses);

    long countByClaimantIdAndStatus(Long claimantId, ClaimStatus status);
}
