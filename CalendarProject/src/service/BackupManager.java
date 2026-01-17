package service;

import java.io.*;

public class BackupManager {

    private final String EVENT_FILE = "events" + File.separator + "events.csv";
    private final String RECURRENT_FILE = "events" + File.separator + "recurrent.csv";

    public void backup(String backupPath) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(backupPath))) {

            writer.write("EVENTS");
            writer.newLine();
            copyToWriter(EVENT_FILE, writer);

            writer.write("RECURRENT");
            writer.newLine();
            copyToWriter(RECURRENT_FILE, writer);
        }
    }

    public void restore(String backupPath) throws IOException {
        try (BufferedReader reader = new BufferedReader(new FileReader(backupPath))) {

            File eventFile = new File(EVENT_FILE);
            File recurrentFile = new File(RECURRENT_FILE);

            eventFile.getParentFile().mkdirs();

            BufferedWriter eventWriter = new BufferedWriter(new FileWriter(eventFile));
            BufferedWriter recurrentWriter = new BufferedWriter(new FileWriter(recurrentFile));

            BufferedWriter current = null;
            String line;

            while ((line = reader.readLine()) != null) {

                if (line.equals("EVENTS")) {
                    current = eventWriter;
                    continue;
                }

                if (line.equals("RECURRENT")) {
                    current = recurrentWriter;
                    continue;
                }

                if (current != null && !line.trim().isEmpty()) {
                    current.write(line);
                    current.newLine();
                }
            }

            eventWriter.close();
            recurrentWriter.close();
        }
    }

    private void copyToWriter(String filePath, BufferedWriter writer) throws IOException {
        File file = new File(filePath);
        if (!file.exists()) return;

        BufferedReader reader = new BufferedReader(new FileReader(file));
        String line;
        while ((line = reader.readLine()) != null) {
            writer.write(line);
            writer.newLine();
        }
        reader.close();
    }
}