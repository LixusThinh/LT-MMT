package bai08_laptrinhdatuyen;

/**
 * BAI08-BT02 (Slide 48-52): Viet lai BAI08-BT01 voi dong bo hoa (synchronized, wait, notifyAll)
 * de Consumer nhan moi so dung mot lan va khong bo sot.
 */
public class Bai08_BT02 {

    static class CubbyHoleSync {
        private int contents;
        private boolean available = false;

        public synchronized int get() {
            while (!available) {
                try {
                    wait();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
            available = false;
            notifyAll();
            return contents;
        }

        public synchronized void put(int value) {
            while (available) {
                try {
                    wait();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
            contents = value;
            available = true;
            notifyAll();
        }
    }

    static class Producer extends Thread {
        private final CubbyHoleSync cubbyHole;
        private final int number;

        Producer(CubbyHoleSync c, int number) {
            this.cubbyHole = c;
            this.number = number;
        }

        @Override
        public void run() {
            for (int i = 0; i < 10; i++) {
                cubbyHole.put(i);
                System.out.println("Producer #" + this.number + " put: " + i);
                try {
                    sleep((int) (Math.random() * 100));
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }
    }

    static class Consumer extends Thread {
        private final CubbyHoleSync cubbyHole;
        private final int number;

        Consumer(CubbyHoleSync c, int number) {
            this.cubbyHole = c;
            this.number = number;
        }

        @Override
        public void run() {
            for (int i = 0; i < 10; i++) {
                int value = cubbyHole.get();
                System.out.println("Consumer #" + this.number + " got: " + value);
            }
        }
    }

    public static void main(String[] args) throws InterruptedException {
        CubbyHoleSync c = new CubbyHoleSync();
        Producer p1 = new Producer(c, 1);
        Consumer c1 = new Consumer(c, 1);
        p1.start();
        c1.start();
        p1.join();
        c1.join();
    }
}
