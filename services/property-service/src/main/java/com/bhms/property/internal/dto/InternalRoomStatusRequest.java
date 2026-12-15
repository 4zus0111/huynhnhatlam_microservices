package com.bhms.property.internal.dto;

import com.bhms.property.room.RoomStatus;
import jakarta.validation.constraints.NotNull;

/** Compare-and-set: the change applies only if the room is currently in {@code from}. */
public record InternalRoomStatusRequest(@NotNull RoomStatus from, @NotNull RoomStatus to) {}
