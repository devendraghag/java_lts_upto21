package com.example.example.synchronization;

import java.util.concurrent.BrokenBarrierException;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * Two surveyors rendezvous at the end of each round; the same barrier can be reused.
 * Execution: Each surveyor calls await twice; the action reports completion of each round.
 * Interview point: The last arrival executes the barrier action. A failed participant can break
 * the barrier for others.
 * Expected output: Round complete | Round complete
 */
public class Synchronization36CyclicBarrier {
    public static void main(String[] args) throws InterruptedException {
        CyclicBarrier finish = new CyclicBarrier(2, () -> System.out.println("Round complete"));
        Runnable survey = () -> {
            try {
                finish.await(3, TimeUnit.SECONDS);
                finish.await(3, TimeUnit.SECONDS);
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
            } catch (BrokenBarrierException | TimeoutException failed) {
                throw new IllegalStateException(failed);
            }
        };
        Thread first = Thread.ofPlatform().name("east-surveyor").start(survey);
        Thread second = Thread.ofPlatform().name("west-surveyor").start(survey);
        first.join();
        second.join();
    }
}
