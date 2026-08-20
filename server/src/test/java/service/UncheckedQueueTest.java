package service;

import model.Mail;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UncheckedQueueTest {
    private final UncheckedQueue queue = UncheckedQueue.getInstance();

    @BeforeEach
    void resetQueue() {
        queue.clear();
    }

    @Test
    void preservesFirstInFirstOutOrder() throws InterruptedException {
        Mail first = new Mail();
        first.setSubject("first");
        Mail second = new Mail();
        second.setSubject("second");

        assertTrue(queue.offer(first));
        assertTrue(queue.offer(second));
        assertSame(first, queue.take());
        assertSame(second, queue.take());
        assertTrue(queue.isEmpty());
    }

    @Test
    void exposesCurrentQueueSize() {
        assertTrue(queue.offer(new Mail()));
        assertEquals(1, queue.size());
    }
}
