package com.csc340.glowup.mvc;

import com.csc340.glowup.dto.ProviderScheduleResponse;
import com.csc340.glowup.service.BadRequestException;
import com.csc340.glowup.service.ProviderScheduleService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;


// Small pieces of code shared by the booking and reschedule pages, so they are written once.
final class BookingFormSupport {
    
    private BookingFormSupport() {
        // Private constructor to prevent instantiation
    }

    // turns the date and time typed on the form into one LocalDateTime object
    static LocalDateTime parseStart(String date, String startTime) {
        if (date == null || date.isBlank() || startTime == null || startTime.isBlank()) {
            throw new BadRequestException("Please choose a date and a start time.");
        }
        try {
            return LocalDateTime.of(LocalDate.parse(date), LocalTime.parse(startTime));
        } catch (DateTimeParseException e) {
            throw new BadRequestException("Please choose a date and a start time.");
        }
    }

    // one row per open day, for example: Monday 4:00 PM to 8:00 PM
    static List<Map<String, String>> openingHours(ProviderScheduleService scheduleService, Long providerId) {
        DateTimeFormatter format = DateTimeFormatter.ofPattern("h:mm a", Locale.US);
        List<Map<String, String>> rows = new ArrayList<>();
        for (ProviderScheduleResponse hours : scheduleService.list(providerId, true)) {
            String day = hours.weekday().name();
            Map<String, String> row = new LinkedHashMap<>();
            row.put("day", day.charAt(0) + day.substring(1).toLowerCase());
            row.put("time", hours.openTime().format(format) + " to " + hours.closeTime().format(format));
            rows.add(row);
        }
        return rows;
    }
}
