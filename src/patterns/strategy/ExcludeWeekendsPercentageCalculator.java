package com.ooad.attendance.patterns.strategy;

import com.ooad.attendance.model.AttendanceEntry;
import com.ooad.attendance.model.AttendanceStatus;

import java.time.DayOfWeek;
import java.util.List;

public final class ExcludeWeekendsPercentageCalculator implements AttendanceCalculatorStrategy {
	@Override
	public double calculatePercentage(List<AttendanceEntry> entries) {
		if (entries == null || entries.isEmpty()) {
			return 0.0;
		}

		List<AttendanceEntry> weekdays = entries.stream()
				.filter(e -> {
					DayOfWeek d = e.getDate().getDayOfWeek();
					return d != DayOfWeek.SATURDAY && d != DayOfWeek.SUNDAY;
				})
				.toList();

		if (weekdays.isEmpty()) {
			return 0.0;
		}

		long present = weekdays.stream().filter(e -> e.getStatus() == AttendanceStatus.PRESENT).count();
		return (present * 100.0) / weekdays.size();
	}

	@Override
	public String getDisplayName() {
		return "Exclude Weekends %";
	}
}
