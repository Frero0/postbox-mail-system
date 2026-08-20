package service;

import utils.Constants;
import model.Mail;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

/**
 * Queue of the email to be checked
 */
public class UncheckedQueue {

    //BlockingQueue can be shared between thread without explicit synchronization
    private final BlockingQueue<Mail> uncheckedQueue;

    private static UncheckedQueue instance = null;

    private UncheckedQueue() {
        uncheckedQueue = new ArrayBlockingQueue<>(Constants.BLOCKING_QUEUE_CAPACITY);
    }

    public static synchronized UncheckedQueue getInstance() {
        if (instance == null) {
            instance = new UncheckedQueue();
        }
        return instance;
    }

    /**
     * Check if the unchecked queue is empty
     * @return true if empty false instead
     */
    public boolean isEmpty() {
        return uncheckedQueue.isEmpty();
    }

    /**
     * Add the email in the unchecked queue
     * @param mail Mail to be added
     */
    public boolean offer(Mail mail) {
        return uncheckedQueue.offer(mail);
    }

    /**
     * Add the email in the unchecked queue
     * @param mail Mail to be added
     */
    public  void put(Mail mail) {
        uncheckedQueue.add(mail);
    }

    /**
     * Retrieves and removes the head of this queue, waiting if necessary until an element becomes available.
     * @return Mail at the head of the queue
     * @throws InterruptedException
     */
    public Mail take() throws InterruptedException {
        return uncheckedQueue.take();
    }

    /**
     * Retrieves and removes the head of this queue, or returns null if this queue is empty.
     * @return Mail at the head of the queue
     */
    public Mail poll() {
        return uncheckedQueue.poll();
    }

    public int size() {
        return uncheckedQueue.size();
    }

    void clear() {
        uncheckedQueue.clear();
    }
}
