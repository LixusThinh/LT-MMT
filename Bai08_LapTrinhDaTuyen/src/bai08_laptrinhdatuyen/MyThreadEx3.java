package bai08_laptrinhdatuyen;

/**
 * Bai 08 - Dong bo hoa cho phuong thuc - Vi du 2 (Slide 36)
 */
public class MyThreadEx3 {

    public static void main(String[] args) {
        MyThread3 T[] = new MyThread3[3];
        for (int i = 0; i < T.length; i++) {
            T[i] = new MyThread3();
            T[i].start();
        }
    }
}

class MyThread3 extends Thread {

    public static int x = 5;

    public static synchronized void Trans() {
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
