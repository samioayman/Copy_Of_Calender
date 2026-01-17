package view;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import model.Event;
import model.RecurringEvent;
import service.*;

public class EventDialog extends JDialog {
    private CalendarManager calendarManager;
    private RecurringManager recurringManager;
    private ConflictDetector conflictDetector;
    private Event existingEvent;
    private boolean saved = false;
    
    private JTextField titleField;
    private JTextArea descArea;
    private JTextField dateField;
    private JTextField startTimeField;
    private JTextField endTimeField;
    private JCheckBox recurringCheckBox;
    private JComboBox<String> intervalCombo;
    private JRadioButton timesRadio;
    private JRadioButton untilRadio;
    private JSpinner timesSpinner;
    private JTextField untilDateField;
    
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");
    
    public EventDialog(Frame owner, CalendarManager cm, RecurringManager rm, 
                      ConflictDetector cd, Event event) {
        super(owner, event == null ? "Create New Event" : "Edit Event", true);
        this.calendarManager = cm;
        this.recurringManager = rm;
        this.conflictDetector = cd;
        this.existingEvent = event;
        
        setSize(500, 500);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout());
        
        setupUI();
        if (event != null) {
            loadEventData(event);
        } else {
            setDefaultValues();
        }
    }
    
    private void setupUI() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Form panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);
        
        // Title
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Title *:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 2; gbc.weightx = 1.0;
        titleField = new JTextField(20);
        formPanel.add(titleField, gbc);
        
        // Description
        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 1;
        formPanel.add(new JLabel("Description:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 2; gbc.gridheight = 3;
        descArea = new JTextArea(4, 20);
        descArea.setLineWrap(true);
        JScrollPane scrollPane = new JScrollPane(descArea);
        formPanel.add(scrollPane, gbc);
        
        // Date
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridheight = 1;
        formPanel.add(new JLabel("Date *:"), gbc);
        gbc.gridx = 1;
        dateField = new JTextField(10);
        formPanel.add(dateField, gbc);
        gbc.gridx = 2;
        JButton todayBtn = new JButton("Today");
        todayBtn.addActionListener(e -> dateField.setText(LocalDate.now().toString()));
        formPanel.add(todayBtn, gbc);
        
        // Start Time
        gbc.gridx = 0; gbc.gridy = 5;
        formPanel.add(new JLabel("Start Time *:"), gbc);
        gbc.gridx = 1;
        startTimeField = new JTextField("10:00");
        formPanel.add(startTimeField, gbc);
        
        // End Time
        gbc.gridx = 0; gbc.gridy = 6;
        formPanel.add(new JLabel("End Time *:"), gbc);
        gbc.gridx = 1;
        endTimeField = new JTextField("11:00");
        formPanel.add(endTimeField, gbc);
        
        // Recurring checkbox
        gbc.gridx = 0; gbc.gridy = 7; gbc.gridwidth = 3;
        recurringCheckBox = new JCheckBox("This is a recurring event");
        formPanel.add(recurringCheckBox, gbc);
        
        // Recurring options panel
        JPanel recurPanel = new JPanel(new GridBagLayout());
        recurPanel.setBorder(BorderFactory.createTitledBorder("Recurrence Settings"));
        GridBagConstraints rgc = new GridBagConstraints();
        rgc.fill = GridBagConstraints.HORIZONTAL;
        rgc.insets = new Insets(2, 5, 2, 5);
        
        rgc.gridx = 0; rgc.gridy = 0;
        recurPanel.add(new JLabel("Repeat every:"), rgc);
        rgc.gridx = 1;
        intervalCombo = new JComboBox<>(new String[]{"1d", "1w", "2w", "1m"});
        recurPanel.add(intervalCombo, rgc);
        
        rgc.gridx = 0; rgc.gridy = 1;
        timesRadio = new JRadioButton("Number of occurrences:");
        untilRadio = new JRadioButton("Until date:");
        ButtonGroup group = new ButtonGroup();
        group.add(timesRadio);
        group.add(untilRadio);
        timesRadio.setSelected(true);
        
        JPanel radioPanel = new JPanel(new GridLayout(2, 1));
        radioPanel.add(timesRadio);
        radioPanel.add(untilRadio);
        recurPanel.add(radioPanel, rgc);
        
        rgc.gridx = 1; rgc.gridy = 1;
        timesSpinner = new JSpinner(new SpinnerNumberModel(5, 1, 100, 1));
        recurPanel.add(timesSpinner, rgc);
        
        rgc.gridx = 1; rgc.gridy = 2;
        untilDateField = new JTextField(LocalDate.now().plusMonths(1).toString());
        untilDateField.setEnabled(false);
        recurPanel.add(untilDateField, rgc);
        
        // Radio button listeners
        timesRadio.addActionListener(e -> {
            timesSpinner.setEnabled(true);
            untilDateField.setEnabled(false);
        });
        
        untilRadio.addActionListener(e -> {
            timesSpinner.setEnabled(false);
            untilDateField.setEnabled(true);
        });
        
        gbc.gridx = 0; gbc.gridy = 8; gbc.gridwidth = 3;
        formPanel.add(recurPanel, gbc);
        recurPanel.setVisible(false);
        
        // Show/hide recurring panel
        recurringCheckBox.addActionListener(e -> {
            recurPanel.setVisible(recurringCheckBox.isSelected());
            pack();
        });
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton saveButton = new JButton("Save");
        JButton cancelButton = new JButton("Cancel");
        
        saveButton.addActionListener(e -> saveEvent());
        cancelButton.addActionListener(e -> dispose());
        
        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);
        
        mainPanel.add(formPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
    }
    
    private void setDefaultValues() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime oneHourLater = now.plusHours(1);
        
        dateField.setText(now.format(DATE_FORMAT));
        startTimeField.setText(now.format(TIME_FORMAT));
        endTimeField.setText(oneHourLater.format(TIME_FORMAT));
    }
    
    private void loadEventData(Event event) {
        titleField.setText(event.getTitle());
        descArea.setText(event.getDescription());
        dateField.setText(event.getStartDateTime().toLocalDate().toString());
        startTimeField.setText(event.getStartDateTime().toLocalTime().toString());
        endTimeField.setText(event.getEndDateTime().toLocalTime().toString());
        
        // Load recurring rule if exists
        RecurringEvent rule = recurringManager.getByEventId(event.getEventId());
        if (rule != null) {
            recurringCheckBox.setSelected(true);
            intervalCombo.setSelectedItem(rule.getInterval());
            
            if (rule.getTimes() > 0) {
                timesRadio.setSelected(true);
                timesSpinner.setValue(rule.getTimes());
            } else if (rule.getEndDate() != null) {
                untilRadio.setSelected(true);
                untilDateField.setText(rule.getEndDate().toString());
            }
        }
    }
    
    private void saveEvent() {
        try {
            // Validate inputs
            if (titleField.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Title is required", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // Parse date and time
            LocalDate date = LocalDate.parse(dateField.getText().trim());
            LocalTime startTime = LocalTime.parse(startTimeField.getText().trim());
            LocalTime endTime = LocalTime.parse(endTimeField.getText().trim());
            
            LocalDateTime startDateTime = LocalDateTime.of(date, startTime);
            LocalDateTime endDateTime = LocalDateTime.of(date, endTime);
            
            // Validate times
            if (endDateTime.isBefore(startDateTime)) {
                JOptionPane.showMessageDialog(this, "End time must be after start time", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            if (endDateTime.isEqual(startDateTime)) {
                JOptionPane.showMessageDialog(this, "End time cannot be same as start time", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            Event event;
            if (existingEvent == null) {
                // Create new event
                int id = calendarManager.getNextEventId();
                event = new Event(id, titleField.getText().trim(), 
                                 descArea.getText().trim(), 
                                 startDateTime, endDateTime);
                
                // Check for conflicts
                if (conflictDetector.hasConflict(event, calendarManager.getAllEventsWithRecurring(recurringManager))) {
                    int choice = JOptionPane.showConfirmDialog(this, 
                        "This event conflicts with existing events. Create anyway?", 
                        "Conflict Detected", 
                        JOptionPane.YES_NO_OPTION);
                    
                    if (choice != JOptionPane.YES_OPTION) {
                        return;
                    }
                }
                
                calendarManager.addEvent(event);
                
                // Add recurring rule if needed
                if (recurringCheckBox.isSelected()) {
                    saveRecurringRule(id);
                }
            } else {
                // Update existing event
                calendarManager.updateEvent(existingEvent.getEventId(),
                    titleField.getText().trim(),
                    descArea.getText().trim(),
                    startDateTime,
                    endDateTime);
                
                // Update recurring rule
                if (recurringCheckBox.isSelected()) {
                    saveRecurringRule(existingEvent.getEventId());
                } else {
                    // Remove existing recurring rule
                    recurringManager.remove(existingEvent.getEventId());
                }
            }
            
            saved = true;
            dispose();
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, 
                "Error: " + e.getMessage() + "\nPlease check your input format.", 
                "Save Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void saveRecurringRule(int eventId) {
        String interval = (String) intervalCombo.getSelectedItem();
        int times = 0;
        LocalDate endDate = null;
        
        if (timesRadio.isSelected()) {
            times = (Integer) timesSpinner.getValue();
        } else {
            try {
                endDate = LocalDate.parse(untilDateField.getText().trim());
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Invalid until date format", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }
        
        recurringManager.add(new RecurringEvent(eventId, interval, times, endDate));
    }
    
    public boolean isSaved() {
        return saved;
    }
}