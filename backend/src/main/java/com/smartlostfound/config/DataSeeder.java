package com.smartlostfound.config;

import com.smartlostfound.entity.*;
import com.smartlostfound.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final boolean seedEnabled;
    private final UserRepository userRepository;
    private final ItemRepository itemRepository;
    private final ClaimRepository claimRepository;
    private final NotificationRepository notificationRepository;
    private final RecoveryRepository recoveryRepository;
    private final AuditLogRepository auditLogRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(
            @Value("${app.seed.enabled:true}") boolean seedEnabled,
            UserRepository userRepository,
            ItemRepository itemRepository,
            ClaimRepository claimRepository,
            NotificationRepository notificationRepository,
            RecoveryRepository recoveryRepository,
            AuditLogRepository auditLogRepository,
            PasswordEncoder passwordEncoder) {
        this.seedEnabled = seedEnabled;
        this.userRepository = userRepository;
        this.itemRepository = itemRepository;
        this.claimRepository = claimRepository;
        this.notificationRepository = notificationRepository;
        this.recoveryRepository = recoveryRepository;
        this.auditLogRepository = auditLogRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (!seedEnabled || userRepository.count() > 0) {
            return;
        }

        log.info("Seeding development sample data for Smart Lost & Found Management System...");
        String encodedPass = passwordEncoder.encode("Password@123");

        User admin = createUser("System Administrator", "admin@smartlostfound.edu", encodedPass,
                "+1-555-0100", "Campus Administration", Role.ADMIN);
        User moderator = createUser("Campus Moderator", "moderator@smartlostfound.edu", encodedPass,
                "+1-555-0101", "Campus Security Office", Role.MODERATOR);
        User student1 = createUser("Aarav Sharma", "student@smartlostfound.edu", encodedPass,
                "+1-555-0102", "Computer Science", Role.USER);
        User student2 = createUser("Maya Patel", "maya@smartlostfound.edu", encodedPass,
                "+1-555-0103", "Electrical Engineering", Role.USER);

        userRepository.saveAll(List.of(admin, moderator, student1, student2));

        Item lostLaptop = createItem("LST-2026-1001", "MacBook Pro 14-inch", "Electronics",
                "Space Gray MacBook Pro left inside a black padded sleeve after evening lab session.",
                ItemType.LOST, "Space Gray", "Apple", "Engineering Block B - Room 204",
                LocalDate.now().minusDays(4), "Serial ends with 9X4K; small sticker on bottom case.",
                "aarav.sharma@campus.edu", null, ItemStatus.LOST, ModerationStatus.VERIFIED, student1);

        Item lostIdCard = createItem("LST-2026-1002", "Student ID & Access Card", "Documents",
                "University smart ID badge in a transparent lanyard holder.",
                ItemType.LOST, "Blue", "Campus ID", "Central Library - 2nd Floor",
                LocalDate.now().minusDays(2), "ID #CS2024-882; library barcode sticker on back.",
                "+1-555-0102", null, ItemStatus.LOST, ModerationStatus.PENDING_REVIEW, student1);

        Item foundHeadphones = createItem("FND-2026-2001", "Sony WH-1000XM5 Headphones", "Electronics",
                "Matte black wireless noise-canceling headphones found inside a gray fabric carrying case.",
                ItemType.FOUND, "Black", "Sony", "Student Union Cafeteria",
                LocalDate.now().minusDays(3), "Custom braided USB-C cable inside pocket; minor scratch on left earcup.",
                "security-desk@campus.edu", "Security Desk Locker A-14", ItemStatus.CLAIM_PENDING, ModerationStatus.VERIFIED, student2);

        Item foundBottle = createItem("FND-2026-2002", "Hydro Flask Insulated Bottle", "Accessories",
                "32oz stainless steel insulated water bottle left near the tennis courts bench.",
                ItemType.FOUND, "Navy Blue", "Hydro Flask", "Sports Complex - Court 2",
                LocalDate.now().minusDays(1), "Small dent near the base; black carabiner clip attached.",
                "sports-office@campus.edu", "Sports Complex Front Desk", ItemStatus.FOUND, ModerationStatus.VERIFIED, moderator);

        Item foundBackpack = createItem("FND-2026-2003", "North Face Borealis Backpack", "Bags",
                "Dark navy backpack containing notebooks and a scientific calculator.",
                ItemType.FOUND, "Navy", "The North Face", "Main Auditorium Lobby",
                LocalDate.now().minusDays(10), "Casio fx-991EX calculator inside front mesh pocket.",
                "admin-desk@campus.edu", "Admin Building Room 102", ItemStatus.RECOVERED, ModerationStatus.VERIFIED, moderator);

        Item lostWallet = createItem("LST-2026-1003", "Leather Bifold Wallet", "Personal Items",
                "Brown leather wallet misplaced near the parking shuttle stop.",
                ItemType.LOST, "Brown", "Fossil", "North Gate Shuttle Stop",
                LocalDate.now().minusDays(6), "Contains metro card and gym membership card.",
                "+1-555-0103", null, ItemStatus.LOST, ModerationStatus.VERIFIED, student2);

        itemRepository.saveAll(List.of(lostLaptop, lostIdCard, foundHeadphones, foundBottle, foundBackpack, lostWallet));

        Claim pendingClaim = new Claim();
        pendingClaim.setClaimReferenceId("CLM-2026-3001");
        pendingClaim.setItem(foundHeadphones);
        pendingClaim.setClaimant(student1);
        pendingClaim.setOwnershipReason("I left my headphones at the Student Union table right after lunch on Tuesday.");
        pendingClaim.setApproximatePurchaseDate(LocalDate.now().minusMonths(7));
        pendingClaim.setIdentifyingDetails("Inside the gray pouch there is a braided USB-C cable and a small scuff on the left cup.");
        pendingClaim.setContactDetails("+1-555-0102");
        pendingClaim.setStatus(ClaimStatus.FORWARDED);
        pendingClaim.setForwardedBy(moderator);
        pendingClaim.setModeratorRemarks("Identifying details match the private item log. Forwarded to admin for approval.");

        Claim approvedClaim = new Claim();
        approvedClaim.setClaimReferenceId("CLM-2026-3002");
        approvedClaim.setItem(foundBackpack);
        approvedClaim.setClaimant(student1);
        approvedClaim.setOwnershipReason("Lost my backpack after the Tuesday guest lecture in the main auditorium.");
        approvedClaim.setApproximatePurchaseDate(LocalDate.now().minusYears(1));
        approvedClaim.setIdentifyingDetails("Has a Casio fx-991EX calculator in the front pocket.");
        approvedClaim.setContactDetails("+1-555-0102");
        approvedClaim.setStatus(ClaimStatus.APPROVED);
        approvedClaim.setReviewedBy(admin);
        approvedClaim.setReviewRemarks("Verified student ID and matching calculator model.");
        approvedClaim.setReviewedAt(LocalDateTime.now().minusDays(5));

        claimRepository.saveAll(List.of(pendingClaim, approvedClaim));

        Recovery recovery = new Recovery();
        recovery.setItem(foundBackpack);
        recovery.setClaimant(student1);
        recovery.setHandedOverBy(admin);
        recovery.setRecoveryDate(LocalDateTime.now().minusDays(4));
        recovery.setRecoveryStatus(RecoveryStatus.CONFIRMED_BY_OWNER);
        recovery.setOwnerConfirmed(true);
        recovery.setOwnerConfirmedAt(LocalDateTime.now().minusDays(4));
        recovery.setConfirmationDetails("Collected backpack from Admin Room 102 with valid student ID.");
        recoveryRepository.save(recovery);

        Notification n1 = new Notification();
        n1.setUser(student1);
        n1.setTitle("Claim Forwarded for Verification");
        n1.setMessage("Your claim CLM-2026-3001 for Sony WH-1000XM5 Headphones has been forwarded to an administrator.");
        n1.setType("CLAIM_SUBMITTED");
        n1.setReferenceId("CLM-2026-3001");
        n1.setRead(false);

        Notification n2 = new Notification();
        n2.setUser(student1);
        n2.setTitle("Item Marked as Recovered");
        n2.setMessage("Your backpack (FND-2026-2003) handover was verified and marked as recovered.");
        n2.setType("ITEM_RECOVERED");
        n2.setReferenceId("FND-2026-2003");
        n2.setRead(true);

        notificationRepository.saveAll(List.of(n1, n2));

        AuditLog log1 = new AuditLog();
        log1.setPerformedBy(admin);
        log1.setPerformedByEmail(admin.getEmail());
        log1.setAction("CLAIM_APPROVED");
        log1.setEntityType("Claim");
        log1.setEntityId(approvedClaim.getId());
        log1.setDetails("Approved claim CLM-2026-3002 for item FND-2026-2003");

        AuditLog log2 = new AuditLog();
        log2.setPerformedBy(student1);
        log2.setPerformedByEmail(student1.getEmail());
        log2.setAction("CLAIM_SUBMITTED");
        log2.setEntityType("Claim");
        log2.setEntityId(pendingClaim.getId());
        log2.setDetails("Submitted claim CLM-2026-3001 for item FND-2026-2001");

        auditLogRepository.saveAll(List.of(log1, log2));
        log.info("Development seed data initialized successfully.");
    }

    private User createUser(String fullName, String email, String encodedPassword,
                            String phone, String department, Role role) {
        User user = new User();
        user.setFullName(fullName);
        user.setEmail(email);
        user.setPassword(encodedPassword);
        user.setPhone(phone);
        user.setDepartment(department);
        user.setRole(role);
        user.setActive(true);
        return user;
    }

    private Item createItem(String refId, String name, String category, String description,
                            ItemType type, String color, String brand, String location,
                            LocalDate eventDate, String sensitiveDetails, String contactInfo,
                            String storageLocation, ItemStatus status,
                            ModerationStatus moderationStatus, User reporter) {
        Item item = new Item();
        item.setReferenceId(refId);
        item.setItemName(name);
        item.setCategory(category);
        item.setDescription(description);
        item.setItemType(type);
        item.setColor(color);
        item.setBrand(brand);
        item.setLocation(location);
        item.setEventDate(eventDate);
        item.setSensitiveDetails(sensitiveDetails);
        item.setContactInfo(contactInfo);
        item.setStorageLocation(storageLocation);
        item.setStatus(status);
        item.setModerationStatus(moderationStatus);
        item.setReportedBy(reporter);
        return item;
    }
}
