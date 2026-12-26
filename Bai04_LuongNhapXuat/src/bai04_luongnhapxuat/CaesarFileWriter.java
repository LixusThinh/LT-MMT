package bai04_luongnhapxuat;

import java.io.*;

public class CaesarFileWriter {
    public String encryptCaesar(String text, int shift) {
        StringBuilder result = new StringBuilder();
        int k = ((shift % 26) + 26) % 26;
        for (char c : text.toCharArray()) {
            if (c >= 'A' && c <= 'Z') {
                result.append((char) ('A' + (c - 'A' + k) % 26));
            } else if (c >= 'a' && c <= 'z') {
                result.append((char) ('a' + (c - 'a' + k) % 26));
            } else {
                result.append(c);
            }
        }
        return result.toString();
    }

    public void writeEncryptedFile(String rawText, String outPath, int shift) throws IOException {
        String encrypted = encryptCaesar(rawText, shift);
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(outPath))) {
            bw.write(encrypted);
        }
    }
}
