package com.smartlostfound.service;

import com.smartlostfound.dto.response.*;
import com.smartlostfound.entity.ClaimStatus;
import com.smartlostfound.entity.ItemType;
import com.smartlostfound.entity.RecoveryStatus;
import com.smartlostfound.entity.User;
import com.smartlostfound.repository.ClaimRepository;
import com.smartlostfound.repository.ItemRepository;
import com.smartlostfound.repository.NotificationRepository;
import com.smartlostfound.repository.RecoveryRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class DashboardService {

    private final ItemRepository itemRepository;
    private final ClaimRepository claimRepository;
    private final RecoveryRepository recoveryRepository;
    private final NotificationRepository notificationRepository;
    private final AuditLogService auditLogService;

    public DashboardService(ItemRepository itemRepository,
                            ClaimRepository claimRepository,
                            RecoveryRepository recoveryRepository,
                            NotificationRepository notificationRepository,
                            AuditLogService auditLogService) {
        this.itemRepository = itemRepository;
        this.claimRepository = claimRepository;
        this.recoveryRepository = recoveryRepository;
        this.notificationRepository = notificationRepository;
        this.auditLogService = auditLogService;
    }

    @Transactional(readOnly = true)
    public UserDashboardDto getUserDashboard(User user) {
        Long userId = user.getId();
        UserDashboardDto dto = new UserDashboardDto();

        dto.setTotalLostReports(itemRepository.countByReportedByIdAndItemType(userId, ItemType.LOST));
        dto.setTotalFoundReports(itemRepository.countByReportedByIdAndItemType(userId, ItemType.FOUND));
        dto.setActiveClaims(claimRepository.countByClaimantIdAndStatusIn(
                userId, List.of(ClaimStatus.PENDING, ClaimStatus.FORWARDED)));

        long handedOverOrConfirmed = recoveryRepository.countByClaimantIdAndRecoveryStatus(userId, RecoveryStatus.HANDED_OVER)
                + recoveryRepository.countByClaimantIdAndRecoveryStatus(userId, RecoveryStatus.CONFIRMED_BY_OWNER)
                + recoveryRepository.countByClaimantIdAndRecoveryStatus(userId, RecoveryStatus.CLOSED);
        dto.setRecoveredItems(handedOverOrConfirmed);
        dto.setUnreadNotifications(notificationRepository.countByUserIdAndIsReadFalse(userId));

        dto.setRecentReports(itemRepository.findTop5ByReportedByIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(item -> ItemDto.from(item, true))
                .toList());

        dto.setRecentClaims(claimRepository.findByClaimantIdOrderByCreatedAtDesc(userId, PageRequest.of(0, 5))
                .getContent()
                .stream()
                .map(claim -> ClaimDto.from(claim, false))
                .toList());

        dto.setRecentActivities(auditLogService.getRecentUserActivities(userId));

        Map<String, Long> claimOverview = new LinkedHashMap<>();
        claimOverview.put("PENDING", claimRepository.countByClaimantIdAndStatus(userId, ClaimStatus.PENDING));
        claimOverview.put("FORWARDED", claimRepository.countByClaimantIdAndStatus(userId, ClaimStatus.FORWARDED));
        claimOverview.put("APPROVED", claimRepository.countByClaimantIdAndStatus(userId, ClaimStatus.APPROVED));
        claimOverview.put("REJECTED", claimRepository.countByClaimantIdAndStatus(userId, ClaimStatus.REJECTED));
        dto.setClaimStatusOverview(claimOverview);

        return dto;
    }
}
