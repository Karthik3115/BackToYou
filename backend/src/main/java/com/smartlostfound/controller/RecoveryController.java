package com.smartlostfound.controller;

import com.smartlostfound.dto.request.RecoveryConfirmRequest;
import com.smartlostfound.dto.response.ApiResponse;
import com.smartlostfound.dto.response.PageResponse;
import com.smartlostfound.dto.response.RecoveryDto;
import com.smartlostfound.entity.User;
import com.smartlostfound.security.SecurityUtils;
import com.smartlostfound.service.RecoveryService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/recovery")
public class RecoveryController {

    private final RecoveryService recoveryService;
    private final SecurityUtils securityUtils;

    public RecoveryController(RecoveryService recoveryService, SecurityUtils securityUtils) {
        this.recoveryService = recoveryService;
        this.securityUtils = securityUtils;
    }

    @PostMapping("/{itemId}/confirm")
    public ResponseEntity<ApiResponse<RecoveryDto>> confirmRecovery(
            @PathVariable Long itemId,
            @RequestBody(required = false) @Valid RecoveryConfirmRequest request) {
        User currentUser = securityUtils.getCurrentUser();
        RecoveryDto updated = recoveryService.confirmCollection(itemId, request, currentUser);
        return ResponseEntity.ok(ApiResponse.ok("Recovery status updated successfully", updated));
    }

    @GetMapping("/my-recoveries")
    public ResponseEntity<ApiResponse<PageResponse<RecoveryDto>>> getMyRecoveries(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size) {
        User currentUser = securityUtils.getCurrentUser();
        return ResponseEntity.ok(ApiResponse.ok(recoveryService.getMyRecoveries(currentUser.getId(), page, size)));
    }
}
