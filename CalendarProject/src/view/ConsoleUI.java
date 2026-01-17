package view;

import service.*;
import java.util.Scanner;

public class ConsoleUI {

    private final Scanner scanner = new Scanner(System.in);

    private final EventController eventController;
    private final ViewController viewController;
    private final RecurringController recurringController;
    private final BackupController backupController;

    public ConsoleUI() {
        CalendarManager calendarManager = new CalendarManager();
        RecurringManager recurringManager = new RecurringManager();
        BackupManager backupManager = new BackupManager();
        ConflictDetector conflictDetector = new ConflictDetector();

        this.recurringController = new RecurringController(recurringManager);
        this.eventController = new EventController(calendarManager, recurringManager, conflictDetector);
        this.viewController = new ViewController(calendarManager, recurringManager);
        this.backupController = new BackupController(backupManager, calendarManager);
    }

    public void start() {
        boolean running = true;

        while (running) {
            showMenu();
            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    eventController.create(scanner, recurringController);
                    break;
                case "2":
                    viewController.viewMonth(scanner);
                    break;
                case "3":
                    viewController.listAll();
                    break;
                case "4":
                    viewController.searchByDate(scanner);
                    break;
                case "5":
                    eventController.edit(scanner);
                    break;
                case "6":
                    eventController.delete(scanner);
                    break;
                case "7":
                    backupController.backup();
                    break;
                case "8":
                    backupController.restore();
                    break;
                case "0":
                    running = false;
                    break;
                default:
                    System.out.println("Invalid choice");
            }
        }

        System.out.println("Thank you.");
    }

    private void showMenu() {
        System.out.println("\n=== Calendar Application ===");
        System.out.println("1. Create Event");
        System.out.println("2. View Monthly Calendar");
        System.out.println("3. View All Events");
        System.out.println("4. Search Events By Date");
        System.out.println("5. Edit Event");
        System.out.println("6. Delete Event");
        System.out.println("7. Backup Events");
        System.out.println("8. Restore Events");
        System.out.println("0. Exit");
        System.out.print("Choose: ");
    }
}
