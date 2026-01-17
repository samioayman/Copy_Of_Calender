package view;

import service.BackupManager;
import service.CalendarManager;

public class BackupController {

    private final BackupManager backupManager;
    private final CalendarManager calendarManager;

    public BackupController(BackupManager bm, CalendarManager cm) {
        this.backupManager = bm;
        this.calendarManager = cm;
    }

    public void backup() {
        try {
            backupManager.backup("backup.csv");
            System.out.println("Backup completed.");
        } catch (Exception e) {
            System.out.println("Backup failed.");
        }
    }

    public void restore() {
        try {
            backupManager.restore("backup.csv");
            calendarManager.loadEvents();
            System.out.println("Restore completed.");
        } catch (Exception e) {
            System.out.println("Restore failed.");
        }
    }
}