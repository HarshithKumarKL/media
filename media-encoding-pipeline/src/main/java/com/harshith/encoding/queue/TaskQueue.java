package com.harshith.encoding.queue;

import com.harshith.encoding.core.EncodingJob;

/** Priority scheduling queue for encoding work. */
public interface TaskQueue {
    Task submit(EncodingJob job, Priority priority);
    /** Returns the highest-priority task, or null if empty. */
    Task poll();
    int size();
}
