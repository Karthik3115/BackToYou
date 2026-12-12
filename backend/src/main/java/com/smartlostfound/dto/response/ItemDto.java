package com.smartlostfound.dto.response;

import com.smartlostfound.entity.Item;
import com.smartlostfound.entity.ItemStatus;
import com.smartlostfound.entity.ItemType;
import com.smartlostfound.entity.ModerationStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class ItemDto {
    private Long id;
    private String referenceId;
    private String itemName;
    private String category;
    private String description;
    private ItemType itemType;
    private String color;
    private String brand;
    private String location;
    private LocalDate eventDate;
    private String imagePath;
    private String sensitiveDetails;
    private String contactInfo;
    private String storageLocation;
    private ItemStatus status;
    private ModerationStatus moderationStatus;
    private String moderationNotes;
    private Long reportedById;
    private String reportedByName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static ItemDto from(Item item, boolean includeSensitive) {
        ItemDto dto = new ItemDto();
        dto.setId(item.getId());
        dto.setReferenceId(item.getReferenceId());
        dto.setItemName(item.getItemName());
        dto.setCategory(item.getCategory());
        dto.setDescription(item.getDescription());
        dto.setItemType(item.getItemType());
        dto.setColor(item.getColor());
        dto.setBrand(item.getBrand());
        dto.setLocation(item.getLocation());
        dto.setEventDate(item.getEventDate());
        dto.setImagePath(item.getImagePath());
        dto.setStatus(item.getStatus());
        dto.setModerationStatus(item.getModerationStatus());
        dto.setModerationNotes(includeSensitive ? item.getModerationNotes() : null);
        if (includeSensitive) {
            dto.setSensitiveDetails(item.getSensitiveDetails());
            dto.setContactInfo(item.getContactInfo());
            dto.setStorageLocation(item.getStorageLocation());
        }
        if (item.getReportedBy() != null) {
            dto.setReportedById(item.getReportedBy().getId());
            dto.setReportedByName(item.getReportedBy().getFullName());
        }
        dto.setCreatedAt(item.getCreatedAt());
        dto.setUpdatedAt(item.getUpdatedAt());
        return dto;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getReferenceId() {
        return referenceId;
    }

    public void setReferenceId(String referenceId) {
        this.referenceId = referenceId;
    }

    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public ItemType getItemType() {
        return itemType;
    }

    public void setItemType(ItemType itemType) {
        this.itemType = itemType;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public LocalDate getEventDate() {
        return eventDate;
    }

    public void setEventDate(LocalDate eventDate) {
        this.eventDate = eventDate;
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    public String getSensitiveDetails() {
        return sensitiveDetails;
    }

    public void setSensitiveDetails(String sensitiveDetails) {
        this.sensitiveDetails = sensitiveDetails;
    }

    public String getContactInfo() {
        return contactInfo;
    }

    public void setContactInfo(String contactInfo) {
        this.contactInfo = contactInfo;
    }

    public String getStorageLocation() {
        return storageLocation;
    }

    public void setStorageLocation(String storageLocation) {
        this.storageLocation = storageLocation;
    }

    public ItemStatus getStatus() {
        return status;
    }

    public void setStatus(ItemStatus status) {
        this.status = status;
    }

    public ModerationStatus getModerationStatus() {
        return moderationStatus;
    }

    public void setModerationStatus(ModerationStatus moderationStatus) {
        this.moderationStatus = moderationStatus;
    }

    public String getModerationNotes() {
        return moderationNotes;
    }

    public void setModerationNotes(String moderationNotes) {
        this.moderationNotes = moderationNotes;
    }

    public Long getReportedById() {
        return reportedById;
    }

    public void setReportedById(Long reportedById) {
        this.reportedById = reportedById;
    }

    public String getReportedByName() {
        return reportedByName;
    }

    public void setReportedByName(String reportedByName) {
        this.reportedByName = reportedByName;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
