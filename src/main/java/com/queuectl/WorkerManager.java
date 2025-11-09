package com.queuectl;

import java.util.ArrayList;
import java.util.List;

public class WorkerManager {
    private static final WorkerManager INSTANCE = new WorkerManager();
    public static WorkerManager getInstance() { return INSTANCE; }

    private final List<Thread> threads = new ArrayList<>();
    private final List<Worker> workers = new ArrayList<>();

    public synchronized void start(int count) {
        for (int i = 0; i < count; i++) {
            int id = threads.size() + 1;
            Worker w = new Worker(id);
            Thread t = new Thread(w, "worker-" + id);
            workers.add(w);
            threads.add(t);
            t.start();
        }
        System.out.println("Started " + count + " worker(s)");
    }

    public synchronized void stop() {
        for (Worker w : workers) w.stop();
        for (Thread t : threads) t.interrupt();
        workers.clear();
        threads.clear();
        System.out.println("Stopped all workers");
    }
}
