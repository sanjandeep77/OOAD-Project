package com.ooad.attendance.model;

import java.util.Objects;

public final class Student {
	private final String id;
	private final String name;

	public Student(String id, String name) {
		this.id = Objects.requireNonNull(id);
		this.name = Objects.requireNonNull(name);
	}

	public String getId() {
		return id;
	}

	public String getName() {
		return name;
	}

	@Override
	public String toString() {
		return name + " (" + id + ")";
	}
}
