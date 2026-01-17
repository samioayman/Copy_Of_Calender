package service;

import java.io.*;
import java.util.*;
import model.RecurringEvent;

public class RecurringManager {

    private final String FILE = "events" + File.separator + "recurrent.csv";
    private List<RecurringEvent> rules = new ArrayList<>();

    public RecurringManager() {
        load();
    }

    public void load() {
        rules.clear();
        File file = new File(FILE);
        if (!file.exists()) return;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                RecurringEvent rule = RecurringEvent.fromCsv(line);
                if (rule != null) {
                    rules.add(rule);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void save() {
        try {
            File f = new File(FILE);
            f.getParentFile().mkdirs();

            BufferedWriter bw = new BufferedWriter(new FileWriter(f));
            for (RecurringEvent r : rules) {
                bw.write(r.toCsv());
                bw.newLine();
            }
            bw.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void add(RecurringEvent r) {
        rules.add(r);
        save();
    }
    
    public void remove(int eventId) {
        rules.removeIf(r -> r.getEventId() == eventId);
        save();
    }

    public RecurringEvent getByEventId(int id) {
        for (RecurringEvent r : rules) {
            if (r.getEventId() == id) return r;
        }
        return null;
    }

    public List<RecurringEvent> getAll() {
        return rules;
    }
}