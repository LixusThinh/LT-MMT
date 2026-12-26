/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package bai04_luongnhapxuat;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;

/**
 *
 * @author lixus
 */
public class Bai04_VD01 {
    public static void main(String[] args) throws IOException {
        String path = "data.txt";
        File file = new File(path);
        FileInputStream fis = new FileInputStream(file);
        int code;
        while ((code = fis.read()) != -1) {
            char ch = (char) code;
            System.out.println(code + "  " + ch);
        }
        fis.close();
    }
}
