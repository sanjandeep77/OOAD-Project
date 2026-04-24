package com.ooad.attendance.model;

import java.time.LocalDate;
import java.util.Objects;

public final class AttendanceEntry {
	private final LocalDate date;
	private final AttendanceStatus status;

	public AttendanceEntry(LocalDate date, AttendanceStatus status) {
		this.date = Objects.requireNonNull(date);
		this.status = Objects.requireNonNull(status);
	}

	public LocalDate getDate() {
		return date;
	}

	public AttendanceStatus getStatus() {
		return status;
	}
}
