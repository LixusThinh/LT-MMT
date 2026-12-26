package bai05_quanlyketnoimang;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.HashSet;
import java.util.Scanner;
import java.util.Set;

/**
 * BAI05-BT01: Nhap 2 ten mien khac nhau, kiem tra xem hai ten mien co cung dia chi IP hay khong.
 */
public class Bai05_BT01 {

    public static String xacDinhLopIP(InetAddress addr) {
        byte[] bytes = addr.getAddress();
        if (bytes.length != 4) {
            return "IPv6";
        }
        int firstOctet = bytes[0] & 0xFF;
        if (firstOctet == 127) {
            return "Loopback (127.x.x.x)";
        } else if (firstOctet >= 1 && firstOctet <= 126) {
            return "Lop A";
        } else if (firstOctet >= 128 && firstOctet <= 191) {
            return "Lop B";
        } else if (firstOctet >= 192 && firstOctet <= 223) {
            return "Lop C";
        } else if (firstOctet >= 224 && firstOctet <= 239) {
            return "Lop D (Multicast)";
        } else {
            return "Lop E";
        }
    }

    public static void main(String[] args) {
        try (Scanner sc = new Scanner(System.in)) {
            System.out.print("Nhap ten mien 1 (VD: www.google.com): ");
            String domain1 = sc.nextLine().trim();
            System.out.print("Nhap ten mien 2 (VD: google.com): ");
            String domain2 = sc.nextLine().trim();

            InetAddress[] ips1 = InetAddress.getAllByName(domain1);
            InetAddress[] ips2 = InetAddress.getAllByName(domain2);

            Set<String> set1 = new HashSet<>();
            System.out.println("\nDanh sach IP cua " + domain1 + ":");
            for (InetAddress ip : ips1) {
                set1.add(ip.getHostAddress());
                System.out.println("  - " + ip.getHostAddress() + " (" + xacDinhLopIP(ip) + ")");
            }

            Set<String> set2 = new HashSet<>();
            System.out.println("Danh sach IP cua " + domain2 + ":");
            for (InetAddress ip : ips2) {
                set2.add(ip.getHostAddress());
                System.out.println("  - " + ip.getHostAddress() + " (" + xacDinhLopIP(ip) + ")");
            }

            Set<String> common = new HashSet<>(set1);
            common.retainAll(set2);

            System.out.println();
            if (!common.isEmpty()) {
                System.out.println("=> Ket qua: Hai ten mien CO cung dia chi IP chung: " + common);
            } else {
                System.out.println("=> Ket qua: Hai ten mien KHONG cung dia chi IP.");
            }
        } catch (UnknownHostException e) {
            System.out.println("Khong the phan giai ten mien: " + e.getMessage());
        }
    }
}
