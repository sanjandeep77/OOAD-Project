package com.ooad.attendance.patterns.factory;

import com.ooad.attendance.model.AttendanceEntry;
import com.ooad.attendance.model.AttendanceRecord;
import com.ooad.attendance.model.Student;
import com.ooad.attendance.patterns.strategy.AttendanceCalculatorStrategy;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Objects;

final class TextAttendanceReportExporter implements AttendanceReportExporter {
	@Override
	public void export(Student student, AttendanceRecord record, AttendanceCalculatorStrategy calculatorStrategy, Path outputPath) {
		Objects.requireNonNull(student);
		Objects.requireNonNull(record);
		Objects.requireNonNull(calculatorStrategy);
		Objects.requireNonNull(outputPath);

		StringBuilder sb = new StringBuilder();
		sb.append("Attendance Report\n");
		sb.append("Student: ").append(student.getName()).append(" (").append(student.getId()).append(")\n\n");
		for (AttendanceEntry e : record.getEntries()) {
			sb.append(e.getDate()).append(" - ").append(e.getStatus()).append('\n');
		}
		sb.append("\nPercentage [").append(calculatorStrategy.getDisplayName()).append("]: ")
			.append(String.format(Locale.ROOT, "%.2f", record.percentage(calculatorStrategy)))
			.append("%\n");

		try {
			Files.writeString(outputPath, sb.toString(), StandardCharsets.UTF_8);
		} catch (IOException ex) {
			throw new IllegalStateException("Failed to export text report to: " + outputPath, ex);
		}
	}
}
