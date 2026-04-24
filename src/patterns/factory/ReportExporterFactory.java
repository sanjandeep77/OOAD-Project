package com.ooad.attendance.patterns.factory;

/**
 * Factory Method pattern: subclasses decide which exporter instance to create.
 */
public abstract class ReportExporterFactory {
	public abstract AttendanceReportExporter createExporter();

	public abstract String getDisplayName();
}
