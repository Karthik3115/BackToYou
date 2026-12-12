package com.smartlostfound.service;

import com.smartlostfound.dto.response.*;
import com.smartlostfound.entity.*;
import com.smartlostfound.exception.BadRequestException;
import com.smartlostfound.exception.ResourceNotFoundException;
import com.smartlostfound.repository.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.*;

@Service
public class AdminService {

    private final UserRepository userRepository;
    private final ItemRepository itemRepository;
    private final ClaimRepository claimRepository;
    private final RecoveryRepository recoveryRepository;
    private final AuditLogService auditLogService;
    private final NotificationService notificationService;

    public AdminService(UserRepository userRepository,
                        ItemRepository itemRepository,
                        ClaimRepository claimRepository,
                        RecoveryRepository recoveryRepository,
                        AuditLogService auditLogService,
                        NotificationService notificationService) {
        this.userRepository = userRepository;
        this.itemRepository = itemRepository;
        this.claimRepository = claimRepository;
        this.recoveryRepository = recoveryRepository;
        this.auditLogService = auditLogService;
        this.notificationService = notificationService;
    }

    @Transactional(readOnly = true)
    public AdminDashboardDto getAdminDashboard() {
        AdminDashboardDto dto = new AdminDashboardDto();
        dto.setTotalUsers(userRepository.count());
        dto.setTotalLostItems(itemRepository.countByItemType(ItemType.LOST));
        dto.setTotalFoundItems(itemRepository.countByItemType(ItemType.FOUND));

        long pending = claimRepository.countByStatus(ClaimStatus.PENDING)
                + claimRepository.countByStatus(ClaimStatus.FORWARDED);
        dto.setPendingClaims(pending);
        dto.setApprovedClaims(claimRepository.countByStatus(ClaimStatus.APPROVED));
        dto.setRecoveredItems(itemRepository.countByStatus(ItemStatus.RECOVERED)
                + itemRepository.countByStatus(ItemStatus.CLOSED));
        dto.setPendingModerations(itemRepository.countByModerationStatus(ModerationStatus.PENDING_REVIEW));

        dto.setRecentReports(itemRepository.findTop8ByOrderByCreatedAtDesc()
                .stream()
                .map(item -> ItemDto.from(item, true))
                .toList());

        List<ClaimDto> pendingClaimsList = new ArrayList<>();
        pendingClaimsList.addAll(claimRepository.findByStatusOrderByCreatedAtDesc(
                        ClaimStatus.FORWARDED, PageRequest.of(0, 5))
                .getContent().stream().map(c -> ClaimDto.from(c, true)).toList());
        pendingClaimsList.addAll(claimRepository.findByStatusOrderByCreatedAtDesc(
                        ClaimStatus.PENDING, PageRequest.of(0, 5))
                .getContent().stream().map(c -> ClaimDto.from(c, true)).toList());
        dto.setPendingVerifications(pendingClaimsList.stream().limit(8).toList());

        return dto;
    }

