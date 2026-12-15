package com.bhms.property.amenity;

import com.bhms.common.web.audit.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/** Master-list amenity (air-conditioner, water heater, ...). */
@Entity
@Table(name = "amenities")
@Getter
@Setter
public class Amenity extends BaseEntity {

  @Column(nullable = false, length = 100, unique = true)
  private String name;
}
