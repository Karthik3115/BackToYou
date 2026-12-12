package com.smartlostfound.service;

import com.smartlostfound.dto.response.*;
import com.smartlostfound.entity.*;
import com.smartlostfound.repository.*;
import com.smartlostfound.security.SecurityUtils;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class DashboardAnalyticsService {

    private static final DateTimeFormatter MONTH_LABEL = DateTimeFormatter.ofPattern("MMM yyyy", Locale.ENGLISH);

    private final UserRepository userRepository;
    private final ItemRepository itemRepository;
    private final ClaimRepository claimRepository;
    private final RecoveryRepository recoveryRepository;
    private final NotificationRepository notificationRepository;
    private final AuditLogService auditLogService;
    private final SecurityUtils securityUtils;

    public DashboardAnalyticsService(UserRepository userRepository,
                                     ItemRepository itemRepository,
                                     ClaimRepository claimRepository,
                                     RecoveryRepository recoveryRepository,
                                     NotificationRepository notificationRepository,
                                     AuditLogService auditLogService,
                                     SecurityUtils securityUtils) {
        this.userRepository = userRepository;
        this.itemRepository = itemRepository;
        this.claimRepository = claimRepository;
        this.recoveryRepository = recoveryRepository;
        this.notificationRepository = notificationRepository;
        this.auditLogService = auditLogService;
        this.securityUtils = securityUtils;
    }

    @Transactional(readOnly = true)
    public UserDashboardDto getUserDashboard() {
        User user = securityUtils.getCurrentUser();
        Long userId = user.getId();

        UserDashboardDto dto = new UserDashboardDto();
        dto.setTotalLostReports(itemRepository.countByReportedByIdAndItemType(userId, ItemType.LOST));
        dto.setTotalFoundReports(itemRepository.countByReportedByIdAndItemType(userId, ItemType.FOUND));
        dto.setActiveClaims(claimRepository.countByClaimantIdAndStatusIn(
                userId, List.of(ClaimStatus.PENDING, ClaimStatus.FORWARDED)));

        long recoveredClaims = recoveryRepository.countByClaimantIdAndRecoveryStatus(
                userId, RecoveryStatus.HANDED_OVER)
                + recoveryRepository.countByClaimantIdAndRecoveryStatus(
                userId, RecoveryStatus.CONFIRMED_BY_OWNER)
                + recoveryRepository.countByClaimantIdAndRecoveryStatus(
                userId, RecoveryStatus.CLOSED);
        long recoveredReported = itemRepository.countByReportedByIdAndStatus(userId, ItemStatus.RECOVERED)
                + itemRepository.countByReportedByIdAndStatus(userId, ItemStatus.CLOSED);
        dto.setRecoveredItems(Math.max(recoveredClaims, recoveredReported));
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
        for (ClaimStatus status : ClaimStatus.values()) {
            claimOverview.put(status.name(), claimRepository.countByClaimantIdAndStatus(userId, status));
        }
        dto.setClaimStatusOverview(claimOverview);

        return dto;
    }

    @Transactional(readOnly = true)
    public AdminDashboardDto getAdminDashboard() {
        AdminDashboardDto dto = new AdminDashboardDto();
        dto.setTotalUsers(userRepository.count());
        dto.setTotalLostItems(itemRepository.countByItemType(ItemType.LOST));
        dto.setTotalFoundItems(itemRepository.countByItemType(ItemType.FOUND));
        dto.setPendingClaims(claimRepository.countByStatus(ClaimStatus.PENDING)
                + claimRepository.countByStatus(ClaimStatus.FORWARDED));
        dto.setApprovedClaims(claimRepository.countByStatus(ClaimStatus.APPROVED));
        dto.setRecoveredItems(itemRepository.countByStatus(ItemStatus.RECOVERED)
                + itemRepository.countByStatus(ItemStatus.CLOSED));
        dto.setPendingModerations(itemRepository.countByModerationStatus(ModerationStatus.PENDING_REVIEW)
                + itemRepository.countByModerationStatus(ModerationStatus.FLAGGED));

        dto.setRecentReports(itemRepository.findTop8ByOrderByCreatedAtDesc()
                .stream()
                .map(item -> ItemDto.from(item, true))
                .toList());

        List<ClaimDto> pending = claimRepository
                .findAllByOrderByCreatedAtDesc(PageRequest.of(0, 20))
                .getContent()
                .stream()
                .filter(c -> c.getStatus() == ClaimStatus.PENDING || c.getStatus() == ClaimStatus.FORWARDED)
                .limit(8)
                .map(claim -> ClaimDto.from(claim, true))
                .toList();
        dto.setPendingVerifications(pending);

        return dto;
    }

    @Transactional(readOnly = true)
    public AnalyticsDto getAnalytics() {
        AnalyticsDto dto = new AnalyticsDto();
        List<Item> allItems = itemRepository.findAll();

        long lostCount = itemRepository.countByItemType(ItemType.LOST);
        long foundCount = itemRepository.countByItemType(ItemType.FOUND);
        dto.setTotalItems(allItems.size());
        dto.setTotalClaims(claimRepository.count());
        long totalRecoveries = itemRepository.countByStatus(ItemStatus.RECOVERED)
                + itemRepository.countByStatus(ItemStatus.CLOSED);
        dto.setTotalRecoveries(totalRecoveries);
        dto.setRecoveryRatePercent(allItems.isEmpty()
                ? 0.0
                : Math.round((totalRecoveries * 1000.0) / allItems.size()) / 10.0);

        dto.setLostVsFoundStats(List.of(
                Map.of("name", "Lost Items", "count", lostCount),
                Map.of("name", "Found Items", "count", foundCount)
        ));

        // Monthly reporting trends over the last 6 months computed from real records
        YearMonth currentMonth = YearMonth.now();
        Map<YearMonth, long[]> monthlyBuckets = new LinkedHashMap<>();
        for (int i = 5; i >= 0; i--) {
            monthlyBuckets.put(currentMonth.minusMonths(i), new long[]{0L, 0L});
        }
        for (Item item : allItems) {
            if (item.getEventDate() != null) {
                YearMonth ym = YearMonth.from(item.getEventDate());
                long[] counts = monthlyBuckets.get(ym);
                if (counts != null) {
                    if (item.getItemType() == ItemType.LOST) {
                        counts[0]++;
                    } else {
                        counts[1]++;
                    }
                }
            }
        }
        List<Map<String, Object>> monthlyTrends = new ArrayList<>();
        for (Map.Entry<YearMonth, long[]> entry : monthlyBuckets.entrySet()) {
            Map<String, Object> point = new LinkedHashMap<>();
            point.put("month", entry.getKey().format(MONTH_LABEL));
            point.put("lost", entry.getValue()[0]);
            point.put("found", entry.getValue()[1]);
            monthlyTrends.add(point);
        }
        dto.setMonthlyTrends(monthlyTrends);

        // Category distribution
        List<Map<String, Object>> categoryStats = new ArrayList<>();
        for (Object[] row : itemRepository.countItemsByCategory()) {
            Map<String, Object> entry = new LinkedHashMap<>();
            entry.put("category", row[0]);
            entry.put("count", row[1]);
            categoryStats.add(entry);
        }
        dto.setCategoryDistribution(categoryStats);

        // Status / recovery breakdown
        List<Map<String, Object>> recoveryStats = new ArrayList<>();
        for (Object[] row : itemRepository.countItemsByStatus()) {
            Map<String, Object> entry = new LinkedHashMap<>();
            entry.put("status", row[0].toString());
            entry.put("count", row[1]);
            recoveryStats.add(entry);
        }
        dto.setRecoveryStatistics(recoveryStats);

        return dto;
    }
}
