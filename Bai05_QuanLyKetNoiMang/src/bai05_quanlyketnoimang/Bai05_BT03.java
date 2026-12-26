package bai05_quanlyketnoimang;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

/**
 * BAI05-BT03: Download source code cua 1 website va luu vao tap tin tren may tinh.
 */
public class Bai05_BT03 {

    public static void main(String[] args) {
        try (Scanner sc = new Scanner(System.in)) {
            System.out.print("Nhap URL website (VD: https://example.com): ");
            String urlStr = sc.nextLine().trim();
            if (!urlStr.startsWith("http://") && !urlStr.startsWith("https://")) {
                urlStr = "https://" + urlStr;
            }

            System.out.print("Nhap ten file luu ket qua (VD: source.html): ");
            String outputFile = sc.nextLine().trim();
            if (outputFile.isEmpty()) {
                outputFile = "source.html";
            }

            URL url = URI.create(urlStr).toURL();
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setConnectTimeout(15_000);
            conn.setReadTimeout(15_000);
            conn.setRequestProperty("User-Agent", "Mozilla/5.0");

            int lineCount = 0;
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8));
                 BufferedWriter writer = new BufferedWriter(
                    new OutputStreamWriter(new FileOutputStream(outputFile), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    writer.write(line);
                    writer.newLine();
                    lineCount++;
                }
            } finally {
                conn.disconnect();
            }

            System.out.println("Da tai thanh cong " + lineCount + " dong HTML va luu tai: " + outputFile);
        } catch (IllegalArgumentException | IOException e) {
            System.out.println("Loi khi tai source code: " + e.getMessage());
        }
    }
}
