package service;
import java.util.List;
import model.Event;

public class ConflictDetector {

    public boolean hasConflict(Event newEvent, List<Event> existingEvents) {
        for (Event event : existingEvents) {
            if (event == null) continue;
            if (eventsOverlap(newEvent, event)) {
                return true;
            }
        }
        return false;
    }

    private boolean eventsOverlap(Event e1, Event e2) {
        return e1.getStartDateTime().isBefore(e2.getEndDateTime()) &&
                e2.getStartDateTime().isBefore(e1.getEndDateTime());
    }
}