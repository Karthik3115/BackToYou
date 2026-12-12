package com.smartlostfound.controller;

import com.smartlostfound.dto.request.ItemRequest;
import com.smartlostfound.dto.response.ApiResponse;
import com.smartlostfound.dto.response.ItemDto;
import com.smartlostfound.dto.response.PageResponse;
import com.smartlostfound.entity.ItemStatus;
import com.smartlostfound.entity.ItemType;
import com.smartlostfound.entity.User;
import com.smartlostfound.security.SecurityUtils;
import com.smartlostfound.service.ItemService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/items")
public class ItemController {

    private final ItemService itemService;
    private final SecurityUtils securityUtils;

    public ItemController(ItemService itemService, SecurityUtils securityUtils) {
        this.itemService = itemService;
        this.securityUtils = securityUtils;
    }

    @PostMapping(value = "/lost", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<ItemDto>> reportLostMultipart(
            @RequestPart("item") @Valid ItemRequest request,
            @RequestPart(value = "image", required = false) MultipartFile image) {
        User currentUser = securityUtils.getCurrentUser();
        ItemDto created = itemService.reportLostItem(request, image, currentUser);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Lost item reported successfully", created));
    }

    @PostMapping(value = "/lost", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ApiResponse<ItemDto>> reportLostJson(@Valid @RequestBody ItemRequest request) {
        User currentUser = securityUtils.getCurrentUser();
        ItemDto created = itemService.reportLostItem(request, null, currentUser);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Lost item reported successfully", created));
    }

    @PostMapping(value = "/found", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<ItemDto>> reportFoundMultipart(
            @RequestPart("item") @Valid ItemRequest request,
            @RequestPart(value = "image", required = false) MultipartFile image) {
        User currentUser = securityUtils.getCurrentUser();
        ItemDto created = itemService.reportFoundItem(request, image, currentUser);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Found item registered successfully", created));
    }

    @PostMapping(value = "/found", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ApiResponse<ItemDto>> reportFoundJson(@Valid @RequestBody ItemRequest request) {
        User currentUser = securityUtils.getCurrentUser();
        ItemDto created = itemService.reportFoundItem(request, null, currentUser);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Found item registered successfully", created));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<ItemDto>>> getAllItems(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        return ResponseEntity.ok(ApiResponse.ok(itemService.getAllPublicItems(page, size, sortBy, sortDir)));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<PageResponse<ItemDto>>> searchItems(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String itemName,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) String color,
            @RequestParam(required = false) String brand,
            @RequestParam(required = false) ItemType itemType,
            @RequestParam(required = false) ItemStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        PageResponse<ItemDto> results = itemService.searchItems(
                keyword, itemName, category, location, startDate, endDate,
                color, brand, itemType, status, page, size, sortBy, sortDir);
        return ResponseEntity.ok(ApiResponse.ok(results));
    }

    @GetMapping("/my-reports")
    public ResponseEntity<ApiResponse<PageResponse<ItemDto>>> getMyReports(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size) {
        User currentUser = securityUtils.getCurrentUser();
        return ResponseEntity.ok(ApiResponse.ok(itemService.getMyReports(currentUser.getId(), page, size)));
    }

    @GetMapping("/{id:\\d+}")
    public ResponseEntity<ApiResponse<ItemDto>> getItemById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(itemService.getItemById(id)));
    }

    @GetMapping("/reference/{referenceId}")
    public ResponseEntity<ApiResponse<ItemDto>> getItemByReferenceId(@PathVariable String referenceId) {
        return ResponseEntity.ok(ApiResponse.ok(itemService.getItemByReferenceId(referenceId)));
    }

    @PutMapping(value = "/{id:\\d+}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<ItemDto>> updateItemMultipart(
            @PathVariable Long id,
            @RequestPart("item") @Valid ItemRequest request,
            @RequestPart(value = "image", required = false) MultipartFile image) {
        User currentUser = securityUtils.getCurrentUser();
        ItemDto updated = itemService.updateItem(id, request, image, currentUser);
        return ResponseEntity.ok(ApiResponse.ok("Item updated successfully", updated));
    }

    @PutMapping(value = "/{id:\\d+}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ApiResponse<ItemDto>> updateItemJson(
            @PathVariable Long id,
            @Valid @RequestBody ItemRequest request) {
        User currentUser = securityUtils.getCurrentUser();
        ItemDto updated = itemService.updateItem(id, request, null, currentUser);
        return ResponseEntity.ok(ApiResponse.ok("Item updated successfully", updated));
    }

    @DeleteMapping("/{id:\\d+}")
    public ResponseEntity<ApiResponse<Void>> deleteItem(@PathVariable Long id) {
        User currentUser = securityUtils.getCurrentUser();
        itemService.deleteItem(id, currentUser);
        return ResponseEntity.ok(ApiResponse.ok("Item report removed successfully", null));
    }
}
