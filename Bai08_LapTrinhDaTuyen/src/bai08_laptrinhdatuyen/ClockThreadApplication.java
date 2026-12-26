package bai08_laptrinhdatuyen;

import java.text.DateFormat;
import java.util.Calendar;
import java.util.Date;

/**
 * Bai 08 - Giao dien Runnable - Vi du 2: Cai dat lop ClockThreadApplication (Slide 17)
 */
public class ClockThreadApplication implements Runnable {

    private Thread clockThread = null;

    public ClockThreadApplication() {
        clockThread = new Thread(this, "Clock");
        clockThread.start();
    }

    private String getTime() {
        Calendar cl = Calendar.getInstance();
        Date date = cl.getTime();
        DateFormat dateFormatter = DateFormat.getTimeInstance();
        return dateFormatter.format(date);
    }

    @Override
    public void run() {
        Thread myThread = Thread.currentThread();
        while (clockThread == myThread) {
            System.out.println(getTime());
            try {
                Thread.sleep(1000);
            } catch (InterruptedException ie) {
                ie.printStackTrace();
            }
        }
    }

    public static void main(String[] args) {
        ClockThreadApplication clock = new ClockThreadApplication();
    }
}
