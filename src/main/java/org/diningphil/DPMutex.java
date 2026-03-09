package org.diningphil;

import java.util.concurrent.Semaphore;

/**
 * Dining Philosophers - Implementation 2: Mutex + 5 Fork Semaphores
 *
 * Each fork is represented by its own binary semaphore (5 total).
 * A single mutex (also a binary semaphore) guards the critical section
 * in which a philosopher picks up BOTH forks atomically.
 *
 * Because the mutex ensures that no two philosophers can simultaneously
 * be in the middle of grabbing forks, deadlock cannot occur: once a
 * philosopher holds the mutex, both forks they need are free (they will
 * only attempt to acquire forks that are available, or they wait inside
 * the mutex). The mutex is released as soon as both forks are held, so
 * other philosophers can proceed to pick up their own forks in parallel.
 */
public class DPMutex {

    private static final int NUM_PHILOSOPHERS = 5;
    private static final int EAT_TIMES       = 3;

    // One binary semaphore per fork
    private static final Semaphore[] forks = new Semaphore[NUM_PHILOSOPHERS];

    // Mutex: only one philosopher at a time may enter the
    // "pick up both forks" critical section
    private static final Semaphore mutex = new Semaphore(1);

    static {
        for (int i = 0; i < NUM_PHILOSOPHERS; i++) {
            forks[i] = new Semaphore(1);
        }
    }

    static class Philosopher extends Thread {

        private final int id;
        private final int leftFork;
        private final int rightFork;

        Philosopher(int id) {
            this.id        = id;
            this.leftFork  = id;
            this.rightFork = (id + 1) % NUM_PHILOSOPHERS;
            setName("Philosopher-" + id);
        }

        private void think() throws InterruptedException {
            System.out.printf("Philosopher %d is thinking%n", id);
            Thread.sleep((long) (Math.random() * 1000) + 200);
        }

        private void eat() throws InterruptedException {
            System.out.printf("Philosopher %d is eating%n", id);
            Thread.sleep((long) (Math.random() * 1000) + 200);
        }

        @Override
        public void run() {
            try {
                for (int i = 0; i < EAT_TIMES; i++) {
                    think();

                    // acquire both forks atomically under the mutex
                    mutex.acquire();

                    forks[leftFork].acquire();
                    System.out.printf("Philosopher %d picked up LEFT fork %d%n",
                            id, leftFork);

                    forks[rightFork].acquire();
                    System.out.printf("Philosopher %d picked up RIGHT fork %d%n",
                            id, rightFork);

                    // Both forks secured — release mutex so others can pick up theirs
                    mutex.release();

                    eat();

                    forks[rightFork].release();
                    System.out.printf("Philosopher %d put down RIGHT fork %d%n",
                            id, rightFork);

                    forks[leftFork].release();
                    System.out.printf("Philosopher %d put down LEFT fork %d%n",
                            id, leftFork);
                }
                System.out.printf("Philosopher %d is done.%n", id);

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== Dining Philosophers: Mutex + 5 Fork Semaphores ===\n");

        Thread[] philosophers = new Thread[NUM_PHILOSOPHERS];
        for (int i = 0; i < NUM_PHILOSOPHERS; i++) {
            philosophers[i] = new Philosopher(i);
        }
        for (Thread p : philosophers) {
            p.start();
        }
        for (Thread p : philosophers) {
            p.join();
        }

        System.out.println("\nAll philosophers have finished dining.");
    }
}