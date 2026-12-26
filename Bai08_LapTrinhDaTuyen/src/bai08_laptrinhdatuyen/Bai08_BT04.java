package bai08_laptrinhdatuyen;

import java.util.Random;

/**
 * BAI08-BT04 (Slide 53): Sinh ngau nhien 2 ma tran A, B kich thuoc [1000, 1000],
 * tao 4 tuyen con de thuc hien phep nhan ma tran C = A x B.
 */
public class Bai08_BT04 {

    private static final int SIZE = 1000;
    private static final int NUM_THREADS = 4;

    static class MatrixMultiplyWorker extends Thread {
        private final int[][] a;
        private final int[][] b;
        private final int[][] c;
        private final int startRow;
        private final int endRow;

        MatrixMultiplyWorker(int[][] a, int[][] b, int[][] c, int startRow, int endRow, int id) {
            super("MatrixWorker-" + id);
            this.a = a;
            this.b = b;
            this.c = c;
            this.startRow = startRow;
            this.endRow = endRow;
        }

        @Override
        public void run() {
            int n = b.length;
            int cols = b[0].length;
            for (int i = startRow; i < endRow; i++) {
                int[] aRow = a[i];
                int[] cRow = c[i];
                for (int k = 0; k < n; k++) {
                    int aik = aRow[k];
                    int[] bRow = b[k];
                    for (int j = 0; j < cols; j++) {
                        cRow[j] += aik * bRow[j];
                    }
                }
            }
        }
    }

    private static int[][] generateRandomMatrix(int size, Random random) {
        int[][] m = new int[size][size];
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                m[i][j] = random.nextInt(10);
            }
        }
        return m;
    }

    private static int computeCellSingle(int[][] a, int[][] b, int row, int col) {
        int sum = 0;
        for (int k = 0; k < b.length; k++) {
            sum += a[row][k] * b[k][col];
        }
        return sum;
    }

    public static void main(String[] args) throws InterruptedException {
        Random random = new Random(42);
        System.out.println("Dang sinh 2 ma tran ngau nhien A, B kich thuoc " + SIZE + "x" + SIZE + "...");
        int[][] a = generateRandomMatrix(SIZE, random);
        int[][] b = generateRandomMatrix(SIZE, random);
        int[][] c = new int[SIZE][SIZE];

        long startTime = System.currentTimeMillis();

        MatrixMultiplyWorker[] workers = new MatrixMultiplyWorker[NUM_THREADS];
        int rowsPerThread = SIZE / NUM_THREADS;
        for (int t = 0; t < NUM_THREADS; t++) {
            int startRow = t * rowsPerThread;
            int endRow = (t == NUM_THREADS - 1) ? SIZE : startRow + rowsPerThread;
            workers[t] = new MatrixMultiplyWorker(a, b, c, startRow, endRow, t + 1);
            workers[t].start();
        }

        for (MatrixMultiplyWorker w : workers) {
            w.join();
        }

        long elapsed = System.currentTimeMillis() - startTime;
        System.out.println("Hoan tat nhan 2 ma tran " + SIZE + "x" + SIZE + " bang "
                + NUM_THREADS + " tuyen trong: " + elapsed + " ms");

        // Kiem chung ngau nhien mot so o ket qua
        boolean valid = (c[0][0] == computeCellSingle(a, b, 0, 0))
                && (c[SIZE / 2][SIZE / 2] == computeCellSingle(a, b, SIZE / 2, SIZE / 2))
                && (c[SIZE - 1][SIZE - 1] == computeCellSingle(a, b, SIZE - 1, SIZE - 1));
        System.out.println("Kiem tra do chinh xac: " + (valid ? "CHINH XAC" : "SAI LECH"));
        System.out.printf("Mau ket qua: C[0][0]=%d, C[500][500]=%d, C[999][999]=%d%n",
                c[0][0], c[500][500], c[999][999]);
    }
}
