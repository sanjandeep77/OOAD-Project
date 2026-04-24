package com.ooad.attendance.model;

import com.ooad.attendance.patterns.strategy.AttendanceCalculatorStrategy;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * GRASP Information Expert: owns the entries and provides useful calculations.
 */
public final class AttendanceRecord {
	private final String studentId;
	private final List<AttendanceEntry> entries;

	public AttendanceRecord(String studentId) {
		this.studentId = Objects.requireNonNull(studentId);
		this.entries = new ArrayList<>();
	}

	public String getStudentId() {
		return studentId;
	}

	public List<AttendanceEntry> getEntries() {
		return Collections.unmodifiableList(entries);
	}

	public Optional<AttendanceEntry> findByDate(java.time.LocalDate date) {
		return entries.stream().filter(e -> e.getDate().equals(date)).findFirst();
	}

	public AttendanceEntry addOrReplace(AttendanceEntry entry) {
		Objects.requireNonNull(entry);
		entries.removeIf(e -> e.getDate().equals(entry.getDate()));
		entries.add(entry);
		entries.sort(Comparator.comparing(AttendanceEntry::getDate));
		return entry;
	}

	public double percentage(AttendanceCalculatorStrategy calculatorStrategy) {
		Objects.requireNonNull(calculatorStrategy);
		return calculatorStrategy.calculatePercentage(entries);
	}
}
