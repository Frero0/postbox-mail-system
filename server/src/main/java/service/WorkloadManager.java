package service;

import model.Console;
import org.tinylog.Logger;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/** Owns every background service and provides one deterministic shutdown path. */
public final class WorkloadManager {
    private static WorkloadManager instance;

    private final LoginLogoutService loginService = new LoginLogoutService();
    private final MailReceiver mailReceiver = new MailReceiver();
    private final MailDeletion mailDeletion = new MailDeletion();
    private final PingService pingService = new PingService();
    private final ExecutorService networkServices = Executors.newFixedThreadPool(4, namedFactory("network"));
    private final ExecutorService pipelineWorkers = Executors.newFixedThreadPool(2, namedFactory("pipeline"));
    private volatile boolean running = true;

    private WorkloadManager() {
        networkServices.submit(loginService);
        networkServices.submit(mailReceiver);
        networkServices.submit(mailDeletion);
        networkServices.submit(pingService);

        pipelineWorkers.submit(() -> runPipeline(new MailDigester()));
        pipelineWorkers.submit(() -> runPipeline(new MailSender()));
        Console.getInstance().writeToConsole("Network services are online");
    }

    public static synchronized WorkloadManager getInstance() {
        if (instance == null) {
            instance = new WorkloadManager();
        }
        return instance;
    }

    private void runPipeline(Runnable worker) {
        while (running && !Thread.currentThread().isInterrupted()) {
            worker.run();
        }
    }

    public synchronized void shutdown() {
        if (!running) {
            return;
        }
        running = false;
        loginService.shutdown();
        mailReceiver.shutdown();
        mailDeletion.shutdown();
        pingService.shutdown();
        networkServices.shutdownNow();
        pipelineWorkers.shutdownNow();
        awaitTermination(networkServices);
        awaitTermination(pipelineWorkers);
        Console.getInstance().writeToConsole("Server stopped cleanly");
        Logger.info("WorkloadManager shutdown complete");
        instance = null;
    }

    private void awaitTermination(ExecutorService executor) {
        try {
            if (!executor.awaitTermination(2, TimeUnit.SECONDS)) {
                Logger.warn("A server executor did not terminate within the timeout");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private static ThreadFactory namedFactory(String group) {
        AtomicInteger sequence = new AtomicInteger();
        return task -> {
            Thread thread = new Thread(task, "postbox-" + group + "-" + sequence.incrementAndGet());
            thread.setDaemon(true);
            return thread;
        };
    }
}
