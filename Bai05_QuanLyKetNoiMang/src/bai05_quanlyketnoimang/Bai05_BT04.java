package bai05_quanlyketnoimang;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashSet;
import java.util.Scanner;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * BAI05-BT04: Download cac hinh anh co tren trang chu cua 1 website va luu vao thu muc tren may tinh.
 */
public class Bai05_BT04 {

    private static final Pattern IMG_SRC_PATTERN = Pattern.compile(
            "<img[^>]+src\\s*=\\s*[\"']([^\"']+)[\"']", Pattern.CASE_INSENSITIVE);

    public static void main(String[] args) {
        try (Scanner sc = new Scanner(System.in)) {
            System.out.print("Nhap URL trang chu (VD: https://www.hutech.edu.vn): ");
            String urlStr = sc.nextLine().trim();
            if (!urlStr.startsWith("http://") && !urlStr.startsWith("https://")) {
                urlStr = "https://" + urlStr;
            }

            System.out.print("Nhap thu muc luu anh (VD: downloaded_images): ");
            String outputDirPath = sc.nextLine().trim();
            if (outputDirPath.isEmpty()) {
                outputDirPath = "downloaded_images";
            }

            File outputDir = new File(outputDirPath);
            if (!outputDir.exists() && !outputDir.mkdirs()) {
                System.out.println("Khong the tao thu muc: " + outputDirPath);
                return;
            }

            URI baseUri = URI.create(urlStr);
            String html = fetchHtml(baseUri.toURL());

            Set<String> imageUrls = new LinkedHashSet<>();
            Matcher matcher = IMG_SRC_PATTERN.matcher(html);
            while (matcher.find()) {
                String src = matcher.group(1).trim();
                if (src.isEmpty() || src.startsWith("data:")) {
                    continue;
                }
                try {
                    URI resolved = baseUri.resolve(src);
                    imageUrls.add(resolved.toString());
                } catch (IllegalArgumentException ignored) {
                }
            }

            System.out.println("Tim thay " + imageUrls.size() + " hinh anh. Bat dau tai...");
            int downloaded = 0;
            int index = 1;
            for (String imgUrl : imageUrls) {
                try {
                    String fileName = extractFileName(imgUrl, index++);
                    File destFile = new File(outputDir, fileName);
                    downloadBinary(URI.create(imgUrl).toURL(), destFile);
                    downloaded++;
                    System.out.println("  [OK] " + fileName + " <- " + imgUrl);
                } catch (Exception e) {
                    System.out.println("  [LOI] " + imgUrl + " (" + e.getMessage() + ")");
                }
            }

            System.out.println("Hoan tat! Da tai " + downloaded + "/" + imageUrls.size()
                    + " hinh anh vao thu muc: " + outputDir.getAbsolutePath());
        } catch (Exception e) {
            System.out.println("Loi: " + e.getMessage());
        }
    }

    private static String fetchHtml(URL url) throws IOException {
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setConnectTimeout(15_000);
        conn.setReadTimeout(15_000);
        conn.setRequestProperty("User-Agent", "Mozilla/5.0");

        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line).append('\n');
            }
        } finally {
            conn.disconnect();
        }
        return sb.toString();
    }

    private static void downloadBinary(URL url, File destFile) throws IOException {
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setConnectTimeout(15_000);
        conn.setReadTimeout(15_000);
        conn.setRequestProperty("User-Agent", "Mozilla/5.0");

        try (InputStream in = conn.getInputStream();
             FileOutputStream out = new FileOutputStream(destFile)) {
            byte[] buffer = new byte[8192];
            int bytesRead;
            while ((bytesRead = in.read(buffer)) != -1) {
                out.write(buffer, 0, bytesRead);
            }
        } finally {
            conn.disconnect();
        }
    }

    private static String extractFileName(String imgUrl, int index) {
        String path = URI.create(imgUrl).getPath();
        String name = (path != null && path.contains("/"))
                ? path.substring(path.lastIndexOf('/') + 1)
                : "";
        name = name.replaceAll("[^a-zA-Z0-9._-]", "_");
        if (name.isEmpty() || !name.contains(".")) {
            return "image_" + index + ".jpg";
        }
        return index + "_" + name;
    }
}
