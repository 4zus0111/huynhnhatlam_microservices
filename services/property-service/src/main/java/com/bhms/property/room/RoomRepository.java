package com.bhms.property.room;

import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoomRepository extends JpaRepository<Room, UUID> {

  Page<Room> findByPropertyId(UUID propertyId, Pageable pageable);

  Page<Room> findByPropertyIdAndStatus(UUID propertyId, RoomStatus status, Pageable pageable);
}
