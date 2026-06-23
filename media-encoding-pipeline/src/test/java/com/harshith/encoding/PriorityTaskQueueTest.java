package com.harshith.encoding;

import com.harshith.encoding.core.EncodingJob;
import com.harshith.encoding.queue.InMemoryPriorityTaskQueue;
import com.harshith.encoding.queue.Priority;
import com.harshith.encoding.queue.Task;
import com.harshith.encoding.queue.TaskQueue;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PriorityTaskQueueTest {
    private static EncodingJob job(String id) { return new EncodingJob(id, "file:///" + id); }

    @Test void higherPriorityIsScheduledFirst() {
        TaskQueue q = new InMemoryPriorityTaskQueue();
        q.submit(job("low"), Priority.LOW);
        q.submit(job("high"), Priority.HIGH);
        q.submit(job("normal"), Priority.NORMAL);

        assertEquals("high", q.poll().job().jobId());
        assertEquals("normal", q.poll().job().jobId());
        assertEquals("low", q.poll().job().jobId());
        assertNull(q.poll());
    }

    @Test void fifoWithinSamePriority() {
        TaskQueue q = new InMemoryPriorityTaskQueue();
        q.submit(job("a"), Priority.NORMAL);
        q.submit(job("b"), Priority.NORMAL);
        q.submit(job("c"), Priority.NORMAL);

        Task first = q.poll(), second = q.poll(), third = q.poll();
        assertEquals("a", first.job().jobId());
        assertEquals("b", second.job().jobId());
        assertEquals("c", third.job().jobId());
    }
}
