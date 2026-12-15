package com.bhms.property.room;

import jakarta.persistence.criteria.Predicate;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.domain.Specification;

/** Optional filters for the room list; every filter that is null is ignored. */
final class RoomSpecifications {

  private RoomSpecifications() {}

  static Specification<Room> filter(
      UUID propertyId,
      RoomStatus status,
      String q,
      BigDecimal minPrice,
      BigDecimal maxPrice,
      Integer floor) {
    return (root, query, cb) -> {
      List<Predicate> predicates = new ArrayList<>();
      predicates.add(cb.equal(root.get("property").get("id"), propertyId));
      if (status != null) {
        predicates.add(cb.equal(root.get("status"), status));
      }
      if (q != null && !q.isBlank()) {
        String pattern = "%" + escapeLike(q.trim().toLowerCase()) + "%";
        predicates.add(cb.like(cb.lower(root.get("code")), pattern, '\\'));
      }
      if (minPrice != null) {
        predicates.add(cb.greaterThanOrEqualTo(root.get("basePrice"), minPrice));
      }
      if (maxPrice != null) {
        predicates.add(cb.lessThanOrEqualTo(root.get("basePrice"), maxPrice));
      }
      if (floor != null) {
        predicates.add(cb.equal(root.get("floor"), floor));
      }
      return cb.and(predicates.toArray(Predicate[]::new));
    };
  }

  private static String escapeLike(String value) {
    return value.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
  }
}
