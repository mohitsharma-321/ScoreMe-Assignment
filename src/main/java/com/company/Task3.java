package com.company;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class Task3 {

    // FIX: Replaced plain `int` with AtomicInteger to make increment thread-safe.
    //      Original code allowed race conditions where concurrent threads could read the same value,
    //      each add 1 and write back the same result which loses increment
    private AtomicInteger processedCount = new AtomicInteger(0);

    public void process(List<StatementRecord> records) {
        ExecutorService executor = Executors.newFixedThreadPool(10);
        for (StatementRecord record : records) {
            executor.submit(() -> {
                processRecord(record);
                // FIX: Used incrementAndGet() which is a single atomic CAS operation.
                processedCount.incrementAndGet();
            });
        }
        executor.shutdown();
        try {
            executor.awaitTermination(5, TimeUnit.MINUTES);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public int getProcessedCount() {
        // FIX: Return the int value from the AtomicInteger.
        return processedCount.get();
    }

    // code written so it can compile successfully
    static class StatementRecord {}

    private void processRecord(StatementRecord record) {
        // production logic unchanged
    }
}
