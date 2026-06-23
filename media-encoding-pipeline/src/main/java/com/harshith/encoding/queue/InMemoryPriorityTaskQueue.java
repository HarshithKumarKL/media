package com.harshith.encoding.queue;

import com.harshith.encoding.core.EncodingJob;

import java.util.PriorityQueue;
import java.util.concurrent.atomic.AtomicLong;

/** Thread-safe in-memory priority queue: HIGH before NORMAL before LOW, FIFO within a level. */
public final class InMemoryPriorityTaskQueue implements TaskQueue {
    private final PriorityQueue<Task> heap = new PriorityQueue<>();
    private final AtomicLong seq = new AtomicLong();

    @Override public synchronized Task submit(EncodingJob job, Priority priority) {
        Task t = new Task("task-" + job.jobId(), job, priority, seq.getAndIncrement());
        heap.add(t);
        return t;
    }

    @Override public synchronized Task poll() { return heap.poll(); }

    @Override public synchronized int size() { return heap.size(); }
}
