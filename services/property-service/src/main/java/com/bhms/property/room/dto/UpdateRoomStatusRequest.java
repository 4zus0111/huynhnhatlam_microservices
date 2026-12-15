package com.bhms.property.room.dto;

import com.bhms.property.room.RoomStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateRoomStatusRequest(@NotNull RoomStatus status) {}
