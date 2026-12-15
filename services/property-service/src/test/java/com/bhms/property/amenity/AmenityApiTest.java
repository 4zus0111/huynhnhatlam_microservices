package com.bhms.property.amenity;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.bhms.property.IntegrationTest;
import com.bhms.property.room.RoomStatus;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;

class AmenityApiTest extends IntegrationTest {

  @Autowired private AmenityRepository amenityRepository;

  private Amenity saveAmenity(String name) {
    Amenity amenity = new Amenity();
    amenity.setName(name);
    return amenityRepository.save(amenity);
  }

  @Test
  void create_validName_returns201() throws Exception {
    mockMvc
        .perform(
            asAdmin(post("/api/v1/amenities"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Dieu hoa\"}"))
        .andExpect(status().isCreated())
        .andExpect(header().exists("Location"))
        .andExpect(jsonPath("$.data.name").value("Dieu hoa"));
  }

  @Test
  void create_duplicateNameIgnoringCase_returns409() throws Exception {
    saveAmenity("Dieu hoa");

    mockMvc
        .perform(
            asAdmin(post("/api/v1/amenities"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"DIEU HOA\"}"))
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.error.code").value("AMENITY_NAME_DUPLICATED"));
  }

  @Test
  void create_blankName_returns400() throws Exception {
    mockMvc
        .perform(
            asAdmin(post("/api/v1/amenities"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\" \"}"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.error.code").value("VALIDATION_ERROR"));
  }

  @Test
  void list_returnsAmenitiesSortedByName() throws Exception {
    saveAmenity("Tu lanh");
    saveAmenity("Dieu hoa");

    mockMvc
        .perform(asAdmin(get("/api/v1/amenities")))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.length()").value(2))
        .andExpect(jsonPath("$.data[0].name").value("Dieu hoa"));
  }

  @Test
  void update_newName_returns200() throws Exception {
    Amenity amenity = saveAmenity("Dieu hoa");

    mockMvc
        .perform(
            asAdmin(patch("/api/v1/amenities/" + amenity.getId()))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"May lanh\"}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.name").value("May lanh"));
  }

  @Test
  void delete_unusedAmenity_returns204() throws Exception {
    Amenity amenity = saveAmenity("Dieu hoa");

    mockMvc
        .perform(asAdmin(delete("/api/v1/amenities/" + amenity.getId())))
        .andExpect(status().isNoContent());
    mockMvc
        .perform(asAdmin(get("/api/v1/amenities/" + amenity.getId())))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.error.code").value("AMENITY_NOT_FOUND"));
  }

  @Test
  void delete_amenityUsedByRoom_returns409() throws Exception {
    Amenity amenity = saveAmenity("Dieu hoa");
    var room = saveRoom(saveProperty("NT01"), "P101", RoomStatus.AVAILABLE);

    mockMvc
        .perform(
            asAdmin(patch("/api/v1/rooms/" + room.getId()))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"amenityIds\":[\"" + amenity.getId() + "\"]}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.amenities[0].name").value("Dieu hoa"));

    mockMvc
        .perform(asAdmin(delete("/api/v1/amenities/" + amenity.getId())))
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.error.code").value("AMENITY_IN_USE"));
  }

  @Test
  void createRoom_withAmenityIds_returnsAmenities() throws Exception {
    Amenity amenity = saveAmenity("Tu lanh");
    var property = saveProperty("NT01");

    mockMvc
        .perform(
            asAdmin(post("/api/v1/properties/" + property.getId() + "/rooms"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    "{\"code\":\"P101\",\"basePrice\":1800000,\"maxOccupants\":2,\"amenityIds\":[\""
                        + amenity.getId()
                        + "\"]}"))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.data.amenities[0].name").value("Tu lanh"));
  }

  @Test
  void createRoom_unknownAmenityId_returns404() throws Exception {
    var property = saveProperty("NT01");

    mockMvc
        .perform(
            asAdmin(post("/api/v1/properties/" + property.getId() + "/rooms"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    "{\"code\":\"P101\",\"basePrice\":1800000,\"maxOccupants\":2,\"amenityIds\":[\""
                        + UUID.randomUUID()
                        + "\"]}"))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.error.code").value("AMENITY_NOT_FOUND"));
  }
}
