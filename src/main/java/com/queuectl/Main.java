package com.queuectl;

import java.util.Arrays;

public class Main {
    public static void main(String[] args) {
        if (args.length == 0) {
            printHelp();
            return;
        }

        String cmd = args[0].toLowerCase();
        try {
            switch (cmd) {
                case "enqueue":
                    // Usage: enqueue <id> <command...>
                    if (args.length < 3) {
                        System.out.println("Usage: enqueue <id> <command...>");
                        return;
                    }
                    String id = args[1];
                    String command = String.join(" ", Arrays.copyOfRange(args, 2, args.length));
                    JobStore.enqueue(new Job(id, command, Job.STATE_PENDING));
                    System.out.println("Enqueued job: " + id);
                    break;

                case "worker":
                    // worker start [count] | worker stop
                    if (args.length < 2) {
                        System.out.println("Usage: worker start [count] | worker stop");
                        return;
                    }
                    String sub = args[1].toLowerCase();
                    if ("start".equals(sub)) {
                        int c = 1;
                        if (args.length >= 3) {
                            try { c = Integer.parseInt(args[2]); } catch (NumberFormatException e) { System.out.println("Invalid count, using 1"); }
                        }
                        WorkerManager.getInstance().start(c);
                    } else if ("stop".equals(sub)) {
                        WorkerManager.getInstance().stop();
                    } else {
                        System.out.println("Unknown worker command: " + sub);
                    }
                    break;

                case "status":
                    JobStore.printStatus();
                    break;

                case "list":
                    if (args.length < 2) {
                        System.out.println("Usage: list <state>");
                        return;
                    }
                    JobStore.listJobs(args[1]);
                    break;

                case "dlq":
                    if (args.length < 2) {
                        System.out.println("Usage: dlq list | dlq retry <id>");
                        return;
                    }
                    if ("list".equalsIgnoreCase(args[1])) {
                        JobStore.listDLQ();
                    } else if ("retry".equalsIgnoreCase(args[1])) {
                        if (args.length < 3) { System.out.println("Usage: dlq retry <id>"); return; }
                        JobStore.retryDLQ(args[2]);
                    } else {
                        System.out.println("Unknown dlq command: " + args[1]);
                    }
                    break;

                case "config":
                    if (args.length < 2) {
                        System.out.println("Usage: config set <k> <v> | config get <k>");
                        return;
                    }
                    String action = args[1].toLowerCase();
                    if ("set".equals(action)) {
                        if (args.length < 4) { System.out.println("Usage: config set <k> <v>"); return; }
                        JobStore.setConfig(args[2], args[3]);
                    } else if ("get".equals(action)) {
                        if (args.length < 3) { System.out.println("Usage: config get <k>"); return; }
                        JobStore.getConfig(args[2]);
                    } else {
                        System.out.println("Unknown config action: " + action);
                    }
                    break;

                default:
                    System.out.println("Unknown command: " + cmd);
                    printHelp();
            }
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void printHelp() {
        System.out.println("""
            queuectl - simple queue demo (no external deps)

            Usage:
              enqueue <id> <command...>    Add a job (id and full command string)
              worker start [count]         Start N worker threads (default 1)
              worker stop                  Stop all workers
              status                       Show queue status
              list <state>                 List jobs by state (pending/processing/completed/failed)
              dlq list                     Show dead-letter queue
              dlq retry <id>               Retry a job from DLQ
              config set <k> <v>           Set config
              config get <k>               Get config
            """);
    }
}
