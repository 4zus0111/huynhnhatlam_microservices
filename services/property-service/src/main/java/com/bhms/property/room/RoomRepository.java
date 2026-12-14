package com.bhms.property.room;

import static com.bhms.property.property.PropertyRepository.NT01_ID;
import static com.bhms.property.property.PropertyRepository.NT02_ID;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;

/** In-memory sample data (fixed ids so demo URLs stay stable). */
@Repository
public class RoomRepository {

  public static final UUID NT01_P101_ID = UUID.fromString("aaaaaaa1-0000-0000-0000-000000000101");
  public static final UUID NT01_P102_ID = UUID.fromString("aaaaaaa1-0000-0000-0000-000000000102");
  public static final UUID NT01_P201_ID = UUID.fromString("aaaaaaa1-0000-0000-0000-000000000201");
  public static final UUID NT02_P101_ID = UUID.fromString("bbbbbbb2-0000-0000-0000-000000000101");

  private final List<Room> rooms =
      List.of(
          room(NT01_P101_ID, NT01_ID, "P101", 1, "20", "1800000", 2, RoomStatus.AVAILABLE),
          room(NT01_P102_ID, NT01_ID, "P102", 1, "22", "2000000", 3, RoomStatus.OCCUPIED),
          room(NT01_P201_ID, NT01_ID, "P201", 2, "25", "2300000", 3, RoomStatus.MAINTENANCE),
          room(NT02_P101_ID, NT02_ID, "P101", 1, "18", "1700000", 2, RoomStatus.AVAILABLE));

  public List<Room> findByPropertyId(UUID propertyId) {
    return rooms.stream().filter(r -> r.propertyId().equals(propertyId)).toList();
  }

  public Optional<Room> findById(UUID id) {
    return rooms.stream().filter(r -> r.id().equals(id)).findFirst();
  }

  private static Room room(
      UUID id,
      UUID propertyId,
      String code,
      int floor,
      String area,
      String price,
      int maxOccupants,
      RoomStatus status) {
    return new Room(
        id, propertyId, code, floor, new BigDecimal(area), new BigDecimal(price), maxOccupants, status);
  }
}
