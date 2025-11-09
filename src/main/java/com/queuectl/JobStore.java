package com.queuectl;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class JobStore {
    // thread-safe maps/lists
    static final Map<String, Job> jobs = new ConcurrentHashMap<>(); // package-private for helper classes
    private static final List<Job> dlq = Collections.synchronizedList(new ArrayList<>());
    private static final Map<String, String> config = new ConcurrentHashMap<>();

    public static void enqueue(Job job) {
        jobs.put(job.id, job);
    }

    public static Job getNextPendingJobAndMarkProcessing() {
        for (Job j : jobs.values()) {
            synchronized (j) {
                if (Job.STATE_PENDING.equalsIgnoreCase(j.getState())) {
                    j.setState(Job.STATE_PROCESSING);
                    return j;
                }
            }
        }
        return null;
    }

    public static void completeJob(Job job) {
        job.setState(Job.STATE_COMPLETED);
    }

    public static void failJobToDlq(Job job) {
        job.setState(Job.STATE_FAILED);
        dlq.add(job);
    }

    public static void listJobs(String state) {
        System.out.println("=== Jobs in state: " + state + " ===");
        jobs.values().stream()
                .filter(j -> j.getState().equalsIgnoreCase(state))
                .forEach(System.out::println);
    }

    public static void printStatus() {
        long pending = jobs.values().stream().filter(j -> Job.STATE_PENDING.equals(j.getState())).count();
        long processing = jobs.values().stream().filter(j -> Job.STATE_PROCESSING.equals(j.getState())).count();
        long completed = jobs.values().stream().filter(j -> Job.STATE_COMPLETED.equals(j.getState())).count();
        long failed = jobs.values().stream().filter(j -> Job.STATE_FAILED.equals(j.getState())).count();
        System.out.println("=== Queue Status ===");
        System.out.println("Total: " + jobs.size());
        System.out.println("Pending: " + pending);
        System.out.println("Processing: " + processing);
        System.out.println("Completed: " + completed);
        System.out.println("Failed: " + failed);
        System.out.println("DLQ size: " + dlq.size());
    }

    public static void listDLQ() {
        System.out.println("=== DLQ ===");
        synchronized (dlq) {
            if (dlq.isEmpty()) System.out.println("(empty)");
            dlq.forEach(System.out::println);
        }
    }

    public static void retryDLQ(String id) {
        synchronized (dlq) {
            Iterator<Job> it = dlq.iterator();
            while (it.hasNext()) {
                Job j = it.next();
                if (j.id.equals(id)) {
                    it.remove();
                    j.setState(Job.STATE_PENDING);
                    jobs.put(j.id, j);
                    System.out.println("Retried job from DLQ: " + id);
                    return;
                }
            }
        }
        System.out.println("Job not found in DLQ: " + id);
    }

    public static void setConfig(String k, String v) {
        config.put(k, v);
        System.out.println("Config set: " + k + " = " + v);
    }

    public static void getConfig(String k) {
        System.out.println(k + " = " + config.getOrDefault(k, "(not set)"));
    }
}
