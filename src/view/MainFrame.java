package com.ooad.attendance.view;

import com.ooad.attendance.controller.AttendanceController;
import com.github.lgooddatepicker.components.DatePicker;
import com.ooad.attendance.model.AttendanceRecord;
import com.ooad.attendance.model.AttendanceStatus;
import com.ooad.attendance.model.Student;
import com.ooad.attendance.patterns.factory.CsvReportExporterFactory;
import com.ooad.attendance.patterns.factory.ReportExporterFactory;
import com.ooad.attendance.patterns.factory.TextReportExporterFactory;
import com.ooad.attendance.patterns.strategy.AttendanceCalculatorStrategy;
import com.ooad.attendance.patterns.strategy.ExcludeWeekendsPercentageCalculator;
import com.ooad.attendance.patterns.strategy.SimplePercentageCalculator;
import com.ooad.attendance.service.AttendanceService;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.io.File;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * Swing View: listens to changes (Observer) and delegates actions to controller.
 */
public final class MainFrame extends JFrame implements PropertyChangeListener {
	private static final Color APP_BG = new Color(0xF5, 0xF7, 0xFA);
	private static final Color PANEL_BG = Color.WHITE;
	private static final Color SAVE_BUTTON = new Color(0x2E, 0xB8, 0x67);
	private static final Color EXPORT_BUTTON = new Color(0x2D, 0x7F, 0xD3);
	private static final Font UI_FONT = new Font("Segoe UI", Font.PLAIN, 14);

	private final AttendanceController controller;

	private final DefaultListModel<Student> studentListModel = new DefaultListModel<>();
	private final JList<Student> studentList = new JList<>(studentListModel);
	private final AttendanceTableModel attendanceTableModel = new AttendanceTableModel();
	private final JTable attendanceTable = new JTable(attendanceTableModel);
	private final JTextField searchField = new JTextField(18);
	private List<Student> allStudents = new ArrayList<>();

	private final JTextField studentNameField = new JTextField(18);
	private final DatePicker datePicker = new DatePicker();
	private final JComboBox<AttendanceStatus> statusCombo = new JComboBox<>(AttendanceStatus.values());
	private final JProgressBar attendanceProgressBar = new JProgressBar(0, 100);
	private final JLabel selectedStudentLabel = new JLabel("Selected: (none)");

	private JButton addStudentButton;
	private JButton saveEntryButton;
	private JButton exportReportButton;

	private final JComboBox<AttendanceCalculatorStrategy> strategyCombo = new JComboBox<>(new AttendanceCalculatorStrategy[]{
			new SimplePercentageCalculator(),
			new ExcludeWeekendsPercentageCalculator()
	});

	private final JComboBox<ReportExporterFactory> exporterCombo = new JComboBox<>(new ReportExporterFactory[]{
			new CsvReportExporterFactory(),
			new TextReportExporterFactory()
	});

	public MainFrame(AttendanceController controller) {
		super("Student Attendance Management");
		this.controller = Objects.requireNonNull(controller);
		this.controller.addListener(this);

		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setMinimumSize(new Dimension(1000, 620));
		setLocationRelativeTo(null);
		getRootPane().setBorder(new EmptyBorder(12, 12, 12, 12));
		getContentPane().setBackground(APP_BG);

		studentList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		studentList.setFixedCellHeight(30);
		studentList.setFont(UI_FONT);
		studentList.addListSelectionListener(e -> {
			if (!e.getValueIsAdjusting()) {
				refreshSelectedStudent();
			}
		});

		attendanceTable.setFillsViewportHeight(true);
		attendanceTable.setRowHeight(34);
		attendanceTable.setShowHorizontalLines(false);
		attendanceTable.setShowVerticalLines(false);
		attendanceTable.setIntercellSpacing(new Dimension(0, 0));
		attendanceTable.setDefaultRenderer(Object.class, new ZebraTableCellRenderer());
		attendanceTable.getTableHeader().setFont(UI_FONT.deriveFont(Font.BOLD, 14f));
		attendanceTable.setFont(UI_FONT);

		attendanceProgressBar.setStringPainted(true);
		attendanceProgressBar.setValue(0);
		attendanceProgressBar.setString("Attendance: 0%");
		attendanceProgressBar.setForeground(SAVE_BUTTON);
		attendanceProgressBar.setFont(UI_FONT);

		datePicker.setDate(LocalDate.now());
		datePicker.setFont(UI_FONT);
		datePicker.setPreferredSize(new Dimension(150, 32));

		initLayout();
		loadInitialStudents();
		applyInitialUiHints();
		syncActionAvailability();
	}

