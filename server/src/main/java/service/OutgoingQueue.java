package service;

import utils.Constants;
import model.Mail;

import java.util.ArrayList;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

/**
 * Queue of the email to send
 */
public class OutgoingQueue {

    private final BlockingQueue<Mail> outgoingQueue;

    private static  OutgoingQueue instance = null;

    private OutgoingQueue() {
        outgoingQueue = new ArrayBlockingQueue<>(Constants.OUTGOING_QUEUE_CAPACITY);
    }

    public static synchronized OutgoingQueue getInstance() {
        if (instance == null) {
            instance = new OutgoingQueue();
        }
        return instance;
    }

    /**
     * Check if the outgoing queue is empty
     * @return true if empty false instead
     */
    public boolean isEmpty() {
        return outgoingQueue.isEmpty();
    }

    /**
     * Add the email in the outgoing queue
     * @param mail Mail to be added
     */
    public  void put(Mail mail) {
        outgoingQueue.add(mail);
    }

    /**
     * Add a list of mail in the outgoing queue
     * @param mails ArrayList of Mail to be added
     */
    public  void put(ArrayList<Mail> mails) {
        outgoingQueue.addAll(mails);
    }

    /**
     * Retrieves and removes the head of this queue, waiting if necessary until an element becomes available.
     * @return Mail at the head of the queue
     * @throws InterruptedException
     */
    public Mail take() throws InterruptedException {
        return outgoingQueue.take();
    }

    /**
     * Retrieves and removes the head of this queue, or returns null if this queue is empty.
     * @return Mail at the head of the queue
     */
    public Mail poll() {
        return outgoingQueue.poll();
    }

    int size() {
        return outgoingQueue.size();
    }

    void clear() {
        outgoingQueue.clear();
    }

}
