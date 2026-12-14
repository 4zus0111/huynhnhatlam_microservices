package com.bhms.common.web.audit;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import java.time.Instant;

/**
 * Adds {@code deleted_at}. Concrete entities declare {@code @SQLDelete} and
 * {@code @SQLRestriction("deleted_at IS NULL")} because both reference the table name.
 */
@MappedSuperclass
public abstract class SoftDeletableEntity extends BaseEntity {

  @Column(name = "deleted_at")
  private Instant deletedAt;

  public Instant getDeletedAt() {
    return deletedAt;
  }
}