	private void applyInitialUiHints() {
		searchField.putClientProperty("JTextField.placeholderText", "Search by name or ID...");
		searchField.setToolTipText("Filter students by name or ID");
		searchField.getDocument().addDocumentListener(new DocumentListener() {
			@Override
			public void insertUpdate(DocumentEvent e) {
				applyStudentFilter();
			}

			@Override
			public void removeUpdate(DocumentEvent e) {
				applyStudentFilter();
			}

			@Override
			public void changedUpdate(DocumentEvent e) {
				applyStudentFilter();
			}
		});

		studentNameField.putClientProperty("JTextField.placeholderText", "e.g., Student 1");
		studentNameField.setToolTipText("Enter student name and press Enter");
		studentNameField.addActionListener(e -> onAddStudent());

		datePicker.setToolTipText("Select attendance date from calendar");

		statusCombo.setToolTipText("Select attendance status for the given date");
		strategyCombo.setToolTipText("Switch the calculation method (Strategy pattern)");
		exporterCombo.setToolTipText("Choose report format (Factory Method pattern)");

		applyFontRecursively(getContentPane(), UI_FONT);
	}

	private void initLayout() {
		// Overall screen composition: header + working area.
		getContentPane().setLayout(new BorderLayout(12, 12));
		getContentPane().add(createHeaderPanel(), BorderLayout.NORTH);

		JPanel bodyPanel = new JPanel(new BorderLayout(12, 12));
		bodyPanel.setOpaque(false);
		bodyPanel.add(createStudentPanel(), BorderLayout.WEST);
		bodyPanel.add(createAttendanceTable(), BorderLayout.CENTER);
		bodyPanel.add(createControlPanel(), BorderLayout.SOUTH);

		getContentPane().add(bodyPanel, BorderLayout.CENTER);
	}

	private JPanel createHeaderPanel() {
		RoundedPanel panel = new RoundedPanel(PANEL_BG, 18);
		panel.setLayout(new BorderLayout());
		panel.setBorder(new EmptyBorder(12, 14, 12, 14));
		JLabel titleLabel = new JLabel("Student Attendance Management System");
		titleLabel.setFont(UI_FONT.deriveFont(Font.BOLD, 20f));
		titleLabel.setForeground(new Color(35, 45, 55));
		panel.add(titleLabel, BorderLayout.WEST);
		return panel;
	}

	private JPanel createStudentPanel() {
		RoundedPanel panel = new RoundedPanel(PANEL_BG, 18);
		panel.setLayout(new BorderLayout(10, 10));
		panel.setBorder(new EmptyBorder(12, 12, 12, 12));
		panel.setPreferredSize(new Dimension(300, 0));

		JLabel section = new JLabel("Students");
		section.setFont(UI_FONT.deriveFont(Font.BOLD, 16f));

		JPanel topPanel = new JPanel(new BorderLayout(8, 8));
		topPanel.setOpaque(false);
		topPanel.add(section, BorderLayout.NORTH);
		topPanel.add(searchField, BorderLayout.CENTER);
		panel.add(topPanel, BorderLayout.NORTH);

		JScrollPane scroll = new JScrollPane(studentList);
		scroll.setBorder(BorderFactory.createEmptyBorder());
		scroll.getViewport().setBackground(PANEL_BG);
		panel.add(scroll, BorderLayout.CENTER);

		JPanel addPanel = new JPanel(new BorderLayout(8, 8));
		addPanel.setOpaque(false);
		addPanel.add(new JLabel("Name:"));
		studentNameField.setPreferredSize(new Dimension(220, 32));
		addPanel.add(studentNameField, BorderLayout.CENTER);
		addStudentButton = new JButton("Add Student");
		addStudentButton.setMnemonic('A');
		addStudentButton.addActionListener(e -> onAddStudent());
		styleNeutralButton(addStudentButton);
		addPanel.add(addStudentButton, BorderLayout.EAST);

		panel.add(addPanel, BorderLayout.SOUTH);
		return panel;
	}

