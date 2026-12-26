/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package bai04_luongnhapxuat;

import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

/**
 *
 * @author lixus
 */
public class BAI04_VD08 {
    public static void main(String[] args) {
        try {
            String filename = "data_vd08.txt";
            String s = "Hello file Reader-Writer!";
            System.out.println("Du lieu ban dau:" + s);

            // Ghi s vao tap tin
            FileWriter fw = new FileWriter(filename);
            fw.write(s);
            fw.close();

            // Doc tap tin vao chuoi sb
            FileReader fr = new FileReader(filename);
            StringBuffer sb = new StringBuffer();
            char ca[] = new char[5]; // Doc moi lan 5 ky tu
            while (fr.ready()) {
                int len = fr.read(ca); // So ky tu doc duoc that su
                sb.append(ca, 0, len);
            }
            fr.close();

            // Xuat chuoi sb
            System.out.println("Du lieu doc duoc:" + sb);
        } catch (IOException e) {
            System.err.println("Error!");
        }
    }
}
