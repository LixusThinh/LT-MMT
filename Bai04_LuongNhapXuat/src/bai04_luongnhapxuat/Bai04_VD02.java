package bai04_luongnhapxuat;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;

public class Bai04_VD02 {
    public static void main(String[] args) throws IOException {
        String path = "data.txt";
        File file = new File(path);
        FileInputStream fis = new FileInputStream(file);

       
        byte[] tempByteArray = new byte[2];
        int byteCount = -1;
        int nth = 0;

        while ((byteCount = fis.read(tempByteArray)) != -1) {
            nth++;
            System.out.println("--- Read th: " + nth + " ---");
            System.out.println(" >> Number of bytes read: " + byteCount + "\n");

            for (int i = 0; i < byteCount; i++) {
                
                int code = tempByteArray[i] & 0xff;
                System.out.println(tempByteArray[i] + "  " + code + "  " + (char) code);
            }
        }
        fis.close();
    }
}