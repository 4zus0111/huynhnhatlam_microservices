package com.bhms.rental.contract.dto;

import java.util.UUID;

public record RoomAvailabilityResponse(
    UUID roomId,
    String roomCode,
    String propertyName,
    String roomStatus,
    boolean available) {}
