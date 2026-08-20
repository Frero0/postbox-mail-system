package service;

import dataAccess.SessionDataAccess;
import model.Console;

public class StartupService {
    SessionDataAccess sessionDataAccess;
    WorkloadManager workloadManager;

    /**
     * Load different component of the program
     */
    public StartupService() {
        sessionDataAccess = new SessionDataAccess();
        sessionDataAccess.loadAvailableEmail();
        workloadManager = WorkloadManager.getInstance();
        Console.getInstance().writeToConsole("Startup complete.");
    }

    public WorkloadManager getWorkloadManager() {
        return workloadManager;
    }
}
