package bai08_laptrinhdatuyen;

import java.util.ArrayDeque;
import java.util.Queue;

/**
 * BAI08-BT03 (Slide 52): Tao 2 tuyen dong bo:
 * - Tuyen 1: Tim cac so nguyen to tu 1 den 1,000,000.
 * - Tuyen 2: Tinh tong gia tri cua cac so nguyen to tim duoc.
 */
public class Bai08_BT03 {

    private static final int MAX_N = 1_000_000;

    static class PrimeBuffer {
        private final Queue<Integer> queue = new ArrayDeque<>();
        private final int capacity;
        private boolean finished = false;

        PrimeBuffer(int capacity) {
            this.capacity = capacity;
        }

        public synchronized void put(int prime) throws InterruptedException {
            while (queue.size() >= capacity) {
                wait();
            }
            queue.add(prime);
            notifyAll();
        }

        public synchronized void markFinished() {
            finished = true;
            notifyAll();
        }

        public synchronized Integer take() throws InterruptedException {
            while (queue.isEmpty() && !finished) {
                wait();
            }
            if (queue.isEmpty()) {
                return null;
            }
            int value = queue.poll();
            notifyAll();
            return value;
        }
    }

    private static boolean isPrime(int n) {
        if (n < 2) {
            return false;
        }
        if (n == 2 || n == 3) {
            return true;
        }
        if (n % 2 == 0 || n % 3 == 0) {
            return false;
        }
        for (int i = 5; (long) i * i <= n; i += 6) {
            if (n % i == 0 || n % (i + 2) == 0) {
                return false;
            }
        }
        return true;
    }

    public static void main(String[] args) throws InterruptedException {
        PrimeBuffer buffer = new PrimeBuffer(1024);
        long startTime = System.currentTimeMillis();

        final long[] totalSum = {0L};
        final int[] primeCount = {0};

        Thread finderThread = new Thread(() -> {
            try {
                for (int i = 1; i <= MAX_N; i++) {
                    if (isPrime(i)) {
                        buffer.put(i);
                    }
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                buffer.markFinished();
            }
        }, "PrimeFinder");

        Thread summerThread = new Thread(() -> {
            try {
                Integer prime;
                while ((prime = buffer.take()) != null) {
                    totalSum[0] += prime;
                    primeCount[0]++;
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }, "PrimeSummer");

        finderThread.start();
        summerThread.start();

        finderThread.join();
        summerThread.join();

        long elapsed = System.currentTimeMillis() - startTime;
        System.out.println("Pham vi tim kiem      : 1 .. " + MAX_N);
        System.out.println("So luong so nguyen to : " + primeCount[0]);
        System.out.println("Tong cac so nguyen to : " + totalSum[0]);
        System.out.println("Thoi gian thuc hien   : " + elapsed + " ms");
    }
}
