package com.smartlostfound.repository;

import com.smartlostfound.entity.Item;
import com.smartlostfound.entity.ItemStatus;
import com.smartlostfound.entity.ItemType;
import com.smartlostfound.entity.ModerationStatus;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public final class ItemSpecification {

    private ItemSpecification() {
    }

    public static Specification<Item> buildSearchSpec(
            String query,
            String category,
            String location,
            LocalDate startDate,
            LocalDate endDate,
            String color,
            String brand,
            ItemType itemType,
            ItemStatus status,
            boolean includeRemoved) {

        return (root, cq, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (!includeRemoved) {
                predicates.add(cb.notEqual(root.get("moderationStatus"), ModerationStatus.REMOVED));
            }

            if (StringUtils.hasText(query)) {
                String like = "%" + query.trim().toLowerCase() + "%";
                Predicate nameLike = cb.like(cb.lower(root.get("itemName")), like);
                Predicate descLike = cb.like(cb.lower(root.get("description")), like);
                Predicate refLike = cb.like(cb.lower(root.get("referenceId")), like);
                predicates.add(cb.or(nameLike, descLike, refLike));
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
    }
}