	private JPanel createAttendanceTable() {
		RoundedPanel panel = new RoundedPanel(PANEL_BG, 18);
		panel.setLayout(new BorderLayout(10, 10));
		panel.setBorder(new EmptyBorder(12, 12, 12, 12));

		JPanel header = new JPanel(new BorderLayout());
		header.setOpaque(false);
		JLabel section = new JLabel("Attendance Records");
		section.setFont(UI_FONT.deriveFont(Font.BOLD, 16f));
		header.add(section, BorderLayout.NORTH);
		selectedStudentLabel.setBorder(BorderFactory.createEmptyBorder(0, 2, 6, 2));
		header.add(selectedStudentLabel, BorderLayout.SOUTH);
		panel.add(header, BorderLayout.NORTH);

		JScrollPane scroll = new JScrollPane(attendanceTable);
		scroll.setBorder(BorderFactory.createEmptyBorder());
		scroll.getViewport().setBackground(PANEL_BG);
		panel.add(scroll, BorderLayout.CENTER);

		return panel;
	}

	private JPanel createControlPanel() {
		// Control strip groups all user actions in one place.
		RoundedPanel root = new RoundedPanel(PANEL_BG, 18);
		root.setLayout(new GridBagLayout());
		root.setBorder(new EmptyBorder(12, 12, 12, 12));

		GridBagConstraints gbc = new GridBagConstraints();
		gbc.insets = new Insets(6, 6, 6, 6);
		gbc.anchor = GridBagConstraints.WEST;
		gbc.fill = GridBagConstraints.HORIZONTAL;

		gbc.gridx = 0;
		gbc.gridy = 0;
		root.add(new JLabel("Date (YYYY-MM-DD):"), gbc);

		gbc.gridx = 1;
		gbc.weightx = 0.2;
		root.add(datePicker, gbc);

		gbc.gridx = 2;
		gbc.weightx = 0;
		root.add(new JLabel("Status:"), gbc);

		statusCombo.setPreferredSize(new Dimension(140, 32));
		gbc.gridx = 3;
		gbc.weightx = 0.2;
		root.add(statusCombo, gbc);

		saveEntryButton = new JButton("Save Entry");
		saveEntryButton.setMnemonic('S');
		saveEntryButton.addActionListener(e -> onMarkAttendance());
		styleActionButton(saveEntryButton, SAVE_BUTTON);
		gbc.gridx = 4;
		gbc.weightx = 0;
		root.add(saveEntryButton, gbc);

		gbc.gridx = 0;
		gbc.gridy = 1;
		gbc.weightx = 0;
		root.add(new JLabel("Calculation:"), gbc);

		strategyCombo.setPreferredSize(new Dimension(230, 32));
		strategyCombo.setRenderer((list, value, index, isSelected, cellHasFocus) -> {
			JLabel label = new JLabel(value == null ? "" : value.getDisplayName());
			label.setFont(UI_FONT);
			if (isSelected) {
				label.setOpaque(true);
				label.setBackground(list.getSelectionBackground());
				label.setForeground(list.getSelectionForeground());
			}
			return label;
		});
		strategyCombo.addActionListener(e -> onStrategyChanged());
		gbc.gridx = 1;
		gbc.gridwidth = 2;
		gbc.weightx = 0.5;
		root.add(strategyCombo, gbc);

		gbc.gridx = 3;
		gbc.gridwidth = 2;
		gbc.weightx = 0.5;
		root.add(attendanceProgressBar, gbc);

		gbc.gridx = 0;
		gbc.gridy = 2;
		gbc.gridwidth = 1;
		gbc.weightx = 0;
		root.add(new JLabel("Export:"), gbc);

		exporterCombo.setPreferredSize(new Dimension(140, 32));
		exporterCombo.setRenderer((list, value, index, isSelected, cellHasFocus) -> {
			JLabel label = new JLabel(value == null ? "" : value.getDisplayName());
			label.setFont(UI_FONT);
			if (isSelected) {
				label.setOpaque(true);
				label.setBackground(list.getSelectionBackground());
				label.setForeground(list.getSelectionForeground());
			}
			return label;
		});
		gbc.gridx = 1;
		gbc.weightx = 0.2;
		root.add(exporterCombo, gbc);

		exportReportButton = new JButton("Export Report");
		exportReportButton.setMnemonic('E');
		exportReportButton.addActionListener(e -> onExportReport());
		styleActionButton(exportReportButton, EXPORT_BUTTON);
		gbc.gridx = 2;
		gbc.weightx = 0;
		root.add(exportReportButton, gbc);

		return root;
	}

