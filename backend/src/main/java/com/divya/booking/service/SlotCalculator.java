package com.divya.booking.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * The slot rules, written as plain Java with no Spring or database,
 * so they are easy to read and to test.
 */
public final class SlotCalculator {

    /** How many days ahead a patient may book (today + 13 more days). */
    public static final int MAX_DAYS_AHEAD = 14;

    /** One time on the day, and whether a patient can still pick it. */
    public record Slot(LocalTime time, boolean available) {
    }

    private SlotCalculator() {
    }

    /** Every slot from start to end. Example: 09:00 to 11:00 with 30 minutes gives 09:00, 09:30, 10:00, 10:30. */
    public static List<LocalTime> allSlots(LocalTime start, LocalTime end, int minutes) {
        List<LocalTime> slots = new ArrayList<>();
        if (minutes <= 0) {
            return slots;
        }
        LocalTime t = start;
        while (true) {
            LocalTime slotEnd = t.plusMinutes(minutes);
            if (slotEnd.isBefore(t) || slotEnd.isAfter(end)) {   // passed midnight, or does not fit
                break;
            }
            slots.add(t);
            t = slotEnd;
        }
        return slots;
    }

    /** A slot can be booked only if it is in the future and within the booking window. */
    public static boolean isBookable(LocalDate date, LocalTime time, LocalDateTime now) {
        LocalDateTime slotStart = LocalDateTime.of(date, time);
        if (!slotStart.isAfter(now)) {
            return false;
        }
        return !date.isAfter(now.toLocalDate().plusDays(MAX_DAYS_AHEAD - 1L));
    }

    /** All slots of the day, each marked available or not (taken, or in the past). */
    public static List<Slot> slotsForDay(LocalTime start, LocalTime end, int minutes,
                                         LocalDate date, Set<LocalTime> taken, LocalDateTime now) {
        List<Slot> result = new ArrayList<>();
        for (LocalTime t : allSlots(start, end, minutes)) {
            boolean free = !taken.contains(t) && isBookable(date, t, now);
            result.add(new Slot(t, free));
        }
        return result;
    }
}
