package view;

import model.RecurringEvent;
import service.RecurringManager;

import java.time.LocalDate;
import java.util.Scanner;

public class RecurringController {

    private final RecurringManager recurringManager;

    public RecurringController(RecurringManager rm) {
        this.recurringManager = rm;
    }

    public void createRecurring(Scanner scanner, int eventId) {
        String interval;
        while (true) {
            System.out.print("Interval (1d, 1w, 1m): ");
            interval = scanner.nextLine();
            if (interval.matches("\\d+[dwm]")) break;
            System.out.println("Invalid format.");
        }

        System.out.print("Repeat times (0 = until date): ");
        int times = Integer.parseInt(scanner.nextLine());

        LocalDate endDate = null;
        if (times == 0) {
            System.out.print("Repeat until (yyyy-MM-dd): ");
            endDate = LocalDate.parse(scanner.nextLine());
        }

        recurringManager.add(new RecurringEvent(eventId, interval, times, endDate));
    }
}
