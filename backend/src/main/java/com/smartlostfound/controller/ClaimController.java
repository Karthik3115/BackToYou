package com.smartlostfound.controller;

import com.smartlostfound.dto.request.ClaimRequest;
import com.smartlostfound.dto.response.ApiResponse;
import com.smartlostfound.dto.response.ClaimDto;
import com.smartlostfound.dto.response.PageResponse;
import com.smartlostfound.entity.User;
import com.smartlostfound.security.SecurityUtils;
import com.smartlostfound.service.ClaimService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/claims")
public class ClaimController {

    private final ClaimService claimService;
    private final SecurityUtils securityUtils;

    public ClaimController(ClaimService claimService, SecurityUtils securityUtils) {
        this.claimService = claimService;
        this.securityUtils = securityUtils;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<ClaimDto>> submitClaimMultipart(
            @RequestPart("claim") @Valid ClaimRequest request,
            @RequestPart(value = "document", required = false) MultipartFile document) {
        User currentUser = securityUtils.getCurrentUser();
        ClaimDto created = claimService.submitClaim(request, document, currentUser);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Ownership claim submitted successfully", created));
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ApiResponse<ClaimDto>> submitClaimJson(@Valid @RequestBody ClaimRequest request) {
        User currentUser = securityUtils.getCurrentUser();
        ClaimDto created = claimService.submitClaim(request, null, currentUser);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Ownership claim submitted successfully", created));
    }

    @GetMapping("/my-claims")
    public ResponseEntity<ApiResponse<PageResponse<ClaimDto>>> getMyClaims(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size) {
        User currentUser = securityUtils.getCurrentUser();
        return ResponseEntity.ok(ApiResponse.ok(claimService.getMyClaims(currentUser.getId(), page, size)));
    }
}
