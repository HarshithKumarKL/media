package com.harshith.encoding.queue;

import com.harshith.encoding.core.EncodingJob;

/** A prioritized, ordered unit of scheduling wrapping an EncodingJob. */
public final class Task implements Comparable<Task> {
    private final String taskId;
    private final EncodingJob job;
    private final Priority priority;
    private final long sequence; // tie-breaker preserving submit order (FIFO within a priority)

    public Task(String taskId, EncodingJob job, Priority priority, long sequence) {
        this.taskId = taskId;
        this.job = job;
        this.priority = priority;
        this.sequence = sequence;
    }

    public String taskId() { return taskId; }
    public EncodingJob job() { return job; }
    public Priority priority() { return priority; }
    public long sequence() { return sequence; }

    @Override public int compareTo(Task other) {
        int byPriority = Integer.compare(priority.weight(), other.priority.weight());
        return byPriority != 0 ? byPriority : Long.compare(sequence, other.sequence);
    }

    @Override public String toString() { return taskId + " [" + priority + "]"; }
}
