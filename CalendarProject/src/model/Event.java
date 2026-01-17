package model;

import java.time.LocalDateTime;

public class Event {

    private int eventId;
    private String title;
    private String description;
    private LocalDateTime startDateTime;
    private LocalDateTime endDateTime;

    public Event() {
        this.eventId = 0;
        this.title = "Untitled Event";
        this.description = " ";
        this.startDateTime = LocalDateTime.now();
        this.endDateTime = LocalDateTime.now();
    }

    public Event(int eventId, String title, String description,
                 LocalDateTime startDateTime, LocalDateTime endDateTime) {

        this.eventId = eventId;
        this.title = title;
        this.description = description;
        this.startDateTime = startDateTime;
        this.endDateTime = endDateTime;
    }

    // getters & setters
    public int getEventId() { return eventId; }
    public void setEventId(int eventId) { this.eventId = eventId; }

    public String getTitle() { return title; }
    public void setTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Event title cannot be null or empty");
        }
        this.title = title;
    }
    // getters & setters
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public LocalDateTime getStartDateTime() { return startDateTime; }
    public void setStartDateTime(LocalDateTime startDateTime) {
        if (startDateTime == null) {
            throw new IllegalArgumentException("Start time cannot be null");
        }
        this.startDateTime = startDateTime;
    }

    public LocalDateTime getEndDateTime() { return endDateTime; }
    public void setEndDateTime(LocalDateTime endDateTime) {
        if (endDateTime == null || endDateTime.isBefore(startDateTime)) {
            throw new IllegalArgumentException("End time must be after start time");
        }
        this.endDateTime = endDateTime;
    }

    // CSV serialization
    public String toCsv() {
        return eventId + "," + title + "," + description + "," +
                startDateTime + "," + endDateTime;
    }

    // CSV parsing
    public static Event fromCsv(String line) {
        String[] parts = line.split(",");

        if (parts.length < 5 || !parts[0].matches("\\d+")) {
            return null;}

        try {
            int id = Integer.parseInt(parts[0]);
            String title = parts[1];
            String description = parts[2];
            LocalDateTime start = LocalDateTime.parse(parts[3]);
            LocalDateTime end = LocalDateTime.parse(parts[4]);

            return new Event(id, title, description, start, end);
        } catch (Exception e) {
            return null; 
        }
    }
}
