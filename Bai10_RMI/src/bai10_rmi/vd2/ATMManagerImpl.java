package bai10_rmi.vd2;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;
import java.util.List;

/**
 * Bai 10 - RMI - Vi du 2 (Slide 15): Cai dat doi tuong Remote quan ly tai khoan ATM
 */
public class ATMManagerImpl extends UnicastRemoteObject implements IATMManager {

    private final List<TaiKhoan> danhSachTaiKhoan;

    public ATMManagerImpl() throws RemoteException {
        super();
        this.danhSachTaiKhoan = new ArrayList<>();
        // Du lieu mau ban dau de tien kiem thu
        TaiKhoan mau = new TaiKhoan("nguyenvana", "079200012345", "123456", 5_000_000, 4.5);
        mau.themGiaoDich(new GiaoDich("Mo tai khoan", 5_000_000, KieuGiaoDich.GUI_TIEN));
        danhSachTaiKhoan.add(mau);
    }

    private TaiKhoan timNoiBo(String ten, String matKhau) {
        if (ten == null || matKhau == null) {
            return null;
        }
        for (TaiKhoan tk : danhSachTaiKhoan) {
            if (tk.getTen().equalsIgnoreCase(ten.trim()) && tk.getMatKhau().equals(matKhau)) {
                return tk;
            }
        }
        return null;
    }

    @Override
    public synchronized boolean themNguoiDung(TaiKhoan taiKhoan) throws RemoteException {
        if (taiKhoan == null || taiKhoan.getTen() == null || taiKhoan.getTen().trim().isEmpty()
                || taiKhoan.getMatKhau() == null || taiKhoan.getMatKhau().isEmpty()
                || taiKhoan.getSoTien() < 0) {
            return false;
        }
        String tenMoi = taiKhoan.getTen().trim();
        for (TaiKhoan tk : danhSachTaiKhoan) {
            if (tk.getTen().equalsIgnoreCase(tenMoi)) {
                System.out.println("[Server] Them that bai - Tai khoan da ton tai: " + tenMoi);
                return false;
            }
        }
        taiKhoan.setTen(tenMoi);
        if (taiKhoan.getSoTien() > 0 && taiKhoan.getDanhSachGiaoDich().isEmpty()) {
            taiKhoan.themGiaoDich(new GiaoDich("Nap tien mo tai khoan", taiKhoan.getSoTien(), KieuGiaoDich.GUI_TIEN));
        }
        danhSachTaiKhoan.add(taiKhoan);
        System.out.println("[Server] Da them nguoi dung moi: " + tenMoi);
        return true;
    }

    @Override
    public synchronized TaiKhoan timNguoiDung(String ten, String matKhau) throws RemoteException {
        TaiKhoan tk = timNoiBo(ten, matKhau);
        System.out.println("[Server] Tim nguoi dung '" + ten + "' -> " + (tk != null ? "Tim thay" : "Khong tim thay"));
        return tk != null ? tk.copy() : null;
    }

    @Override
    public synchronized String guiTien(String ten, String matKhau, double soTien) throws RemoteException {
        if (soTien <= 0) {
            return "Loi: So tien gui phai lon hon 0.";
        }
        TaiKhoan tk = timNoiBo(ten, matKhau);
        if (tk == null) {
            return "Loi: Sai ten tai khoan hoac mat khau.";
        }
        tk.setSoTien(tk.getSoTien() + soTien);
        tk.themGiaoDich(new GiaoDich("Gui tien tai ATM", soTien, KieuGiaoDich.GUI_TIEN));
        System.out.printf("[Server] '%s' gui %,.0f VND -> So du moi: %,.0f VND%n",
                tk.getTen(), soTien, tk.getSoTien());
        return String.format("Gui tien thanh cong! So du hien tai: %,.0f VND", tk.getSoTien());
    }

    @Override
    public synchronized String rutTien(String ten, String matKhau, double soTien) throws RemoteException {
        if (soTien <= 0) {
            return "Loi: So tien rut phai lon hon 0.";
        }
        TaiKhoan tk = timNoiBo(ten, matKhau);
        if (tk == null) {
            return "Loi: Sai ten tai khoan hoac mat khau.";
        }
        if (soTien > tk.getSoTien()) {
            return String.format("Loi: So du khong du! So du hien tai: %,.0f VND", tk.getSoTien());
        }
        tk.setSoTien(tk.getSoTien() - soTien);
        tk.themGiaoDich(new GiaoDich("Rut tien tai ATM", soTien, KieuGiaoDich.RUT_TIEN));
        System.out.printf("[Server] '%s' rut %,.0f VND -> So du moi: %,.0f VND%n",
                tk.getTen(), soTien, tk.getSoTien());
        return String.format("Rut tien thanh cong! So du hien tai: %,.0f VND", tk.getSoTien());
    }

    @Override
    public synchronized List<TaiKhoan> layDanhSachNguoiDung() throws RemoteException {
        List<TaiKhoan> ketQua = new ArrayList<>();
        for (TaiKhoan tk : danhSachTaiKhoan) {
            ketQua.add(tk.copy());
        }
        return ketQua;
    }
}
