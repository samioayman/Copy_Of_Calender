package view;

import model.Event;
import service.CalendarManager;
import service.RecurringManager;

import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

public class ViewController {

    private final CalendarManager calendarManager;
    private final RecurringManager recurringManager;
    private final CalendarView calendarView = new CalendarView();

    public ViewController(CalendarManager cm, RecurringManager rm) {
        this.calendarManager = cm;
        this.recurringManager = rm;
    }

    public void viewMonth(Scanner scanner) {
        System.out.print("Year: ");
        int year = Integer.parseInt(scanner.nextLine());

        System.out.print("Month: ");
        int month = Integer.parseInt(scanner.nextLine());

        List<Event> events = calendarManager.getAllEventsWithRecurring(recurringManager);
        calendarView.showMonthlyCalendar(year, month, events);
    }

    public void listAll() {
        List<Event> events = calendarManager.getAllEventsWithRecurring(recurringManager);
        if (events.isEmpty()) {
            System.out.println("No events.");
            return;
        }

        events.forEach(this::print);
    }

    public void searchByDate(Scanner scanner) {
        try {
            System.out.print("Date (yyyy-MM-dd): ");
            LocalDate date = LocalDate.parse(scanner.nextLine());

            List<Event> results = calendarManager.searchByDate(date, recurringManager);
            if (results.isEmpty()) {
                System.out.println("No events.");
                return;
            }

            results.forEach(this::print);
        } catch (Exception e) {
            System.out.println("Invalid date.");
        }
    }

    private void print(Event e) {
        System.out.println("ID: " + e.getEventId());
        System.out.println("Title: " + e.getTitle());
        System.out.println("Start: " + e.getStartDateTime());
        System.out.println("End: " + e.getEndDateTime());
        System.out.println();
    }
}