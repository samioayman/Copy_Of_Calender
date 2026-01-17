package view;

import model.Event;
import service.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Scanner;

public class EventController {

    private final CalendarManager calendarManager;
    private final RecurringManager recurringManager;
    private final ConflictDetector conflictDetector;

    private final DateTimeFormatter formatter =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public EventController(CalendarManager cm, RecurringManager rm, ConflictDetector cd) {
        this.calendarManager = cm;
        this.recurringManager = rm;
        this.conflictDetector = cd;
    }

    public void create(Scanner scanner, RecurringController recurringController) {
        try {
            int id = calendarManager.getNextEventId();
            System.out.println("Event ID: " + id);

            System.out.print("Title: ");
            String title = scanner.nextLine();

            System.out.print("Description: ");
            String desc = scanner.nextLine();

            System.out.print("Start (yyyy-MM-dd HH:mm): ");
            LocalDateTime start = LocalDateTime.parse(scanner.nextLine(), formatter);

            System.out.print("End (yyyy-MM-dd HH:mm): ");
            LocalDateTime end = LocalDateTime.parse(scanner.nextLine(), formatter);

            Event event = new Event(id, title, desc, start, end);

            List<Event> all = calendarManager.getAllEventsWithRecurring(recurringManager);
            if (conflictDetector.hasConflict(event, all)) {
                System.out.println("This event conflicts with another event.");
                return;
            }

            calendarManager.addEvent(event);

            System.out.print("Repeat? (y/n): ");
            if (scanner.nextLine().equalsIgnoreCase("y")) {
                recurringController.createRecurring(scanner, id);
            }

            System.out.println("Event created.");

        } catch (Exception e) {
            System.out.println("Failed to create event.");
        }
    }

    public void delete(Scanner scanner) {
        System.out.print("Event ID to delete: ");
        int id = Integer.parseInt(scanner.nextLine());

        calendarManager.deleteEvent(id);
        calendarManager.saveEvents();
        System.out.println("Event deleted.");
    }

    public void edit(Scanner scanner) {
        System.out.print("Event ID: ");
        int id = Integer.parseInt(scanner.nextLine());

        Event event = calendarManager.findEventById(id);
        if (event == null) {
            System.out.println("Event not found.");
            return;
        }

        System.out.print("New title (" + event.getTitle() + "): ");
        String title = scanner.nextLine();
        if (title.isEmpty()) title = event.getTitle();

        System.out.print("New desc (" + event.getDescription() + "): ");
        String desc = scanner.nextLine();
        if (desc.isEmpty()) desc = event.getDescription();

        System.out.print("New start (" + event.getStartDateTime().format(formatter) + "): ");
        String s = scanner.nextLine();
        LocalDateTime start = s.isEmpty() ? event.getStartDateTime() : LocalDateTime.parse(s, formatter);

        System.out.print("New end (" + event.getEndDateTime().format(formatter) + "): ");
        String e = scanner.nextLine();
        LocalDateTime end = e.isEmpty() ? event.getEndDateTime() : LocalDateTime.parse(e, formatter);

        calendarManager.updateEvent(id, title, desc, start, end);
        System.out.println("Event updated.");
    }
}