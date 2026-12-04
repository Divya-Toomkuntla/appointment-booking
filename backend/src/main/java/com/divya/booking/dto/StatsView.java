package com.divya.booking.dto;

/** Numbers for the admin: today (not cancelled) and totals by status. */
public record StatsView(long today, long booked, long completed, long noShow, long cancelled) {
}