	private void styleActionButton(JButton button, Color bg) {
		button.setBackground(bg);
		button.setForeground(Color.WHITE);
		button.setFont(UI_FONT.deriveFont(Font.BOLD));
		button.setFocusPainted(false);
		button.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
	}

	private void styleNeutralButton(JButton button) {
		button.setFont(UI_FONT.deriveFont(Font.BOLD));
		button.setFocusPainted(false);
		button.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
	}

	private void applyFontRecursively(Component component, Font font) {
		component.setFont(font);
		if (component instanceof JPanel panel) {
			for (Component child : panel.getComponents()) {
				applyFontRecursively(child, font);
			}
		}
	}

	private void applyStudentFilter() {
		// Live-search on name or ID while preserving the currently selected student.
		String query = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase(Locale.ROOT);
		String selectedId = studentList.getSelectedValue() == null ? null : studentList.getSelectedValue().getId();

		studentListModel.clear();
		for (Student student : allStudents) {
			String name = student.getName().toLowerCase(Locale.ROOT);
			String id = student.getId().toLowerCase(Locale.ROOT);
			if (query.isEmpty() || name.contains(query) || id.contains(query)) {
				studentListModel.addElement(student);
			}
		}

		if (selectedId != null) {
			for (int i = 0; i < studentListModel.size(); i++) {
				if (studentListModel.get(i).getId().equals(selectedId)) {
					studentList.setSelectedIndex(i);
					break;
				}
			}
		}

		refreshSelectedStudent();
	}

	private void syncActionAvailability() {
		// Prevent invalid actions until a student is selected.
		boolean hasSelection = studentList.getSelectedValue() != null;
		if (saveEntryButton != null) {
			saveEntryButton.setEnabled(hasSelection);
		}
		if (exportReportButton != null) {
			exportReportButton.setEnabled(hasSelection);
		}
		statusCombo.setEnabled(hasSelection);
		strategyCombo.setEnabled(hasSelection);
		exporterCombo.setEnabled(hasSelection);
		attendanceProgressBar.setEnabled(hasSelection);
		if (hasSelection && saveEntryButton != null) {
			getRootPane().setDefaultButton(saveEntryButton);
		} else if (addStudentButton != null) {
			getRootPane().setDefaultButton(addStudentButton);
		}
	}

	private void loadInitialStudents() {
		allStudents = controller.getStudents();
		applyStudentFilter();
	}

	private void onAddStudent() {
		try {
			studentNameField.putClientProperty("JComponent.outline", null);
			Student created = controller.addStudent(studentNameField.getText());
			studentNameField.setText("");
			studentList.setSelectedValue(created, true);
		} catch (Exception ex) {
			studentNameField.putClientProperty("JComponent.outline", "error");
			showError(ex.getMessage());
		}
	}

	private void onMarkAttendance() {
		// Validate UI inputs before delegating to controller.
		Student selected = studentList.getSelectedValue();
		if (selected == null) {
			showError("Select a student first");
			return;
		}

		LocalDate date = datePicker.getDate();
		if (date == null) {
			showError("Please select a date from the calendar");
			return;
		}

		AttendanceStatus status = (AttendanceStatus) statusCombo.getSelectedItem();
		try {
			controller.markAttendance(selected.getId(), date, status);
			refreshSelectedStudent();
		} catch (Exception ex) {
			showError(ex.getMessage());
		}
	}

	private void onStrategyChanged() {
		AttendanceCalculatorStrategy strategy = (AttendanceCalculatorStrategy) strategyCombo.getSelectedItem();
		if (strategy != null) {
			controller.setCalculatorStrategy(strategy);
			refreshSelectedStudent();
		}
	}

	private void onExportReport() {
		// Configure save dialog to enforce file type and extension.
		Student selected = studentList.getSelectedValue();
		if (selected == null) {
			showError("Select a student first");
			return;
		}

		ReportExporterFactory factory = (ReportExporterFactory) exporterCombo.getSelectedItem();
		if (factory == null) {
			showError("Select an export format");
			return;
		}

		JFileChooser chooser = new JFileChooser();
		chooser.setDialogTitle("Save report");
		chooser.setAcceptAllFileFilterUsed(false);

		String extension = getExtensionForFactory(factory);
		FileNameExtensionFilter fileFilter = new FileNameExtensionFilter(
				extension.equals("csv") ? "CSV Files (*.csv)" : "Text Files (*.txt)",
				extension
		);
		chooser.setFileFilter(fileFilter);
		chooser.setSelectedFile(new File("attendance-report." + extension));

		int result = chooser.showSaveDialog(this);
		if (result != JFileChooser.APPROVE_OPTION) {
			return;
		}

		File selectedFile = chooser.getSelectedFile();
		selectedFile = ensureExtension(selectedFile, extension);
		Path path = selectedFile.toPath();

		try {
			controller.exportReport(selected.getId(), factory, path);
			JOptionPane.showMessageDialog(this, "Exported: " + path, "Export", JOptionPane.INFORMATION_MESSAGE);
		} catch (Exception ex) {
			showError(ex.getMessage());
		}
	}

