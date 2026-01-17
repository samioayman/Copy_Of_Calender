package view;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.util.List;
import model.Event;

public class CalendarView {
    public void showMonthlyCalendar(int year, int month, List<Event> events) {
        YearMonth ym = YearMonth.of(year, month);
        LocalDate firstDay = ym.atDay(1);

        System.out.println("\n" + ym.getMonth() + " " + year);
        System.out.println("Mon Tue Wed Thu Fri Sat Sun");

        int indent = firstDay.getDayOfWeek().getValue()%7; // Mon=1 ... Sun=7
        for (int i = 1; i < indent; i++) {
            System.out.print("    ");
        }

        for (int day = 1; day <= ym.lengthOfMonth(); day++) {
            boolean hasEvent = hasEventOnDay(events, year, month, day);

            if (hasEvent) {
                System.out.printf("%2d* ", day);
            } else {
                System.out.printf("%2d  ", day);
            }

            if ((day + indent - 1) % 7 == 0) {
                System.out.println();
            }
        }
        System.out.println();
        printEventDetails(events, year, month);;
    }
    private void printEventDetails(List<Event> events, int year, int month) {
        boolean found = false;

        System.out.println("\nEvents:");

        for (Event e : events) {
            int eventYear = e.getStartDateTime().getYear();
            int eventMonth = e.getStartDateTime().getMonthValue();

            if (eventYear == year && eventMonth == month) {
                LocalDateTime start = e.getStartDateTime();
                LocalDate date = start.toLocalDate();
                LocalTime time = start.toLocalTime();
                String title = e.getTitle();

                System.out.print("- ");
                System.out.print(date);
                System.out.print(" ");
                System.out.print(time);
                System.out.print(" | ");
                System.out.println(title);

                found = true;
            }
        }

        if (!found) {
            System.out.println("No events this month.");
        }
    }

    private boolean hasEventOnDay(List<Event> events, int year, int month, int day) {
        for (Event e : events) {
            int eventYear = e.getStartDateTime().getYear();
            int eventMonth = e.getStartDateTime().getMonthValue();
            int eventDay = e.getStartDateTime().getDayOfMonth();

            if (eventYear == year && eventMonth == month && eventDay == day) {
                return true;
            }
        }
        return false;
    }
}
