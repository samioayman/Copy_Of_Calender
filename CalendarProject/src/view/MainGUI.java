package view;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.List;
import model.Event;
import model.RecurringEvent;
import service.*;

public class MainGUI extends JFrame {
    private CalendarManager calendarManager;
    private RecurringManager recurringManager;
    private ConflictDetector conflictDetector;
    private BackupManager backupManager;
    
    private JPanel calendarPanel;
    private JLabel monthYearLabel;
    private LocalDate currentDate;
    private DefaultListModel<String> eventListModel;
    private JList<String> eventList;
    
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter DATE_TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    
    public MainGUI() {
        // Initialize services
        calendarManager = new CalendarManager();
        recurringManager = new RecurringManager();
        conflictDetector = new ConflictDetector();
        backupManager = new BackupManager();
        currentDate = LocalDate.now();
        
        setupUI();
        refreshData();
        setVisible(true);
    }
    
    private void setupUI() {
        setTitle("Calendar Application");
        setSize(1400, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        setLayout(new BorderLayout());
        
        // Create menu bar
        createMenuBar();
        
        // Create main panels
        createCalendarPanel();
        createEventListPanel();
        createControlPanel();
    }
    
    private void createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        
        // File menu
        JMenu fileMenu = new JMenu("File");
        JMenuItem backupItem = new JMenuItem("Backup Events");
        JMenuItem restoreItem = new JMenuItem("Restore Events");
        JMenuItem exitItem = new JMenuItem("Exit");
        
        backupItem.addActionListener(e -> backupEvents());
        restoreItem.addActionListener(e -> restoreEvents());
        exitItem.addActionListener(e -> System.exit(0));
        
        fileMenu.add(backupItem);
        fileMenu.add(restoreItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);
        
        // Event menu
        JMenu eventMenu = new JMenu("Event");
        JMenuItem createItem = new JMenuItem("Create New Event");
        JMenuItem editItem = new JMenuItem("Edit Selected Event");
        JMenuItem deleteItem = new JMenuItem("Delete Selected Event");
        JMenuItem searchItem = new JMenuItem("Search by Date");
        
        createItem.addActionListener(e -> createEvent());
        editItem.addActionListener(e -> editEvent());
        deleteItem.addActionListener(e -> deleteEvent());
        searchItem.addActionListener(e -> searchByDate());
        
        eventMenu.add(createItem);
        eventMenu.add(editItem);
        eventMenu.add(deleteItem);
        eventMenu.addSeparator();
        eventMenu.add(searchItem);
        
        menuBar.add(fileMenu);
        menuBar.add(eventMenu);
        setJMenuBar(menuBar);
    }
    
    private void createCalendarPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Navigation panel
        JPanel navPanel = new JPanel(new FlowLayout());
        
        JButton prevMonthBtn = new JButton("◀ Previous Month");
        JButton nextMonthBtn = new JButton("Next Month ▶");
        JButton todayBtn = new JButton("Go to Today");
        
        monthYearLabel = new JLabel("", SwingConstants.CENTER);
        monthYearLabel.setFont(new Font("Arial", Font.BOLD, 18));
        
        prevMonthBtn.addActionListener(e -> {
            currentDate = currentDate.minusMonths(1);
            updateCalendar();
        });
        
        nextMonthBtn.addActionListener(e -> {
            currentDate = currentDate.plusMonths(1);
            updateCalendar();
        });
        
        todayBtn.addActionListener(e -> {
            currentDate = LocalDate.now();
            updateCalendar();
        });
        
        navPanel.add(prevMonthBtn);
        navPanel.add(monthYearLabel);
        navPanel.add(nextMonthBtn);
        navPanel.add(todayBtn);
        
        // Calendar grid
        calendarPanel = new JPanel(new GridLayout(0, 7, 5, 5));
        calendarPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        
        mainPanel.add(navPanel, BorderLayout.NORTH);
        mainPanel.add(new JScrollPane(calendarPanel), BorderLayout.CENTER);
        
