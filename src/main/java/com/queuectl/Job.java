package com.queuectl;

public class Job {
    public static final String STATE_PENDING = "pending";
    public static final String STATE_PROCESSING = "processing";
    public static final String STATE_COMPLETED = "completed";
    public static final String STATE_FAILED = "failed";

    public final String id;
    public final String command;
    private String state;

    public Job(String id, String command, String state) {
        this.id = id;
        this.command = command;
        this.state = state;
    }

    public synchronized String getState() { return state; }
    public synchronized void setState(String newState) { this.state = newState; }

    @Override
    public String toString() {
        return "Job{id='" + id + "', command='" + command + "', state='" + state + "'}";
    }
}
