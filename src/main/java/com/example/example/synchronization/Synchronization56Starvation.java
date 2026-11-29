package com.example.example.synchronization;

import java.util.ArrayDeque;

/**
 * A help desk that always serves urgent work can indefinitely defer ordinary tickets.
 * Execution: Inject an urgent ticket before every dispatch; repeat with arrivals appended in FIFO
 * order.
 * Interview point: This finite scheduling model illustrates the risk. FIFO bounds overtaking but
 * may delay urgent work.
 * Expected output: Priority pending: ordinary | FIFO first: ordinary
 */
public class Synchronization56Starvation {
    public static void main(String[] args) {
        ArrayDeque<String> queue = new ArrayDeque<>();
        queue.addLast("ordinary");
        for (int i = 0; i < 4; i++) {
            queue.addFirst("urgent");
            queue.removeFirst();
        }
        System.out.println("Priority pending: " + queue.peekFirst());
        queue.addLast("urgent");
        System.out.println("FIFO first: " + queue.removeFirst());
    }
}
