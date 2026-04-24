package com.ooad.attendance;

import com.ooad.attendance.model.AttendanceEntry;
import com.ooad.attendance.model.AttendanceStatus;
import com.ooad.attendance.patterns.strategy.ExcludeWeekendsPercentageCalculator;
import com.ooad.attendance.patterns.strategy.SimplePercentageCalculator;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class AttendanceCalculatorStrategyTest {
	@Test
	void simpleCalculator_countsAllEntries() {
		SimplePercentageCalculator calc = new SimplePercentageCalculator();
		double pct = calc.calculatePercentage(List.of(
				new AttendanceEntry(LocalDate.of(2026, 4, 6), AttendanceStatus.PRESENT),
				new AttendanceEntry(LocalDate.of(2026, 4, 7), AttendanceStatus.ABSENT)
		));
		assertEquals(50.0, pct, 0.0001);
	}

	@Test
	void excludeWeekends_ignoresWeekendEntries() {
		ExcludeWeekendsPercentageCalculator calc = new ExcludeWeekendsPercentageCalculator();
		double pct = calc.calculatePercentage(List.of(
				new AttendanceEntry(LocalDate.of(2026, 4, 4), AttendanceStatus.ABSENT), // Saturday
				new AttendanceEntry(LocalDate.of(2026, 4, 6), AttendanceStatus.PRESENT)  // Monday
		));
		assertEquals(100.0, pct, 0.0001);
	}
}
