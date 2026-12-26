/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package bai04_luongnhapxuat;

import java.io.File;
import java.io.FileReader;
import java.io.IOException;

/**
 *
 * @author lixus
 */
public class BAI04_VD06 {
    public static void main(String[] args) throws IOException {
        File file = new File("data.txt");

        FileReader fis = new FileReader(file);

        int charCode;
        while ((charCode = fis.read()) != -1) {
            System.out.println((char) charCode + "  " + charCode);
        }
        fis.close();
    }
}
