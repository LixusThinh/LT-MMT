package bai08_laptrinhdatuyen;

import static java.lang.Thread.sleep;

/**
 * Bai 08 - Giao dien Runnable - Vi du 1 (Slide 16)
 */
public class MyRunnableEx1 {

    public static void main(String[] args) {
        Runnable r1 = new MyRunnable();
        Runnable r2 = new MyRunnable();
        Thread t1 = new Thread(r1);
        Thread t2 = new Thread(r2);
        t1.start();
        t2.start();
    }
}

class MyRunnable implements Runnable {

    @Override
    public void run() {
        int i = 0;
        while (i < 10) {
            System.out.println(i);
            i++;
            try {
                sleep(1000);
            } catch (InterruptedException ie) {
            }
        }
    }
}
