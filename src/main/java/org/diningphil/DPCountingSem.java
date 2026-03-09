package org.diningphil;

import java.util.concurrent.Semaphore;

/**
 * Dining Philosophers - Implementation 1: One Counting Semaphore
 *
 * A single counting semaphore initialized to 4 limits the number of
 * philosophers allowed to pick up forks simultaneously. Since at most
 * 4 of the 5 philosophers can compete for forks at once, deadlock is
 * impossible: at least one philosopher will always find both forks free.
 *
 * Forks are plain binary semaphores (one per fork).
 */
public class DPCountingSem {

    private static final int NUM_PHILOSOPHERS = 5;
    private static final int EAT_TIMES       = 3;

    // One fork per seat; each fork is a binary semaphore
    private static final Semaphore[] forks = new Semaphore[NUM_PHILOSOPHERS];

    // Counting semaphore: allows at most (NUM_PHILOSOPHERS - 1) philosophers
    // to attempt picking up forks at the same time, preventing deadlock
    private static final Semaphore room = new Semaphore(NUM_PHILOSOPHERS - 1);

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
            this.leftFork  = id;                          // fork to the left
            this.rightFork = (id + 1) % NUM_PHILOSOPHERS; // fork to the right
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

                    // Enter the "room": at most N-1 philosophers compete for forks
                    room.acquire();

                    forks[leftFork].acquire();
                    System.out.printf("Philosopher %d picked up LEFT fork %d%n",
                            id, leftFork);

                    forks[rightFork].acquire();
                    System.out.printf("Philosopher %d picked up RIGHT fork %d%n",
                            id, rightFork);

                    eat();

                    forks[rightFork].release();
                    System.out.printf("Philosopher %d put down RIGHT fork %d%n",
                            id, rightFork);

                    forks[leftFork].release();
                    System.out.printf("Philosopher %d put down LEFT fork %d%n",
                            id, leftFork);

                    // Leave the "room", allowing another philosopher in
                    room.release();
                }
                System.out.printf("Philosopher %d is done.%n", id);

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== Dining Philosophers: One Counting Semaphore ===\n");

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