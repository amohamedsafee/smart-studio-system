package com.smartstudio.modules.bookings.dto;

import com.smartstudio.modules.bookings.BookingStatus;
import jakarta.validation.constraints.NotNull;

public record BookingStatusRequest(@NotNull BookingStatus status) {
}
