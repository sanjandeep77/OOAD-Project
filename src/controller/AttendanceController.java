package com.ooad.attendance.controller;

import com.ooad.attendance.model.AttendanceEntry;
import com.ooad.attendance.model.AttendanceRecord;
import com.ooad.attendance.model.AttendanceStatus;
import com.ooad.attendance.model.Student;
import com.ooad.attendance.patterns.factory.ReportExporterFactory;
import com.ooad.attendance.patterns.strategy.AttendanceCalculatorStrategy;
import com.ooad.attendance.service.AttendanceService;

import java.beans.PropertyChangeListener;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

/**
 * GRASP Controller: coordinates UI requests into domain/service operations.
 */
public final class AttendanceController {
	private final AttendanceService attendanceService;

	public AttendanceController(AttendanceService attendanceService) {
		this.attendanceService = Objects.requireNonNull(attendanceService);
	}

	public void addListener(PropertyChangeListener listener) {
		attendanceService.addListener(listener);
	}

	public void removeListener(PropertyChangeListener listener) {
		attendanceService.removeListener(listener);
	}

	public Student addStudent(String name) {
		return attendanceService.addStudent(name);
	}

	public List<Student> getStudents() {
		return attendanceService.getStudents();
	}

	public AttendanceRecord getAttendanceRecord(String studentId) {
		return attendanceService.getAttendanceRecord(studentId);
	}

	public AttendanceEntry markAttendance(String studentId, LocalDate date, AttendanceStatus status) {
		return attendanceService.markAttendance(studentId, date, status);
	}

	public double getAttendancePercentage(String studentId) {
		return attendanceService.getAttendancePercentage(studentId);
	}

	public void setCalculatorStrategy(AttendanceCalculatorStrategy strategy) {
		attendanceService.setCalculatorStrategy(strategy);
	}

	public void exportReport(String studentId, ReportExporterFactory factory, Path outputPath) {
		attendanceService.exportReport(studentId, factory, outputPath);
	}
}
