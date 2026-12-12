package com.smartlostfound.service;

import com.smartlostfound.dto.request.ItemRequest;
import com.smartlostfound.dto.request.ModerationActionRequest;
import com.smartlostfound.dto.response.ItemDto;
import com.smartlostfound.dto.response.PageResponse;
import com.smartlostfound.entity.*;
import com.smartlostfound.exception.BadRequestException;
import com.smartlostfound.exception.ForbiddenException;
import com.smartlostfound.exception.ResourceNotFoundException;
import com.smartlostfound.repository.ItemRepository;
import com.smartlostfound.security.SecurityUtils;
import com.smartlostfound.util.ReferenceIdGenerator;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
public class ItemService {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("createdAt", "eventDate", "itemName", "category");

    private final ItemRepository itemRepository;
    private final FileStorageService fileStorageService;
    private final NotificationService notificationService;
    private final AuditLogService auditLogService;
    private final SecurityUtils securityUtils;

    public ItemService(ItemRepository itemRepository,
                       FileStorageService fileStorageService,
                       NotificationService notificationService,
                       AuditLogService auditLogService,
                       SecurityUtils securityUtils) {
        this.itemRepository = itemRepository;
        this.fileStorageService = fileStorageService;
        this.notificationService = notificationService;
        this.auditLogService = auditLogService;
        this.securityUtils = securityUtils;
    }

    @Transactional
    public ItemDto reportLostItem(ItemRequest request, MultipartFile image, User reporter) {
        return createItem(request, image, ItemType.LOST, ItemStatus.LOST, "LST", reporter);
    }

    @Transactional
    public ItemDto reportFoundItem(ItemRequest request, MultipartFile image, User reporter) {
        return createItem(request, image, ItemType.FOUND, ItemStatus.FOUND, "FND", reporter);
    }

    private ItemDto createItem(ItemRequest request,
                               MultipartFile image,
                               ItemType type,
                               ItemStatus initialStatus,
                               String prefix,
                               User reporter) {
        Item item = new Item();
        item.setReferenceId(generateUniqueReferenceId(prefix));
        item.setItemName(request.getItemName().trim());
        item.setCategory(request.getCategory().trim());
        item.setDescription(request.getDescription().trim());
        item.setItemType(type);
        item.setColor(trimOrNull(request.getColor()));
        item.setBrand(trimOrNull(request.getBrand()));
        item.setLocation(request.getLocation().trim());
        item.setEventDate(request.getEventDate());
        item.setSensitiveDetails(trimOrNull(request.getSensitiveDetails()));
        item.setContactInfo(trimOrNull(request.getContactInfo()));
        item.setStorageLocation(trimOrNull(request.getStorageLocation()));
        item.setStatus(initialStatus);
        item.setModerationStatus(ModerationStatus.PENDING_REVIEW);
        item.setReportedBy(reporter);

        if (image != null && !image.isEmpty()) {
            item.setImagePath(fileStorageService.storeImage(image));
        } else if (StringUtils.hasText(request.getImagePath())) {
            item.setImagePath(request.getImagePath().trim());
        }

        Item saved = itemRepository.save(item);

        auditLogService.log(reporter, "ITEM_REPORTED_" + type.name(), "Item", saved.getId(),
                "Reported " + type.name().toLowerCase() + " item " + saved.getReferenceId() + " (" + saved.getItemName() + ")");

        notificationService.notifyUser(
                reporter,
                type == ItemType.LOST ? "Lost Item Report Submitted" : "Found Item Registered",
                "Your " + type.name().toLowerCase() + " report for \"" + saved.getItemName()
                        + "\" has been logged with reference ID " + saved.getReferenceId() + ".",
                "ITEM_REPORTED",
                saved.getReferenceId()
        );

        return ItemDto.from(saved, true);
    }

    @Transactional(readOnly = true)
    public PageResponse<ItemDto> getAllPublicItems(int page, int size, String sortBy, String sortDir) {
        return searchItems(null, null, null, null, null, null, null, null, null, null, page, size, sortBy, sortDir);
    }