	private String getExtensionForFactory(ReportExporterFactory factory) {
		if (factory instanceof CsvReportExporterFactory) {
			return "csv";
		}
		if (factory instanceof TextReportExporterFactory) {
			return "txt";
		}
		return "txt";
	}

	private File ensureExtension(File file, String extension) {
		// Guarantees exported file is recognized by OS/tools (e.g., Excel for CSV).
		String name = file.getName().toLowerCase(Locale.ROOT);
		String suffix = "." + extension.toLowerCase(Locale.ROOT);
		if (name.endsWith(suffix)) {
			return file;
		}
		return new File(file.getParentFile(), file.getName() + suffix);
	}

	private void refreshSelectedStudent() {
		// Refresh all dependent UI widgets whenever selection/data changes.
		Student selected = studentList.getSelectedValue();
		syncActionAvailability();
		if (selected == null) {
			selectedStudentLabel.setText("Selected: (none)");
			attendanceTableModel.setRecord(new AttendanceRecord("NONE"));
			attendanceProgressBar.setValue(0);
			attendanceProgressBar.setString("Attendance: 0%");
			return;
		}
		selectedStudentLabel.setText("Selected: " + selected.getName() + " (" + selected.getId() + ")");
		AttendanceRecord record = controller.getAttendanceRecord(selected.getId());
		attendanceTableModel.setRecord(record);
		double pct = controller.getAttendancePercentage(selected.getId());
		int intPct = (int) Math.round(pct);
		attendanceProgressBar.setValue(Math.max(0, Math.min(100, intPct)));
		attendanceProgressBar.setString(String.format(Locale.ROOT, "Attendance: %.2f%%", pct));
	}

	private void showError(String message) {
		JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
	}

	@Override
	public void propertyChange(PropertyChangeEvent evt) {
		// Observer hook: keep UI synchronized with service-level events.
		if (AttendanceService.EVENT_STUDENTS_CHANGED.equals(evt.getPropertyName())) {
			loadInitialStudents();
		} else if (AttendanceService.EVENT_ATTENDANCE_CHANGED.equals(evt.getPropertyName())
				|| AttendanceService.EVENT_STRATEGY_CHANGED.equals(evt.getPropertyName())) {
			refreshSelectedStudent();
		}
	}

	private static final class RoundedPanel extends JPanel {
		private final Color background;
		private final int arc;

		private RoundedPanel(Color background, int arc) {
			this.background = background;
			this.arc = arc;
			setOpaque(false);
		}

		@Override
		protected void paintComponent(Graphics g) {
			super.paintComponent(g);
			Graphics2D g2 = (Graphics2D) g.create();
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			g2.setColor(background);
			g2.fillRoundRect(0, 0, getWidth(), getHeight(), arc, arc);
			g2.dispose();
		}
	}

	private static final class ZebraTableCellRenderer extends DefaultTableCellRenderer {
		private static final Color ODD = Color.WHITE;
		private static final Color EVEN = new Color(0xF8, 0xFA, 0xFC);

		private ZebraTableCellRenderer() {
			setHorizontalAlignment(CENTER);
			setFont(UI_FONT);
		}

		@Override
		public Component getTableCellRendererComponent(
				JTable table,
				Object value,
				boolean isSelected,
				boolean hasFocus,
				int row,
				int column
		) {
			super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
			setBorder(new EmptyBorder(0, 6, 0, 6));
			if (isSelected) {
				setBackground(table.getSelectionBackground());
				setForeground(table.getSelectionForeground());
			} else {
				setBackground(row % 2 == 0 ? ODD : EVEN);
				setForeground(new Color(45, 55, 65));
			}
			setHorizontalAlignment(CENTER);
			return this;
		}
	}
}
