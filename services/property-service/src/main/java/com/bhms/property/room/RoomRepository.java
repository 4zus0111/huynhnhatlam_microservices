package com.bhms.property.room;

import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoomRepository extends JpaRepository<Room, UUID> {

  List<Room> findAllByPropertyId(UUID propertyId);

  boolean existsByPropertyIdAndStatus(UUID propertyId, RoomStatus status);

  Page<Room> findByPropertyId(UUID propertyId, Pageable pageable);

  Page<Room> findByPropertyIdAndStatus(UUID propertyId, RoomStatus status, Pageable pageable);
}
