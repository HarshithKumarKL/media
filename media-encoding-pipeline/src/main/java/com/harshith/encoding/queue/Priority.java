package com.harshith.encoding.queue;

/** Scheduling priority for encoding tasks (lower weight = scheduled first). */
public enum Priority {
    HIGH(0), NORMAL(1), LOW(2);
    private final int weight;
    Priority(int weight) { this.weight = weight; }
    public int weight() { return weight; }
}
