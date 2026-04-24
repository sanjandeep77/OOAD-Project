package com.ooad.attendance.view;

import com.ooad.attendance.model.AttendanceEntry;
import com.ooad.attendance.model.AttendanceRecord;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

final class AttendanceTableModel extends AbstractTableModel {
	private final String[] columns = {"Date", "Status"};
	private List<AttendanceEntry> entries = new ArrayList<>();

	public void setRecord(AttendanceRecord record) {
		Objects.requireNonNull(record);
		this.entries = new ArrayList<>(record.getEntries());
		fireTableDataChanged();
	}

	@Override
	public int getRowCount() {
		return entries.size();
	}

	@Override
	public int getColumnCount() {
		return columns.length;
	}

	@Override
	public String getColumnName(int column) {
		return columns[column];
	}

	@Override
	public Object getValueAt(int rowIndex, int columnIndex) {
		AttendanceEntry e = entries.get(rowIndex);
		return switch (columnIndex) {
			case 0 -> e.getDate();
			case 1 -> e.getStatus();
			default -> "";
		};
	}
}
