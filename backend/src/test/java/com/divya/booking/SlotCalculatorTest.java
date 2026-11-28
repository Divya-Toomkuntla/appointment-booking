package com.divya.booking;

import com.divya.booking.service.SlotCalculator;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SlotCalculatorTest {

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 1, 10, 0);

    @Test
    void makesSlotsFromWorkingHours() {
        List<LocalTime> slots = SlotCalculator.allSlots(LocalTime.of(9, 0), LocalTime.of(11, 0), 30);
        assertEquals(List.of(LocalTime.of(9, 0), LocalTime.of(9, 30), LocalTime.of(10, 0), LocalTime.of(10, 30)), slots);
    }

    @Test
    void lastSlotMustFitBeforeClosing() {
        // 09:00 to 10:00 with 25 minute slots: only 09:00 and 09:25 fit
        assertEquals(2, SlotCalculator.allSlots(LocalTime.of(9, 0), LocalTime.of(10, 0), 25).size());
    }

    @Test
    void noSlotsForZeroLength() {
        assertTrue(SlotCalculator.allSlots(LocalTime.of(9, 0), LocalTime.of(10, 0), 0).isEmpty());
    }

    @Test
    void pastSlotsCannotBeBooked() {
        LocalDate today = NOW.toLocalDate();
        assertFalse(SlotCalculator.isBookable(today, LocalTime.of(9, 0), NOW));
        assertFalse(SlotCalculator.isBookable(today, LocalTime.of(10, 0), NOW));
        assertTrue(SlotCalculator.isBookable(today, LocalTime.of(10, 30), NOW));
    }

    @Test
    void bookingWindowIsFourteenDays() {
        LocalDate today = NOW.toLocalDate();
        assertTrue(SlotCalculator.isBookable(today.plusDays(13), LocalTime.of(9, 0), NOW));
        assertFalse(SlotCalculator.isBookable(today.plusDays(14), LocalTime.of(9, 0), NOW));
    }

    @Test
    void takenAndPastSlotsAreNotAvailable() {
        LocalDate today = NOW.toLocalDate();
        List<SlotCalculator.Slot> slots = SlotCalculator.slotsForDay(
                LocalTime.of(9, 0), LocalTime.of(12, 0), 30, today, Set.of(LocalTime.of(11, 0)), NOW);
        // 09:00 09:30 10:00 are past or now, 10:30 free, 11:00 taken, 11:30 free
        assertEquals(List.of(false, false, false, true, false, true),
                slots.stream().map(SlotCalculator.Slot::available).toList());
    }
}
