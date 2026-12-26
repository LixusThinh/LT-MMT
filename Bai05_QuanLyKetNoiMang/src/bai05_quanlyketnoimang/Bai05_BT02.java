package bai05_quanlyketnoimang;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.util.Scanner;

/**
 * BAI05-BT02: Kiem tra ma tra ve cua giao thuc HTTP (HTTP Response Status Code) khi truy cap mot URL.
 */
public class Bai05_BT02 {

    public static void main(String[] args) {
        try (Scanner sc = new Scanner(System.in)) {
            System.out.print("Nhap URL can kiem tra (VD: https://www.hutech.edu.vn): ");
            String urlStr = sc.nextLine().trim();
            if (!urlStr.startsWith("http://") && !urlStr.startsWith("https://")) {
                urlStr = "https://" + urlStr;
            }

            URL url = URI.create(urlStr).toURL();
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setInstanceFollowRedirects(false);
            conn.setConnectTimeout(10_000);
            conn.setReadTimeout(10_000);
            conn.setRequestProperty("User-Agent", "Mozilla/5.0");

            int statusCode = conn.getResponseCode();
            String statusMessage = conn.getResponseMessage();

            System.out.println("URL            : " + url);
            System.out.println("Status Code    : " + statusCode);
            System.out.println("Status Message : " + statusMessage);
            System.out.println("Content-Type   : " + conn.getContentType());
            System.out.println("Content-Length : " + conn.getContentLengthLong());
            if (statusCode >= 300 && statusCode < 400) {
                System.out.println("Redirect To    : " + conn.getHeaderField("Location"));
            }

            conn.disconnect();
        } catch (IllegalArgumentException | IOException e) {
            System.out.println("Loi khi kiem tra URL: " + e.getMessage());
        }
    }
}
