package bai08_laptrinhdatuyen;

/**
 * Bai 08 - Dong bo hoa cho phuong thuc - Vi du 1 (Slide 35)
 */
public class MyThreadEx2 {

    public static void main(String[] args) {
        MyThread2 T[] = new MyThread2[3];
        for (int i = 0; i < T.length; i++) {
            T[i] = new MyThread2();
            T[i].start();
        }
    }
}

class MyThread2 extends Thread {

    public static int x = 5;

    public static void Trans() {
        if (x > 0) {
            try {
                sleep(100);
            } catch (InterruptedException ie) {
            }
            x--;
        }
    }

    @Override
    public void run() {
        do {
            Trans();
            System.out.println(getName() + ": x=" + x);
        } while (x > 0);
    }
}
