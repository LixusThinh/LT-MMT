/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package bai04_luongnhapxuat;

import java.io.*;

/**
 *
 * @author lixus
 */
public class Bai04_BT02 {
    public static void main(String[] args) {
        String inputPath = "input.txt";
        String outputPath = "output.txt";
        int shift = 13;

        try {
            File f = new File(inputPath);
            if (!f.exists()) {
                try (BufferedWriter init = new BufferedWriter(new FileWriter(f))) {
                    init.write("HELLO\nLap Trinh Mang May Tinh");
                }
            }

            RawFileReader reader = new RawFileReader();
            String rawData = reader.readFile(inputPath);

            CaesarFileWriter writer = new CaesarFileWriter();
            writer.writeEncryptedFile(rawData, outputPath, shift);

            System.out.println("Du lieu goc:\n" + rawData);
            System.out.println("Da ma hoa (shift=" + shift + ") va ghi vao " + outputPath);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
