package com.smartlostfound.controller;

import com.smartlostfound.dto.request.ClaimReviewRequest;
import com.smartlostfound.dto.request.ModerationActionRequest;
import com.smartlostfound.dto.response.ApiResponse;
import com.smartlostfound.dto.response.ClaimDto;
import com.smartlostfound.dto.response.ItemDto;
import com.smartlostfound.dto.response.PageResponse;
import com.smartlostfound.entity.ClaimStatus;
import com.smartlostfound.entity.ModerationStatus;
import com.smartlostfound.entity.User;
import com.smartlostfound.security.SecurityUtils;
import com.smartlostfound.service.ClaimService;
import com.smartlostfound.service.ItemService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/moderator")
@PreAuthorize("hasAnyRole('MODERATOR', 'ADMIN')")
public class ModeratorController {

    private final ItemService itemService;
    private final ClaimService claimService;
    private final SecurityUtils securityUtils;

    public ModeratorController(ItemService itemService,
                               ClaimService claimService,
                               SecurityUtils securityUtils) {
        this.itemService = itemService;
        this.claimService = claimService;
        this.securityUtils = securityUtils;
    }

    @GetMapping("/items")
    public ResponseEntity<ApiResponse<PageResponse<ItemDto>>> getModerationQueue(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.ok(itemService.getModeratorQueue(page, size)));
    }

    @PutMapping("/items/{id}/verify")
    public ResponseEntity<ApiResponse<ItemDto>> verifyItem(
            @PathVariable Long id,
            @RequestBody(required = false) @Valid ModerationActionRequest request) {
        User moderator = securityUtils.getCurrentUser();
        return ResponseEntity.ok(ApiResponse.ok("Item verified",
                itemService.moderateItem(id, ModerationStatus.VERIFIED, request, moderator)));
    }

    @PutMapping("/items/{id}/flag")
    public ResponseEntity<ApiResponse<ItemDto>> flagItem(
            @PathVariable Long id,
            @RequestBody(required = false) @Valid ModerationActionRequest request) {
        User moderator = securityUtils.getCurrentUser();
        return ResponseEntity.ok(ApiResponse.ok("Item flagged for review",
                itemService.moderateItem(id, ModerationStatus.FLAGGED, request, moderator)));
    }

    @PutMapping("/items/{id}/remove")
    public ResponseEntity<ApiResponse<ItemDto>> removeItemContent(
            @PathVariable Long id,
            @RequestBody(required = false) @Valid ModerationActionRequest request) {
        User moderator = securityUtils.getCurrentUser();
        return ResponseEntity.ok(ApiResponse.ok("Item removed from public listings",
                itemService.moderateItem(id, ModerationStatus.REMOVED, request, moderator)));
    }

    @DeleteMapping("/items/{id}/image")
    public ResponseEntity<ApiResponse<ItemDto>> removeInappropriateImage(@PathVariable Long id) {
        User moderator = securityUtils.getCurrentUser();
        return ResponseEntity.ok(ApiResponse.ok("Image removed by moderator",
                itemService.removeItemImage(id, moderator)));
    }

    @GetMapping("/claims")
    public ResponseEntity<ApiResponse<PageResponse<ClaimDto>>> getPendingClaims(
            @RequestParam(required = false) ClaimStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.ok(claimService.getAllClaims(status, page, size)));
    }

    @PutMapping("/claims/{id}/forward")
    public ResponseEntity<ApiResponse<ClaimDto>> forwardClaimToAdmin(
            @PathVariable Long id,
            @RequestBody(required = false) @Valid ClaimReviewRequest request) {
        User moderator = securityUtils.getCurrentUser();
        return ResponseEntity.ok(ApiResponse.ok("Claim forwarded to administrators",
                claimService.forwardClaimToAdmin(id, request, moderator)));
    }
}
