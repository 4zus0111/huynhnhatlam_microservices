package com.bhms.property.room;

import com.bhms.common.web.audit.SoftDeletableEntity;
import com.bhms.property.amenity.Amenity;
import com.bhms.property.property.Property;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

/** A rentable room. Soft-deleted; never exposed through the API directly. */
@Entity
@Table(name = "rooms")
@SQLDelete(sql = "UPDATE rooms SET deleted_at = now() WHERE id = ? AND version = ?")
@SQLRestriction("deleted_at IS NULL")
@Getter
@Setter
public class Room extends SoftDeletableEntity {

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "property_id", nullable = false, updatable = false)
  private Property property;

  @Column(nullable = false, length = 20)
  private String code;

  private Integer floor;

  @Column(name = "area_m2", precision = 6, scale = 2)
  private BigDecimal areaM2;

  @Column(name = "base_price", nullable = false, precision = 15, scale = 0)
  private BigDecimal basePrice;

  @Column(name = "deposit_default", precision = 15, scale = 0)
  private BigDecimal depositDefault;

  @Column(name = "max_occupants", nullable = false)
  private int maxOccupants;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 20)
  private RoomStatus status = RoomStatus.AVAILABLE;

  private String description;

  @ManyToMany
  @JoinTable(
      name = "room_amenities",
      joinColumns = @JoinColumn(name = "room_id"),
      inverseJoinColumns = @JoinColumn(name = "amenity_id"))
  @BatchSize(size = 50)
  private Set<Amenity> amenities = new HashSet<>();

  @Version private long version;
}
