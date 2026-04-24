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

final class CsvAttendanceReportExporter implements AttendanceReportExporter {
	@Override
	public void export(Student student, AttendanceRecord record, AttendanceCalculatorStrategy calculatorStrategy, Path outputPath) {
		Objects.requireNonNull(student);
		Objects.requireNonNull(record);
		Objects.requireNonNull(calculatorStrategy);
		Objects.requireNonNull(outputPath);

		StringBuilder sb = new StringBuilder();
		sb.append("studentId,studentName,date,status\n");
		for (AttendanceEntry e : record.getEntries()) {
			sb.append(student.getId()).append(',')
				.append(csv(student.getName())).append(',')
				.append(e.getDate()).append(',')
				.append(e.getStatus())
				.append('\n');
		}
		sb.append("\npercentage(")
			.append(csv(calculatorStrategy.getDisplayName()))
			.append(")=")
			.append(String.format(Locale.ROOT, "%.2f", record.percentage(calculatorStrategy)))
			.append("\n");

		try {
			Files.writeString(outputPath, sb.toString(), StandardCharsets.UTF_8);
		} catch (IOException ex) {
			throw new IllegalStateException("Failed to export CSV report to: " + outputPath, ex);
		}
	}

	private static String csv(String value) {
		String v = value == null ? "" : value;
		if (v.contains(",") || v.contains("\"") || v.contains("\n")) {
			return "\"" + v.replace("\"", "\"\"") + "\"";
		}
		return v;
	}
}
