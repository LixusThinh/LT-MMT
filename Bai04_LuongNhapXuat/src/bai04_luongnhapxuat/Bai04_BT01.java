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
public class Bai04_BT01 {
    public static void main(String[] args) {
        String filePath = "orders.dat";

        String[] dates = {"2022-09-01", "2022-09-22", "2022-10-09", "2022-11-20", "2022-12-10"};
        boolean[] statuses = {true, false, true, false, true};
        String[] items = {"Pencil", "Binder", "Pencil", "Pen", "Pencil"};
        int[] units = {95, 50, 36, 27, 56};
        double[] prices = {1.99, 19.99, 4.99, 19.99, 2.99};
        double[] totals = {189.05, 999.50, 179.64, 539.73, 167.44};

       
        try (DataOutputStream dos = new DataOutputStream(
                new BufferedOutputStream(new FileOutputStream(filePath)))) {
            for (int i = 0; i < dates.length; i++) {
                dos.writeUTF(dates[i]);
                dos.writeBoolean(statuses[i]);
                dos.writeUTF(items[i]);
                dos.writeInt(units[i]);
                dos.writeDouble(prices[i]);
                dos.writeDouble(totals[i]);
            }
            System.out.println("Ghi file thanh cong!");
        } catch (IOException e) {
            e.printStackTrace();
        }

       
        System.out.printf("%-12s %-8s %-10s %-6s %-8s %-8s%n",
                "Date", "Status", "Item", "Unit", "Price", "Total");
        try (DataInputStream dis = new DataInputStream(
                new BufferedInputStream(new FileInputStream(filePath)))) {
            while (true) {
                String date = dis.readUTF();
                boolean status = dis.readBoolean();
                String item = dis.readUTF();
                int unit = dis.readInt();
                double price = dis.readDouble();
                double total = dis.readDouble();

                System.out.printf("%-12s %-8s %-10s %-6d %-8.2f %-8.2f%n",
                        date, (status ? "True" : ""), item, unit, price, total);
            }
        } catch (EOFException e) {
           
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