        add(mainPanel, BorderLayout.CENTER);
    }
    
    private void createEventListPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder("Events"),
            BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        panel.setPreferredSize(new Dimension(350, 0));
        
        eventListModel = new DefaultListModel<>();
        eventList = new JList<>(eventListModel);
        eventList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        eventList.setFont(new Font("Monospaced", Font.PLAIN, 12));
        
        eventList.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent evt) {
                if (evt.getClickCount() == 2) {
                    showSelectedEventDetails();
                }
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(eventList);
        
        // Event list buttons
        JPanel buttonPanel = new JPanel(new GridLayout(1, 3, 5, 5));
        JButton viewBtn = new JButton("View Details");
        JButton deleteBtn = new JButton("Delete");
        JButton refreshBtn = new JButton("Refresh");
        
        viewBtn.addActionListener(e -> showSelectedEventDetails());
        deleteBtn.addActionListener(e -> deleteEvent());
        refreshBtn.addActionListener(e -> refreshData());
        
        buttonPanel.add(viewBtn);
        buttonPanel.add(deleteBtn);
        buttonPanel.add(refreshBtn);
        
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        add(panel, BorderLayout.EAST);
    }
    
    private void createControlPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JButton createEventBtn = new JButton("➕ Create New Event");
        JButton searchDateBtn = new JButton("🔍 Search by Date");
        JButton viewAllBtn = new JButton("📋 View All Events");
        JButton backupBtn = new JButton("💾 Backup");
        
        createEventBtn.addActionListener(e -> createEvent());
        searchDateBtn.addActionListener(e -> searchByDate());
        viewAllBtn.addActionListener(e -> showAllEvents());
        backupBtn.addActionListener(e -> backupEvents());
        
        createEventBtn.setFont(new Font("Arial", Font.BOLD, 14));
        searchDateBtn.setFont(new Font("Arial", Font.BOLD, 14));
        viewAllBtn.setFont(new Font("Arial", Font.BOLD, 14));
        backupBtn.setFont(new Font("Arial", Font.BOLD, 14));
        
        panel.add(createEventBtn);
        panel.add(searchDateBtn);
        panel.add(viewAllBtn);
        panel.add(backupBtn);
        
        add(panel, BorderLayout.SOUTH);
    }
    
    private void updateCalendar() {
        calendarPanel.removeAll();
        
        YearMonth yearMonth = YearMonth.from(currentDate);
        monthYearLabel.setText(yearMonth.getMonth() + " " + yearMonth.getYear());
        
        // Day headers
        String[] days = {"MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN"};
        for (String day : days) {
            JLabel label = new JLabel(day, SwingConstants.CENTER);
            label.setFont(new Font("Arial", Font.BOLD, 12));
            label.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
            label.setBackground(new Color(240, 240, 240));
            label.setOpaque(true);
            calendarPanel.add(label);
        }
        
        LocalDate firstDay = yearMonth.atDay(1);
        int startDay = (firstDay.getDayOfWeek().getValue() + 6) % 7; // Monday = 0
        
        // Empty cells for days before first day of month
        for (int i = 0; i < startDay; i++) {
            calendarPanel.add(new JLabel());
        }
        
        // Get all events including recurring ones
        List<Event> allEvents = calendarManager.getAllEventsWithRecurring(recurringManager);
        
        // Days of month
        for (int day = 1; day <= yearMonth.lengthOfMonth(); day++) {
            final LocalDate currentDay = yearMonth.atDay(day);
            JPanel dayPanel = createDayPanel(currentDay, allEvents);
            calendarPanel.add(dayPanel);
        }
        
        calendarPanel.revalidate();
        calendarPanel.repaint();
        updateEventList();
    }
    
    private JPanel createDayPanel(LocalDate date, List<Event> allEvents) {
        JPanel dayPanel = new JPanel(new BorderLayout());
        dayPanel.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        
        // Day number
        JLabel dayLabel = new JLabel(String.valueOf(date.getDayOfMonth()), SwingConstants.CENTER);
        dayLabel.setFont(new Font("Arial", Font.BOLD, 14));
        
        // Highlight today
        if (date.equals(LocalDate.now())) {
            dayPanel.setBackground(new Color(220, 240, 255));
            dayLabel.setForeground(Color.RED);
        } else {
            dayPanel.setBackground(Color.WHITE);
        }
        dayPanel.setOpaque(true);
        
        dayPanel.add(dayLabel, BorderLayout.NORTH);
        
        // Check for events on this day
        List<Event> dayEvents = calendarManager.searchByDate(date, recurringManager);
        
        if (!dayEvents.isEmpty()) {
            JPanel eventsPanel = new JPanel();
            eventsPanel.setLayout(new BoxLayout(eventsPanel, BoxLayout.Y_AXIS));
            eventsPanel.setBackground(new Color(255, 255, 240));
            eventsPanel.setOpaque(true);
            
            int displayCount = Math.min(dayEvents.size(), 3); // Show max 3 events
            for (int i = 0; i < displayCount; i++) {
                Event event = dayEvents.get(i);
                JLabel eventLabel = new JLabel("• " + event.getTitle());
                eventLabel.setFont(new Font("Arial", Font.PLAIN, 9));
                eventLabel.setForeground(Color.BLUE);
                eventsPanel.add(eventLabel);
            }
            
            if (dayEvents.size() > 3) {
                JLabel moreLabel = new JLabel("... " + (dayEvents.size() - 3) + " more");
                moreLabel.setFont(new Font("Arial", Font.ITALIC, 8));
                moreLabel.setForeground(Color.GRAY);
                eventsPanel.add(moreLabel);
            }
            
            dayPanel.add(eventsPanel, BorderLayout.CENTER);
            
            // Add click listener
            dayPanel.addMouseListener(new MouseAdapter() {
                public void mouseClicked(MouseEvent e) {
                    showDayEvents(date);
                }
                public void mouseEntered(MouseEvent e) {
                    dayPanel.setBorder(BorderFactory.createLineBorder(Color.BLUE, 2));
                }
                public void mouseExited(MouseEvent e) {
                    dayPanel.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
                }
            });
            dayPanel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }
        
        return dayPanel;
    }
    
    private void updateEventList() {
        eventListModel.clear();
        List<Event> allEvents = calendarManager.getAllEventsWithRecurring(recurringManager);
        
        // Sort by date
        allEvents.sort((e1, e2) -> e1.getStartDateTime().compareTo(e2.getStartDateTime()));
        
        // Add next 30 days of events
        LocalDate thirtyDaysLater = LocalDate.now().plusDays(30);
        for (Event event : allEvents) {
            if (event.getStartDateTime().toLocalDate().isBefore(thirtyDaysLater)) {
                String dateStr = event.getStartDateTime().toLocalDate().toString();
                String timeStr = event.getStartDateTime().toLocalTime().toString();
                String display = String.format("%-12s %-8s %-30s", 
                    dateStr, timeStr, event.getTitle());
                eventListModel.addElement(display);
            }
        }
        
        if (eventListModel.isEmpty()) {
            eventListModel.addElement("No upcoming events");
        }
    }
    
    private void createEvent() {
        EventDialog dialog = new EventDialog(this, calendarManager, recurringManager, conflictDetector, null);
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            refreshData();
            JOptionPane.showMessageDialog(this, "Event created successfully!");
        }
    }
    
    private void editEvent() {
        int selectedIndex = eventList.getSelectedIndex();
        if (selectedIndex == -1) {
            JOptionPane.showMessageDialog(this, "Please select an event to edit.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        List<Event> allEvents = calendarManager.getAllEventsWithRecurring(recurringManager);
        allEvents.sort((e1, e2) -> e1.getStartDateTime().compareTo(e2.getStartDateTime()));
        
        LocalDate thirtyDaysLater = LocalDate.now().plusDays(30);
        int actualIndex = 0;
        Event selectedEvent = null;
        
        for (Event event : allEvents) {
            if (event.getStartDateTime().toLocalDate().isBefore(thirtyDaysLater)) {
                if (actualIndex == selectedIndex) {
                    selectedEvent = event;
                    break;
                }
                actualIndex++;
            }
        }
        
        if (selectedEvent != null) {
            EventDialog dialog = new EventDialog(this, calendarManager, recurringManager, conflictDetector, selectedEvent);
            dialog.setVisible(true);
            if (dialog.isSaved()) {
                refreshData();
                JOptionPane.showMessageDialog(this, "Event updated successfully!");
            }
        }
    }
    
    private void deleteEvent() {
        int selectedIndex = eventList.getSelectedIndex();
        if (selectedIndex == -1) {
            JOptionPane.showMessageDialog(this, "Please select an event to delete.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        List<Event> allEvents = calendarManager.getAllEventsWithRecurring(recurringManager);
        allEvents.sort((e1, e2) -> e1.getStartDateTime().compareTo(e2.getStartDateTime()));
        
        LocalDate thirtyDaysLater = LocalDate.now().plusDays(30);
        int actualIndex = 0;
        Event selectedEvent = null;
        
        for (Event event : allEvents) {
            if (event.getStartDateTime().toLocalDate().isBefore(thirtyDaysLater)) {
                if (actualIndex == selectedIndex) {
                    selectedEvent = event;
                    break;
                }
                actualIndex++;
            }
        }
        
        if (selectedEvent != null) {
            int confirm = JOptionPane.showConfirmDialog(this, 
                "Delete event: " + selectedEvent.getTitle() + "?\nDate: " + selectedEvent.getStartDateTime().toLocalDate(),
                "Confirm Delete", 
                JOptionPane.YES_NO_OPTION);
            
            if (confirm == JOptionPane.YES_OPTION) {
                calendarManager.deleteEvent(selectedEvent.getEventId());
                refreshData();
                JOptionPane.showMessageDialog(this, "Event deleted successfully!");
            }
        }
    }
    
    private void showSelectedEventDetails() {
        int selectedIndex = eventList.getSelectedIndex();
        if (selectedIndex == -1) {
            JOptionPane.showMessageDialog(this, "Please select an event.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        List<Event> allEvents = calendarManager.getAllEventsWithRecurring(recurringManager);
        allEvents.sort((e1, e2) -> e1.getStartDateTime().compareTo(e2.getStartDateTime()));
        
        LocalDate thirtyDaysLater = LocalDate.now().plusDays(30);
        int actualIndex = 0;
        Event selectedEvent = null;
        
        for (Event event : allEvents) {
            if (event.getStartDateTime().toLocalDate().isBefore(thirtyDaysLater)) {
                if (actualIndex == selectedIndex) {
                    selectedEvent = event;
                    break;
                }
                actualIndex++;
            }
        }
        
        if (selectedEvent != null) {
            showEventDetails(selectedEvent);
        }
    }
    
    private void showEventDetails(Event event) {
        StringBuilder details = new StringBuilder();
        details.append("EVENT DETAILS\n");
        details.append("══════════════════════════════════════════\n\n");
        details.append("Title:       ").append(event.getTitle()).append("\n");
        details.append("Description: ").append(event.getDescription()).append("\n");
        details.append("Start:       ").append(event.getStartDateTime()).append("\n");
        details.append("End:         ").append(event.getEndDateTime()).append("\n");
        details.append("Event ID:    ").append(event.getEventId()).append("\n\n");
        
        // Check for recurring rule
        RecurringEvent recurringRule = recurringManager.getByEventId(event.getEventId());
        if (recurringRule != null) {
            details.append("↻ RECURRING EVENT\n");
            details.append("Interval:    Every ").append(recurringRule.getInterval()).append("\n");
            if (recurringRule.getTimes() > 0) {
                details.append("Repeat:      ").append(recurringRule.getTimes()).append(" times\n");
            } else if (recurringRule.getEndDate() != null) {
                details.append("Repeat until: ").append(recurringRule.getEndDate()).append("\n");
            }
        }
        
        JTextArea textArea = new JTextArea(details.toString());
        textArea.setEditable(false);
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(500, 300));
        
        JOptionPane.showMessageDialog(this, scrollPane, "Event Details", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void searchByDate() {
        String dateStr = JOptionPane.showInputDialog(this, 
            "Enter date to search (yyyy-MM-dd):", 
            LocalDate.now().toString());
        
        if (dateStr != null && !dateStr.trim().isEmpty()) {
            try {
                LocalDate date = LocalDate.parse(dateStr);
                List<Event> events = calendarManager.searchByDate(date, recurringManager);
                
                if (events.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "No events found on " + date);
                } else {
                    showEventsList("Events on " + date, events);
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Invalid date format. Please use yyyy-MM-dd", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void showAllEvents() {
        List<Event> events = calendarManager.getAllEventsWithRecurring(recurringManager);
        
        if (events.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No events found.");
        } else {
            showEventsList("All Events (" + events.size() + ")", events);
        }
    }
    
    private void showDayEvents(LocalDate date) {
        List<Event> events = calendarManager.searchByDate(date, recurringManager);
        
        if (events.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No events on " + date);
        } else {
            showEventsList("Events on " + date, events);
        }
    }
    
    private void showEventsList(String title, List<Event> events) {
        StringBuilder sb = new StringBuilder();
        sb.append(title).append("\n");
        sb.append("══════════════════════════════════════════\n\n");
        
        for (Event event : events) {
            sb.append("• ").append(event.getTitle()).append("\n");
            sb.append("  Time: ").append(event.getStartDateTime().toLocalTime())
              .append(" - ").append(event.getEndDateTime().toLocalTime()).append("\n");
            sb.append("  Date: ").append(event.getStartDateTime().toLocalDate()).append("\n");
            if (!event.getDescription().isEmpty()) {
                sb.append("  Desc: ").append(event.getDescription()).append("\n");
            }
            sb.append("  ID: ").append(event.getEventId()).append("\n\n");
        }
        
        JTextArea textArea = new JTextArea(sb.toString());
        textArea.setEditable(false);
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(600, 400));
        
        JOptionPane.showMessageDialog(this, scrollPane, title, JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void backupEvents() {
        try {
            int choice = JOptionPane.showConfirmDialog(this, 
                "Backup all events to 'backup.csv'?", 
                "Confirm Backup", 
                JOptionPane.YES_NO_OPTION);
            
            if (choice == JOptionPane.YES_OPTION) {
                backupManager.backup("backup.csv");
                JOptionPane.showMessageDialog(this, "Backup completed successfully!", "Backup", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Backup failed: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void restoreEvents() {
        try {
            int choice = JOptionPane.showConfirmDialog(this, 
                "Restore events from 'backup.csv'?\nCurrent events will be replaced.", 
                "Confirm Restore", 
                JOptionPane.YES_NO_CANCEL_OPTION);
            
            if (choice == JOptionPane.YES_OPTION) {
                backupManager.restore("backup.csv");
                refreshData();
                JOptionPane.showMessageDialog(this, "Restore completed successfully!", "Restore", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Restore failed: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void refreshData() {
        calendarManager = new CalendarManager(); // Reload events
        recurringManager.load();
        updateCalendar();
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                new MainGUI();
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(null, 
                    "Error starting application: " + e.getMessage(), 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}