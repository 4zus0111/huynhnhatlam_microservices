package com.bhms.rental.client.dto;

/** Compare-and-set request for property-service: change {@code from} to {@code to}. */
public record RoomStatusChange(String from, String to) {}
