package com.ooad.attendance.patterns.factory;

public final class TextReportExporterFactory extends ReportExporterFactory {
	@Override
	public AttendanceReportExporter createExporter() {
		return new TextAttendanceReportExporter();
	}

	@Override
	public String getDisplayName() {
		return "Text";
	}
}
