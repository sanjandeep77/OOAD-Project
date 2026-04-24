package com.ooad.attendance.patterns.strategy;

import com.ooad.attendance.model.AttendanceEntry;

import java.util.List;

/**
 * Strategy pattern: allows switching how attendance percentage is computed.
 */
public interface AttendanceCalculatorStrategy {
	double calculatePercentage(List<AttendanceEntry> entries);

	String getDisplayName();
}
