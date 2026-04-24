package com.ooad.attendance.patterns.strategy;

import com.ooad.attendance.model.AttendanceEntry;
import com.ooad.attendance.model.AttendanceStatus;

import java.util.List;

public final class SimplePercentageCalculator implements AttendanceCalculatorStrategy {
	@Override
	public double calculatePercentage(List<AttendanceEntry> entries) {
		if (entries == null || entries.isEmpty()) {
			return 0.0;
		}
		long present = entries.stream().filter(e -> e.getStatus() == AttendanceStatus.PRESENT).count();
		return (present * 100.0) / entries.size();
	}

	@Override
	public String getDisplayName() {
		return "Simple % (Present/Total)";
	}
}
