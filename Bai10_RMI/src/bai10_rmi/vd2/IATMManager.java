package bai10_rmi.vd2;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

/**
 * Bai 10 - RMI - Vi du 2 (Slide 15): Giao dien Remote quan ly tai khoan ATM
 */
public interface IATMManager extends Remote {

    /**
     * Them mot nguoi su dung moi vao danh sach quan ly.
     * Tra ve true neu them thanh cong, false neu ten tai khoan da ton tai hoac du lieu khong hop le.
     */
    boolean themNguoiDung(TaiKhoan taiKhoan) throws RemoteException;

    /**
     * Tim nguoi su dung theo ten va mat khau.
     * Tra ve doi tuong TaiKhoan neu khop, nguoc lai tra ve null.
     */
    TaiKhoan timNguoiDung(String ten, String matKhau) throws RemoteException;

    /**
     * Gui (nhap) tien vao tai khoan co ten va mat khau tuong ung.
     */
    String guiTien(String ten, String matKhau, double soTien) throws RemoteException;

    /**
     * Rut tien tu tai khoan co ten va mat khau tuong ung.
     */
    String rutTien(String ten, String matKhau, double soTien) throws RemoteException;

    /**
     * Lay danh sach tat ca nguoi dung dang quan ly (ho tro kiem tra).
     */
    List<TaiKhoan> layDanhSachNguoiDung() throws RemoteException;
}
