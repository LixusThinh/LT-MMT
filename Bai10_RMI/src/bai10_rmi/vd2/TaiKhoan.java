package bai10_rmi.vd2;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Bai 10 - RMI - Vi du 2 (Slide 15): Thong tin tai khoan nguoi dung ATM
 */
public class TaiKhoan implements Serializable {

    private static final long serialVersionUID = 1L;

    private String ten;
    private String cmnd;
    private String matKhau;
    private double soTien;
    private double laiSuat;
    private List<GiaoDich> danhSachGiaoDich;

    public TaiKhoan(String ten, String cmnd, String matKhau, double soTien, double laiSuat) {
        this.ten = ten;
        this.cmnd = cmnd;
        this.matKhau = matKhau;
        this.soTien = soTien;
        this.laiSuat = laiSuat;
        this.danhSachGiaoDich = new ArrayList<>();
    }

    public TaiKhoan copy() {
        TaiKhoan clone = new TaiKhoan(ten, cmnd, matKhau, soTien, laiSuat);
        clone.danhSachGiaoDich = new ArrayList<>(this.danhSachGiaoDich);
        return clone;
    }

    public String getTen() {
        return ten;
    }

    public void setTen(String ten) {
        this.ten = ten;
    }

    public String getCmnd() {
        return cmnd;
    }

    public void setCmnd(String cmnd) {
        this.cmnd = cmnd;
    }

    public String getMatKhau() {
        return matKhau;
    }

    public void setMatKhau(String matKhau) {
        this.matKhau = matKhau;
    }

    public double getSoTien() {
        return soTien;
    }

    public void setSoTien(double soTien) {
        this.soTien = soTien;
    }

    public double getLaiSuat() {
        return laiSuat;
    }

    public void setLaiSuat(double laiSuat) {
        this.laiSuat = laiSuat;
    }

    public List<GiaoDich> getDanhSachGiaoDich() {
        return danhSachGiaoDich;
    }

    public void themGiaoDich(GiaoDich gd) {
        this.danhSachGiaoDich.add(gd);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("----------------------------------------\n");
        sb.append("Ten tai khoan : ").append(ten).append("\n");
        sb.append("CMND/CCCD     : ").append(cmnd).append("\n");
        sb.append(String.format("So du         : %,.0f VND\n", soTien));
        sb.append(String.format("Lai suat      : %.2f%%\n", laiSuat));
        sb.append("Lich su giao dich (").append(danhSachGiaoDich.size()).append("):\n");
        if (danhSachGiaoDich.isEmpty()) {
            sb.append("  (Chua co giao dich nao)\n");
        } else {
            for (int i = 0; i < danhSachGiaoDich.size(); i++) {
                sb.append("  ").append(i + 1).append(". ").append(danhSachGiaoDich.get(i)).append("\n");
            }
        }
        sb.append("----------------------------------------");
        return sb.toString();
    }
}