    @Transactional(readOnly = true)
    public PageResponse<ItemDto> searchItems(String keyword,
                                             String itemName,
                                             String category,
                                             String location,
                                             LocalDate startDate,
                                             LocalDate endDate,
                                             String color,
                                             String brand,
                                             ItemType itemType,
                                             ItemStatus status,
                                             int page,
                                             int size,
                                             String sortBy,
                                             String sortDir) {
        Optional<User> currentUser = securityUtils.getCurrentUserOptional();
        boolean isPrivileged = currentUser.map(securityUtils::isAdminOrModerator).orElse(false);

        String resolvedSort = (sortBy != null && ALLOWED_SORT_FIELDS.contains(sortBy)) ? sortBy : "createdAt";
        Sort.Direction direction = "asc".equalsIgnoreCase(sortDir) ? Sort.Direction.ASC : Sort.Direction.DESC;
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50), Sort.by(direction, resolvedSort));

        Specification<Item> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (!isPrivileged) {
                predicates.add(cb.notEqual(root.get("moderationStatus"), ModerationStatus.REMOVED));
            }
            if (StringUtils.hasText(keyword)) {
                String pattern = "%" + keyword.trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("itemName")), pattern),
                        cb.like(cb.lower(root.get("description")), pattern),
                        cb.like(cb.lower(root.get("brand")), pattern),
                        cb.like(cb.lower(root.get("referenceId")), pattern),
                        cb.like(cb.lower(root.get("location")), pattern)
                ));
            }
            if (StringUtils.hasText(itemName)) {
                predicates.add(cb.like(cb.lower(root.get("itemName")), "%" + itemName.trim().toLowerCase() + "%"));
            }
            if (StringUtils.hasText(category)) {
                predicates.add(cb.equal(cb.lower(root.get("category")), category.trim().toLowerCase()));
            }
            if (StringUtils.hasText(location)) {
                predicates.add(cb.like(cb.lower(root.get("location")), "%" + location.trim().toLowerCase() + "%"));
            }
            if (startDate != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("eventDate"), startDate));
            }
            if (endDate != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("eventDate"), endDate));
            }
            if (StringUtils.hasText(color)) {
                predicates.add(cb.like(cb.lower(root.get("color")), "%" + color.trim().toLowerCase() + "%"));
            }
            if (StringUtils.hasText(brand)) {
                predicates.add(cb.like(cb.lower(root.get("brand")), "%" + brand.trim().toLowerCase() + "%"));
            }
            if (itemType != null) {
                predicates.add(cb.equal(root.get("itemType"), itemType));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Page<ItemDto> items = itemRepository.findAll(spec, pageable)
                .map(item -> ItemDto.from(item, canViewSensitive(item, currentUser.orElse(null))));
        return PageResponse.from(items);
    }

    @Transactional(readOnly = true)
    public ItemDto getItemById(Long id) {
        Item item = itemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Item not found with ID: " + id));
        User currentUser = securityUtils.getCurrentUserOptional().orElse(null);
        if (item.getModerationStatus() == ModerationStatus.REMOVED && !canViewSensitive(item, currentUser)) {
            throw new ResourceNotFoundException("Item not found with ID: " + id);
        }
        return ItemDto.from(item, canViewSensitive(item, currentUser));
    }

    @Transactional(readOnly = true)
    public ItemDto getItemByReferenceId(String referenceId) {
        Item item = itemRepository.findByReferenceId(referenceId.trim().toUpperCase())
                .orElseThrow(() -> new ResourceNotFoundException("Item not found with reference ID: " + referenceId));
        User currentUser = securityUtils.getCurrentUserOptional().orElse(null);
        return ItemDto.from(item, canViewSensitive(item, currentUser));
    }

    @Transactional(readOnly = true)
    public PageResponse<ItemDto> getMyReports(Long userId, int page, int size) {
        Page<ItemDto> items = itemRepository.findByReportedByIdOrderByCreatedAtDesc(
                        userId, PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50)))
                .map(item -> ItemDto.from(item, true));
        return PageResponse.from(items);
    }

    @Transactional
    public ItemDto updateItem(Long id, ItemRequest request, MultipartFile newImage, User actor) {
        Item item = itemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Item not found with ID: " + id));

        validateOwnershipOrAdmin(item, actor);

        item.setItemName(request.getItemName().trim());
        item.setCategory(request.getCategory().trim());
        item.setDescription(request.getDescription().trim());
        item.setColor(trimOrNull(request.getColor()));
        item.setBrand(trimOrNull(request.getBrand()));
        item.setLocation(request.getLocation().trim());
        item.setEventDate(request.getEventDate());
        item.setSensitiveDetails(trimOrNull(request.getSensitiveDetails()));
        item.setContactInfo(trimOrNull(request.getContactInfo()));
        item.setStorageLocation(trimOrNull(request.getStorageLocation()));

        if (newImage != null && !newImage.isEmpty()) {
            String previousImage = item.getImagePath();
            String storedFilename = fileStorageService.storeImage(newImage);
            item.setImagePath(storedFilename);
            if (previousImage != null && !previousImage.equals(storedFilename)) {
                fileStorageService.deleteFileQuietly(previousImage);
            }
        } else if (StringUtils.hasText(request.getImagePath())) {
            item.setImagePath(request.getImagePath().trim());
        }

        Item updated = itemRepository.save(item);
        auditLogService.log(actor, "ITEM_UPDATED", "Item", updated.getId(),
                "Updated report " + updated.getReferenceId());
        return ItemDto.from(updated, true);
    }

    @Transactional
    public void deleteItem(Long id, User actor) {
        Item item = itemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Item not found with ID: " + id));

        validateOwnershipOrAdmin(item, actor);

        if (actor.getRole() != Role.ADMIN &&
                (item.getStatus() == ItemStatus.CLAIM_APPROVED || item.getStatus() == ItemStatus.RECOVERED)) {
            throw new BadRequestException("Cannot withdraw an item with an approved claim or completed recovery");
        }

        String refId = item.getReferenceId();
        String imagePath = item.getImagePath();
        itemRepository.delete(item);
        fileStorageService.deleteFileQuietly(imagePath);

        auditLogService.log(actor, "ITEM_DELETED", "Item", id, "Withdrew/deleted item " + refId);
    }

    @Transactional(readOnly = true)
    public PageResponse<ItemDto> getModeratorQueue(int page, int size) {
        Page<ItemDto> queue = itemRepository.findByModerationStatusInOrderByCreatedAtDesc(
                        List.of(ModerationStatus.PENDING_REVIEW, ModerationStatus.FLAGGED),
                        PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50)))
                .map(item -> ItemDto.from(item, true));
        return PageResponse.from(queue);
    }

    @Transactional
    public ItemDto moderateItem(Long itemId, ModerationStatus status, ModerationActionRequest request, User moderator) {
        Item item = itemRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Item not found with ID: " + itemId));

        item.setModerationStatus(status);
        item.setModerationNotes(request != null ? trimOrNull(request.getNotes()) : null);
        Item saved = itemRepository.save(item);

        auditLogService.log(moderator, "ITEM_MODERATED_" + status.name(), "Item", saved.getId(),
                "Moderated item " + saved.getReferenceId() + " to " + status.name());

        if (status == ModerationStatus.FLAGGED || status == ModerationStatus.REMOVED) {
            notificationService.notifyUser(
                    saved.getReportedBy(),
                    "Report Moderation Update",
                    "Your report " + saved.getReferenceId() + " (" + saved.getItemName() + ") was marked "
                            + status.name() + (saved.getModerationNotes() != null ? ": " + saved.getModerationNotes() : "."),
                    "MODERATION_UPDATE",
                    saved.getReferenceId()
            );
        }

        return ItemDto.from(saved, true);
    }

    @Transactional
    public ItemDto removeItemImage(Long itemId, User moderator) {
        Item item = itemRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Item not found with ID: " + itemId));
        if (item.getImagePath() != null) {
            fileStorageService.deleteFileQuietly(item.getImagePath());
            item.setImagePath(null);
        }
        item.setModerationNotes("Image removed by moderator");
        Item saved = itemRepository.save(item);
        auditLogService.log(moderator, "ITEM_IMAGE_REMOVED", "Item", saved.getId(),
                "Removed image from item " + saved.getReferenceId());
        return ItemDto.from(saved, true);
    }

    private boolean canViewSensitive(Item item, User currentUser) {
        if (currentUser == null) {
            return false;
        }
        if (securityUtils.isAdminOrModerator(currentUser)) {
            return true;
        }
        return item.getReportedBy() != null && item.getReportedBy().getId().equals(currentUser.getId());
    }

    private void validateOwnershipOrAdmin(Item item, User actor) {
        boolean isOwner = item.getReportedBy() != null && item.getReportedBy().getId().equals(actor.getId());
        if (!isOwner && actor.getRole() != Role.ADMIN) {
            throw new ForbiddenException("You are not authorized to modify this item report");
        }
    }

    private String generateUniqueReferenceId(String prefix) {
        String candidate;
        do {
            candidate = ReferenceIdGenerator.generate(prefix);
        } while (itemRepository.existsByReferenceId(candidate));
        return candidate;
    }

    private String trimOrNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }
}
