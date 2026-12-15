package com.bhms.property.room;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface RoomRepository extends JpaRepository<Room, UUID>, JpaSpecificationExecutor<Room> {

  List<Room> findAllByPropertyId(UUID propertyId);

  boolean existsByAmenitiesId(UUID amenityId);

  boolean existsByPropertyIdAndStatus(UUID propertyId, RoomStatus status);

  boolean existsByPropertyIdAndCode(UUID propertyId, String code);

  boolean existsByPropertyIdAndCodeAndIdNot(UUID propertyId, String code, UUID id);
}
