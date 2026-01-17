package service;

import java.io.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import model.Event;
import model.RecurringEvent;

public class CalendarManager {

    private List<Event> events = new ArrayList<>();
    private final String EVENT_FILE = "events" + File.separator + "events.csv";

    public CalendarManager() {
        loadEvents();
    }

    public void loadEvents() {
        events.clear();
        File file = new File(EVENT_FILE);
        if (!file.exists()) {
            return;
        }
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                Event event = Event.fromCsv(line);
                if (event != null) {
                    events.add(event);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void saveEvents() {
        try {
            File file = new File(EVENT_FILE);
            File parent = file.getParentFile();
            if (parent != null && !parent.exists()) {
                parent.mkdirs();
            }

            try (BufferedWriter bw = new BufferedWriter(new FileWriter(EVENT_FILE))) {
                for (Event event : events) {
                    if (event == null) continue;
                    bw.write(event.toCsv());
                    bw.newLine();
                }
            }

        }catch (IOException e) {
            e.printStackTrace();
        }

    }

    public int getNextEventId() {
        int maxId = 0;

        for (Event event : events) {
            if (event == null) continue;
            if (event.getEventId() > maxId) {
                maxId = event.getEventId();
            }
        }

        return maxId + 1;
    }

    public void addEvent(Event event) {
        events.add(event);
        saveEvents();
    }

    public void deleteEvent(int eventId) {
        for (int i = 0; i < events.size(); i++) {
            Event event = events.get(i);

            if (event.getEventId() == eventId) {
                events.remove(i);
                break;
            }
        }

        saveEvents();
    }

    public Event findEventById(int eventId) {
        for (Event event: events) {
            if (event.getEventId() == eventId) {
                return event;
            }
        }
        return null;
    }

    public List<Event> getAllEvents() {
        return events;
    }

    public boolean updateEvent(int id, String newTitle, String newDesc, LocalDateTime newStart, LocalDateTime newEnd) {
        for (Event event: events) {
            if (event.getEventId() == id) {
                event.setTitle(newTitle);
                event.setDescription(newDesc);
                event.setStartDateTime(newStart);
                event.setEndDateTime(newEnd);
                saveEvents();
                return true;
            }
        }
        return false;
    }

    public List<Event> getAllEventsWithRecurring(RecurringManager recurringManager) {

        List<Event> results = new ArrayList<>(events);

        for (RecurringEvent rule : recurringManager.getAll()) {

            Event baseEvent = findEventById(rule.getEventId());
            if (baseEvent == null) {
                continue;
            }

            LocalDateTime currentStart = baseEvent.getStartDateTime();
            LocalDateTime currentEnd   = baseEvent.getEndDateTime();

            int repeatCount = 0;

            while (true) {

                currentStart = addInterval(currentStart, rule.getInterval());
                currentEnd   = addInterval(currentEnd, rule.getInterval());

                if (rule.getTimes() > 0) {
                    repeatCount++;
                    if (repeatCount > rule.getTimes()) {
                        break;
                    }
                }


                if (rule.getEndDate() != null) {
                    if (currentStart.toLocalDate().isAfter(rule.getEndDate())) {
                        break;
                    }
                }

                Event nextOccurrence = new Event(baseEvent.getEventId(),baseEvent.getTitle(),baseEvent.getDescription(),currentStart,currentEnd);

                results.add(nextOccurrence);

                // safety
                if (repeatCount > 1000) {
                    break;
                }
            }
        }

        return results;
    }

    private LocalDateTime addInterval(LocalDateTime dateTime, String interval) {

        if (interval == null || interval.length() < 2) {
            return dateTime;
        }

        String numberPart = interval.substring(0, interval.length() - 1);
        char unit = interval.charAt(interval.length() - 1);

        int amount;
        try {
            amount = Integer.parseInt(numberPart);
        } catch (Exception e) {
            return dateTime;
        }

        if (unit == 'd') {
            return dateTime.plusDays(amount);
        }
        if (unit == 'w') {
            return dateTime.plusWeeks(amount);
        }
        if (unit == 'm') {
            return dateTime.plusMonths(amount);
        }

        return dateTime;
    }

    public List<Event> searchByDate(LocalDate date, RecurringManager recurringManager) {

        List<Event> results = new ArrayList<>();

        for (Event event : getAllEventsWithRecurring(recurringManager)) {
            LocalDate eventDate = event.getStartDateTime().toLocalDate();
            if (eventDate.equals(date)) {
                results.add(event);
            }
        }

        return results;
    }

}
