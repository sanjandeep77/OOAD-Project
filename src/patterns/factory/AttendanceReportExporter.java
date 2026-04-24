package com.ooad.attendance.patterns.factory;

import com.ooad.attendance.model.AttendanceRecord;
import com.ooad.attendance.model.Student;
import com.ooad.attendance.patterns.strategy.AttendanceCalculatorStrategy;

import java.nio.file.Path;

public interface AttendanceReportExporter {
	void export(Student student, AttendanceRecord record, AttendanceCalculatorStrategy calculatorStrategy, Path outputPath);
}
