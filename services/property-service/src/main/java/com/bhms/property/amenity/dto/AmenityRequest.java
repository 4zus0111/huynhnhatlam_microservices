package com.bhms.property.amenity.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Used for both create and update: an amenity only has a name. */
public record AmenityRequest(@NotBlank @Size(max = 100) String name) {}
