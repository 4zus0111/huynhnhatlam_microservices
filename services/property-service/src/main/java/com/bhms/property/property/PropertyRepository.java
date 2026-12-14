package com.bhms.property.property;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;

/** In-memory sample data (fixed ids so demo URLs stay stable). */
@Repository
public class PropertyRepository {

  public static final UUID NT01_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");
  public static final UUID NT02_ID = UUID.fromString("22222222-2222-2222-2222-222222222222");

  private final List<Property> properties =
      List.of(
          new Property(
              NT01_ID,
              "NT01",
              "Nha tro Hoa Mai",
              "12 Nguyen Van Cu, Ninh Kieu, Can Tho",
              BigDecimal.valueOf(3500),
              BigDecimal.valueOf(15000)),
          new Property(
              NT02_ID,
              "NT02",
              "Nha tro Binh Minh",
              "45 Hung Vuong, Ninh Kieu, Can Tho",
              BigDecimal.valueOf(3800),
              BigDecimal.valueOf(18000)));

  public List<Property> findAll() {
    return properties;
  }

  public Optional<Property> findById(UUID id) {
    return properties.stream().filter(p -> p.id().equals(id)).findFirst();
  }
}
