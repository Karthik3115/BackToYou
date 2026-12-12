package com.smartlostfound.controller;

import com.smartlostfound.dto.request.ClaimReviewRequest;
import com.smartlostfound.dto.request.RecoveryConfirmRequest;
import com.smartlostfound.dto.request.RoleUpdateRequest;
import com.smartlostfound.dto.response.*;
import com.smartlostfound.entity.ClaimStatus;
import com.smartlostfound.entity.ItemStatus;
import com.smartlostfound.entity.User;
import com.smartlostfound.security.SecurityUtils;
import com.smartlostfound.service.AdminService;
import com.smartlostfound.service.AuditLogService;
import com.smartlostfound.service.ClaimService;
import com.smartlostfound.service.RecoveryService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;
    private final ClaimService claimService;
    private final RecoveryService recoveryService;
    private final AuditLogService auditLogService;
    private final SecurityUtils securityUtils;

    public AdminController(AdminService adminService,
                           ClaimService claimService,
                           RecoveryService recoveryService,
                           AuditLogService auditLogService,
                           SecurityUtils securityUtils) {
        this.adminService = adminService;
        this.claimService = claimService;
        this.recoveryService = recoveryService;
        this.auditLogService = auditLogService;
        this.securityUtils = securityUtils;
    }

    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<AdminDashboardDto>> getAdminDashboard() {
        return ResponseEntity.ok(ApiResponse.ok(adminService.getAdminDashboard()));
    }

    @GetMapping("/users")
    public ResponseEntity<ApiResponse<PageResponse<UserDto>>> getUsers(
            @RequestParam(required = false) String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.ok(adminService.getAllUsers(query, page, size)));
    }

    @PutMapping("/users/{id}/role")
    public ResponseEntity<ApiResponse<UserDto>> updateUserRole(
            @PathVariable Long id,
            @Valid @RequestBody RoleUpdateRequest request) {
        User admin = securityUtils.getCurrentUser();
        return ResponseEntity.ok(ApiResponse.ok("User role updated",
                adminService.updateUserRole(id, request.getRole(), admin)));
    }

    @PutMapping("/users/{id}/toggle-active")
    public ResponseEntity<ApiResponse<UserDto>> toggleUserActive(@PathVariable Long id) {
        User admin = securityUtils.getCurrentUser();
        return ResponseEntity.ok(ApiResponse.ok("User status updated",
                adminService.toggleUserActive(id, admin)));
    }

    @GetMapping("/items")
    public ResponseEntity<ApiResponse<PageResponse<ItemDto>>> getAllItems(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.ok(adminService.getAllItemsForAdmin(page, size)));
    }

    @PutMapping("/items/{id}/status")
    public ResponseEntity<ApiResponse<ItemDto>> updateItemStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        User admin = securityUtils.getCurrentUser();
        ItemStatus status = ItemStatus.valueOf(body.get("status").toUpperCase());
        return ResponseEntity.ok(ApiResponse.ok("Item status updated",
                adminService.updateItemStatus(id, status, admin)));
    }

    @GetMapping("/claims")
    public ResponseEntity<ApiResponse<PageResponse<ClaimDto>>> getClaims(
            @RequestParam(required = false) ClaimStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.ok(claimService.getAllClaims(status, page, size)));
    }

    @PutMapping("/claims/{id}/approve")
    public ResponseEntity<ApiResponse<ClaimDto>> approveClaim(
            @PathVariable Long id,
            @RequestBody(required = false) @Valid ClaimReviewRequest request) {
        User admin = securityUtils.getCurrentUser();
        return ResponseEntity.ok(ApiResponse.ok("Claim approved successfully",
                claimService.approveClaim(id, request, admin)));
    }

    @PutMapping("/claims/{id}/reject")
    public ResponseEntity<ApiResponse<ClaimDto>> rejectClaim(
            @PathVariable Long id,
            @RequestBody(required = false) @Valid ClaimReviewRequest request) {
        User admin = securityUtils.getCurrentUser();
        return ResponseEntity.ok(ApiResponse.ok("Claim rejected",
                claimService.rejectClaim(id, request, admin)));
    }

    @GetMapping("/recoveries")
    public ResponseEntity<ApiResponse<PageResponse<RecoveryDto>>> getAllRecoveries(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.ok(recoveryService.getAllRecoveries(page, size)));
    }

    @PostMapping("/recoveries/{itemId}/handover")
    public ResponseEntity<ApiResponse<RecoveryDto>> verifyHandover(
            @PathVariable Long itemId,
            @RequestBody(required = false) @Valid RecoveryConfirmRequest request) {
        User admin = securityUtils.getCurrentUser();
        return ResponseEntity.ok(ApiResponse.ok("Handover verified and item marked as RECOVERED",
                recoveryService.verifyHandover(itemId, request, admin)));
    }

    @PostMapping("/recoveries/{itemId}/close")
    public ResponseEntity<ApiResponse<RecoveryDto>> closeRecovery(@PathVariable Long itemId) {
        User admin = securityUtils.getCurrentUser();
        return ResponseEntity.ok(ApiResponse.ok("Recovery closed",
                recoveryService.closeRecovery(itemId, admin)));
    }

    @GetMapping("/analytics")
    public ResponseEntity<ApiResponse<AnalyticsDto>> getAnalytics() {
        return ResponseEntity.ok(ApiResponse.ok(adminService.getAnalytics()));
    }

    @GetMapping("/audit-logs")
    public ResponseEntity<ApiResponse<PageResponse<AuditLogDto>>> getAuditLogs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.ok(auditLogService.getAllAuditLogs(page, size)));
    }
}
