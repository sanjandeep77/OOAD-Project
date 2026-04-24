package com.ooad.attendance.factory;

import com.ooad.attendance.model.AttendanceRecord;
import com.ooad.attendance.model.Student;

import java.util.Objects;
import java.util.UUID;

/**
 * GRASP Creator: creates Student and its initial AttendanceRecord.
 */
public final class StudentFactory {
	public CreatedStudent create(String name) {
		Objects.requireNonNull(name);
		String trimmed = name.trim();
		if (trimmed.isEmpty()) {
			throw new IllegalArgumentException("Student name cannot be empty");
		}
		String id = "S-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
		Student student = new Student(id, trimmed);
		AttendanceRecord record = new AttendanceRecord(id);
		return new CreatedStudent(student, record);
	}

	public record CreatedStudent(Student student, AttendanceRecord record) {
	}
}
