package com.queuectl;

public class Worker implements Runnable {
    private final int id;
    private volatile boolean running = true;

    public Worker(int id) { this.id = id; }

    public void stop() { running = false; }

    @Override
    public void run() {
        System.out.println("Worker-" + id + " started");
        while (running && !Thread.currentThread().isInterrupted()) {
            Job job = JobStore.getNextPendingJobAndMarkProcessing();
            if (job != null) {
                System.out.println("Worker-" + id + " picked job: " + job.id + " command: " + job.command);
                try {
                    // Simulate execution time
                    Thread.sleep(1000);
                    // For demo, treat command containing "fail" as failed job
                    if (job.command.toLowerCase().contains("fail")) {
                        throw new RuntimeException("Simulated failure for job " + job.id);
                    }
                    JobStore.completeJob(job);
                    System.out.println("Worker-" + id + " completed job: " + job.id);
                } catch (Exception e) {
                    System.out.println("Worker-" + id + " failed job: " + job.id + " -> " + e.getMessage());
                    JobStore.failJobToDlq(job);
                }
            } else {
                try { Thread.sleep(500); } catch (InterruptedException ignored) { break; }
            }
        }
        System.out.println("Worker-" + id + " stopped");
    }
}