    @Transactional(readOnly = true)
    public PageResponse<UserDto> getAllUsers(String query, int page, int size) {
        PageRequest pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50),
                Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<User> users = StringUtils.hasText(query)
                ? userRepository.findByFullNameContainingIgnoreCaseOrEmailContainingIgnoreCase(
                query.trim(), query.trim(), pageable)
                : userRepository.findAll(pageable);
        return PageResponse.from(users.map(UserDto::from));
    }

    @Transactional
    public UserDto updateUserRole(Long userId, Role newRole, User admin) {
        User target = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));
        if (target.getId().equals(admin.getId()) && newRole != Role.ADMIN) {
            throw new BadRequestException("You cannot demote your own administrator account");
        }
        target.setRole(newRole);
        User saved = userRepository.save(target);
        auditLogService.log(admin, "USER_ROLE_UPDATED", "User", saved.getId(),
                "Updated role for " + saved.getEmail() + " to " + newRole);
        return UserDto.from(saved);
    }

    @Transactional
    public UserDto toggleUserActive(Long userId, User admin) {
        User target = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));
        if (target.getId().equals(admin.getId())) {
            throw new BadRequestException("You cannot deactivate your own administrator account");
        }
        target.setActive(!target.isActive());
        User saved = userRepository.save(target);
        auditLogService.log(admin, saved.isActive() ? "USER_ACTIVATED" : "USER_DEACTIVATED",
                "User", saved.getId(),
                (saved.isActive() ? "Activated" : "Deactivated") + " user " + saved.getEmail());
        return UserDto.from(saved);
    }

    @Transactional(readOnly = true)
    public PageResponse<ItemDto> getAllItemsForAdmin(int page, int size) {
        PageRequest pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50),
                Sort.by(Sort.Direction.DESC, "createdAt"));
        return PageResponse.from(itemRepository.findAll(pageable).map(item -> ItemDto.from(item, true)));
    }

    @Transactional
    public ItemDto updateItemStatus(Long itemId, ItemStatus newStatus, User admin) {
        Item item = itemRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Item not found with ID: " + itemId));
        ItemStatus oldStatus = item.getStatus();
        item.setStatus(newStatus);
        Item saved = itemRepository.save(item);

        auditLogService.log(admin, "ITEM_STATUS_UPDATED", "Item", saved.getId(),
                "Changed status of " + saved.getReferenceId() + " from " + oldStatus + " to " + newStatus);

        notificationService.notifyUser(
                saved.getReportedBy(),
                "Item Status Updated",
                "The status of \"" + saved.getItemName() + "\" (" + saved.getReferenceId()
                        + ") was updated to " + newStatus.name() + ".",
                "STATUS_CHANGED",
                saved.getReferenceId()
        );

        return ItemDto.from(saved, true);
    }

    @Transactional(readOnly = true)
    public AnalyticsDto getAnalytics() {
        AnalyticsDto dto = new AnalyticsDto();
        List<Item> allItems = itemRepository.findAll();

        long lostCount = allItems.stream().filter(i -> i.getItemType() == ItemType.LOST).count();
        long foundCount = allItems.stream().filter(i -> i.getItemType() == ItemType.FOUND).count();
        long recoveredCount = allItems.stream()
                .filter(i -> i.getStatus() == ItemStatus.RECOVERED || i.getStatus() == ItemStatus.CLOSED)
                .count();

        dto.setTotalItems(allItems.size());
        dto.setTotalClaims(claimRepository.count());
        dto.setTotalRecoveries(recoveredCount);
        dto.setRecoveryRatePercent(allItems.isEmpty() ? 0.0
                : Math.round((recoveredCount * 1000.0) / allItems.size()) / 10.0);

        dto.setLostVsFoundStats(List.of(
                Map.of("name", "Lost Items", "count", lostCount),
                Map.of("name", "Found Items", "count", foundCount),
                Map.of("name", "Recovered", "count", recoveredCount)
        ));

        // Monthly trends for the last 6 months computed directly from Item records
        YearMonth currentMonth = YearMonth.now();
        List<Map<String, Object>> monthlyTrends = new ArrayList<>();
        for (int i = 5; i >= 0; i--) {
            YearMonth ym = currentMonth.minusMonths(i);
            long monthLost = allItems.stream()
                    .filter(item -> item.getItemType() == ItemType.LOST
                            && YearMonth.from(item.getEventDate()).equals(ym))
                    .count();
            long monthFound = allItems.stream()
                    .filter(item -> item.getItemType() == ItemType.FOUND
                            && YearMonth.from(item.getEventDate()).equals(ym))
                    .count();
            long monthRecovered = allItems.stream()
                    .filter(item -> (item.getStatus() == ItemStatus.RECOVERED || item.getStatus() == ItemStatus.CLOSED)
                            && YearMonth.from(item.getEventDate()).equals(ym))
                    .count();

            Map<String, Object> entry = new LinkedHashMap<>();
            entry.put("month", ym.getMonth().getDisplayName(TextStyle.SHORT, Locale.ENGLISH) + " " + ym.getYear());
            entry.put("lost", monthLost);
            entry.put("found", monthFound);
            entry.put("recovered", monthRecovered);
            monthlyTrends.add(entry);
        }
        dto.setMonthlyTrends(monthlyTrends);

        // Category distribution from DB query
        List<Map<String, Object>> categories = new ArrayList<>();
        for (Object[] row : itemRepository.countItemsByCategory()) {
            Map<String, Object> entry = new LinkedHashMap<>();
            entry.put("category", row[0]);
            entry.put("count", row[1]);
            categories.add(entry);
        }
        dto.setCategoryDistribution(categories);

        // Recovery/Status breakdown from DB query
        List<Map<String, Object>> statusStats = new ArrayList<>();
        for (Object[] row : itemRepository.countItemsByStatus()) {
            Map<String, Object> entry = new LinkedHashMap<>();
            entry.put("status", row[0].toString());
            entry.put("count", row[1]);
            statusStats.add(entry);
        }
        dto.setRecoveryStatistics(statusStats);

        return dto;
    }
}
