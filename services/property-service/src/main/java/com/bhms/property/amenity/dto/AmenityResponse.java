package com.bhms.property.amenity.dto;

import com.bhms.property.amenity.Amenity;
import java.util.UUID;

public record AmenityResponse(UUID id, String name) {

  public static AmenityResponse from(Amenity amenity) {
    return new AmenityResponse(amenity.getId(), amenity.getName());
  }
}
