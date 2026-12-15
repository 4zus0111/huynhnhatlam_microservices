package com.bhms.property.amenity;

import com.bhms.common.web.exception.BusinessException;
import com.bhms.property.amenity.dto.AmenityRequest;
import com.bhms.property.amenity.dto.AmenityResponse;
import com.bhms.property.exception.PropertyErrorCode;
import com.bhms.property.room.RoomRepository;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AmenityService {

  private final AmenityRepository repository;
  private final RoomRepository roomRepository;

  public List<AmenityResponse> list() {
    return repository.findAll(Sort.by("name")).stream().map(AmenityResponse::from).toList();
  }

  public AmenityResponse get(UUID id) {
    return AmenityResponse.from(getEntity(id));
  }

  @Transactional
  public AmenityResponse create(AmenityRequest request) {
    String name = request.name().trim();
    if (repository.existsByNameIgnoreCase(name)) {
      throw new BusinessException(PropertyErrorCode.AMENITY_NAME_DUPLICATED);
    }
    Amenity amenity = new Amenity();
    amenity.setName(name);
    return AmenityResponse.from(repository.save(amenity));
  }

  @Transactional
  public AmenityResponse update(UUID id, AmenityRequest request) {
    Amenity amenity = getEntity(id);
    String name = request.name().trim();
    if (repository.existsByNameIgnoreCaseAndIdNot(name, id)) {
      throw new BusinessException(PropertyErrorCode.AMENITY_NAME_DUPLICATED);
    }
    amenity.setName(name);
    return AmenityResponse.from(amenity);
  }

  @Transactional
  public void delete(UUID id) {
    Amenity amenity = getEntity(id);
    if (roomRepository.existsByAmenitiesId(id)) {
      throw new BusinessException(PropertyErrorCode.AMENITY_IN_USE);
    }
    repository.delete(amenity);
  }

  /** Resolves ids to amenities; any unknown id fails the whole request. */
  public Set<Amenity> getAllByIds(Set<UUID> ids) {
    List<Amenity> found = repository.findAllById(ids);
    if (found.size() != ids.size()) {
      throw new BusinessException(PropertyErrorCode.AMENITY_NOT_FOUND);
    }
    return new HashSet<>(found);
  }

  private Amenity getEntity(UUID id) {
    return repository
        .findById(id)
        .orElseThrow(() -> new BusinessException(PropertyErrorCode.AMENITY_NOT_FOUND));
  }
}
