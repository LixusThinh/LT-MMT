package bai04_luongnhapxuat;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;

public class Bai04_VD03 {
    private static final String FILE_PATH = "data_out.txt"; 

    public static void main(String[] args) throws IOException {
        byte[] b = new byte[20];
        File file = new File(FILE_PATH);

        OutputStream os = new FileOutputStream(file);
        
        os.write(73);
        os.write((int) 'T');

       
        String s = "HUTECH";
        char[] c = s.toCharArray();
        for (int i = 0; i < c.length; i++) {
            b[i] = (byte) c[i];
        }
        os.write(b); 

        os.close();
        System.out.println("Da ghi xong vao " + FILE_PATH);
    }
}