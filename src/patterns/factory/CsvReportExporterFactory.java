package com.ooad.attendance.patterns.factory;

public final class CsvReportExporterFactory extends ReportExporterFactory {
	@Override
	public AttendanceReportExporter createExporter() {
		return new CsvAttendanceReportExporter();
	}

	@Override
	public String getDisplayName() {
		return "CSV";
	}
}
