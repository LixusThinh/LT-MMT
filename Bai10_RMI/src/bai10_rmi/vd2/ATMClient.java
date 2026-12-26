package bai10_rmi.vd2;

import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.List;
import java.util.Scanner;

/**
 * Bai 10 - RMI - Vi du 2 (Slide 15): Chuong trinh may ATM Client
 */
public class ATMClient {

    public static void main(String[] args) {
        try (Scanner sc = new Scanner(System.in)) {
            Registry registry = LocateRegistry.getRegistry("127.0.0.1", ATMServer.PORT);
            IATMManager atm = (IATMManager) registry.lookup(ATMServer.SERVICE_NAME);
            System.out.println("Ket noi ATMServer thanh cong!");

            while (true) {
                System.out.println("\n========== MAY ATM (RMI) ==========");
                System.out.println("1. Them nguoi su dung moi");
                System.out.println("2. Tim nguoi su dung (ten & mat khau)");
                System.out.println("3. Gui tien vao tai khoan");
                System.out.println("4. Rut tien tu tai khoan");
                System.out.println("5. Xem danh sach tai khoan");
                System.out.println("0. Thoat");
                System.out.print("Chon chuc nang: ");

                String choice = sc.nextLine().trim();
                switch (choice) {
                    case "1":
                        themNguoiDung(sc, atm);
                        break;
                    case "2":
                        timNguoiDung(sc, atm);
                        break;
                    case "3":
                        guiTien(sc, atm);
                        break;
                    case "4":
                        rutTien(sc, atm);
                        break;
                    case "5":
                        xemDanhSach(atm);
                        break;
                    case "0":
                        System.out.println("Tam biet!");
                        return;
                    default:
                        System.out.println("Lua chon khong hop le!");
                }
            }
        } catch (RemoteException | NotBoundException e) {
            System.out.println("Loi ket noi den ATMServer: " + e.getMessage());
        }
    }

    private static void themNguoiDung(Scanner sc, IATMManager atm) throws RemoteException {
        System.out.print("Nhap ten tai khoan: ");
        String ten = sc.nextLine().trim();
        System.out.print("Nhap CMND/CCCD: ");
        String cmnd = sc.nextLine().trim();
        System.out.print("Nhap mat khau: ");
        String matKhau = sc.nextLine();
        double soTien = docSoThuc(sc, "Nhap so tien ban dau (VND): ");
        double laiSuat = docSoThuc(sc, "Nhap lai suat (%/nam): ");

        TaiKhoan tk = new TaiKhoan(ten, cmnd, matKhau, soTien, laiSuat);
        boolean ok = atm.themNguoiDung(tk);
        if (ok) {
            System.out.println("=> Them nguoi dung '" + ten + "' thanh cong!");
        } else {
            System.out.println("=> Them that bai (ten tai khoan da ton tai hoac thong tin khong hop le).");
        }
    }

    private static void timNguoiDung(Scanner sc, IATMManager atm) throws RemoteException {
        System.out.print("Nhap ten tai khoan: ");
        String ten = sc.nextLine().trim();
        System.out.print("Nhap mat khau: ");
        String matKhau = sc.nextLine();

        TaiKhoan tk = atm.timNguoiDung(ten, matKhau);
        if (tk != null) {
            System.out.println("=> Tim thay tai khoan:");
            System.out.println(tk);
        } else {
            System.out.println("=> Khong tim thay tai khoan hoac sai mat khau.");
        }
    }

    private static void guiTien(Scanner sc, IATMManager atm) throws RemoteException {
        System.out.print("Nhap ten tai khoan: ");
        String ten = sc.nextLine().trim();
        System.out.print("Nhap mat khau: ");
        String matKhau = sc.nextLine();
        double soTien = docSoThuc(sc, "Nhap so tien muon gui (VND): ");

        String ketQua = atm.guiTien(ten, matKhau, soTien);
        System.out.println("=> " + ketQua);
    }

    private static void rutTien(Scanner sc, IATMManager atm) throws RemoteException {
        System.out.print("Nhap ten tai khoan: ");
        String ten = sc.nextLine().trim();
        System.out.print("Nhap mat khau: ");
        String matKhau = sc.nextLine();
        double soTien = docSoThuc(sc, "Nhap so tien muon rut (VND): ");

        String ketQua = atm.rutTien(ten, matKhau, soTien);
        System.out.println("=> " + ketQua);
    }

    private static void xemDanhSach(IATMManager atm) throws RemoteException {
        List<TaiKhoan> ds = atm.layDanhSachNguoiDung();
        System.out.println("=> Tong so tai khoan: " + ds.size());
        for (TaiKhoan tk : ds) {
            System.out.println(tk);
        }
    }

    private static double docSoThuc(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Double.parseDouble(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Vui long nhap so hop le!");
            }
        }
    }
}
