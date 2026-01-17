package model;

import java.time.LocalDate;

public class RecurringEvent {
    private int eventId;
    private String interval; // "1d", "1w", "2w", "1m"
    private int times;       // 0 if use endDate
    private LocalDate endDate;

    public RecurringEvent(int eventId, String interval, int times, LocalDate endDate) {
        this.eventId = eventId;
        this.interval = interval;
        this.times = times;
        this.endDate = endDate;
    }

    public int getEventId() { return eventId; }
    public String getInterval() { return interval; }
    public int getTimes() { return times; }
    public LocalDate getEndDate() { return endDate; }

    public String toCsv() {
        return eventId + "," + interval + "," + times + "," +
                (endDate == null ? "0" : endDate);
    }

    public static RecurringEvent fromCsv(String line) {
        String[] p = line.split(",");
        int id = Integer.parseInt(p[0]);
        String interval = p[1];
        int times = Integer.parseInt(p[2]);
        LocalDate end = p[3].equals("0") ? null : LocalDate.parse(p[3]);

        return new RecurringEvent(id, interval, times, end);
    }
}
