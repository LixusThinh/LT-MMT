package bai08_laptrinhdatuyen;

/**
 * BAI08-BT01 (Slide 38-43): Ung dung Producer - Consumer chua dong bo (minh hoa race condition).
 */
public class Bai08_BT01 {

    static class CubbyHole {
        private int contents;

        public int get() {
            return contents;
        }

        public void put(int value) {
            contents = value;
        }
    }

    static class Producer extends Thread {
        private final CubbyHole cubbyHole;
        private final int number;

        Producer(CubbyHole c, int number) {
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
        private final CubbyHole cubbyHole;
        private final int number;

        Consumer(CubbyHole c, int number) {
            this.cubbyHole = c;
            this.number = number;
        }

        @Override
        public void run() {
            for (int i = 0; i < 10; i++) {
                int value = cubbyHole.get();
                System.out.println("Consumer #" + this.number + " got: " + value);
                try {
                    sleep((int) (Math.random() * 100));
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }
    }

    public static void main(String[] args) throws InterruptedException {
        CubbyHole c = new CubbyHole();
        Producer p1 = new Producer(c, 1);
        Consumer c1 = new Consumer(c, 1);
        p1.start();
        c1.start();
        p1.join();
        c1.join();
    }
}
