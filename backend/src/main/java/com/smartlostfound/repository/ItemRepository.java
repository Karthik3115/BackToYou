package com.smartlostfound.repository;

import com.smartlostfound.entity.Item;
import com.smartlostfound.entity.ItemStatus;
import com.smartlostfound.entity.ItemType;
import com.smartlostfound.entity.ModerationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ItemRepository extends JpaRepository<Item, Long>, JpaSpecificationExecutor<Item> {

    Optional<Item> findByReferenceId(String referenceId);

    boolean existsByReferenceId(String referenceId);

    Page<Item> findByReportedByIdOrderByCreatedAtDesc(Long userId, Pageable pageable);

    List<Item> findTop5ByReportedByIdOrderByCreatedAtDesc(Long userId);

    List<Item> findTop8ByOrderByCreatedAtDesc();

    Page<Item> findByModerationStatusInOrderByCreatedAtDesc(List<ModerationStatus> statuses, Pageable pageable);

    long countByItemType(ItemType itemType);

    long countByStatus(ItemStatus status);

    long countByReportedByIdAndItemType(Long userId, ItemType itemType);

    long countByReportedByIdAndStatus(Long userId, ItemStatus status);

    long countByModerationStatus(ModerationStatus moderationStatus);

    @Query("SELECT i.category, COUNT(i) FROM Item i GROUP BY i.category ORDER BY COUNT(i) DESC")
    List<Object[]> countItemsByCategory();

    @Query("SELECT i.status, COUNT(i) FROM Item i GROUP BY i.status")
    List<Object[]> countItemsByStatus();

    @Query("SELECT i FROM Item i WHERE i.reportedBy.id = :userId ORDER BY i.createdAt DESC")
    List<Item> findAllByUserId(@Param("userId") Long userId);
}
