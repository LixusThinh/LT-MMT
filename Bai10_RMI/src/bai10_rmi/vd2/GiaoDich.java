package bai10_rmi.vd2;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Bai 10 - RMI - Vi du 2 (Slide 15): Thong tin giao dich tren tai khoan ATM
 */
public class GiaoDich implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private String giaoDich;
    private double soTien;
    private KieuGiaoDich kieuGiaoDich;
    private LocalDateTime thoiGian;

    public GiaoDich(String giaoDich, double soTien, KieuGiaoDich kieuGiaoDich) {
        this.giaoDich = giaoDich;
        this.soTien = soTien;
        this.kieuGiaoDich = kieuGiaoDich;
        this.thoiGian = LocalDateTime.now();
    }

    public String getGiaoDich() {
        return giaoDich;
    }

    public void setGiaoDich(String giaoDich) {
        this.giaoDich = giaoDich;
    }

    public double getSoTien() {
        return soTien;
    }

    public void setSoTien(double soTien) {
        this.soTien = soTien;
    }

    public KieuGiaoDich getKieuGiaoDich() {
        return kieuGiaoDich;
    }

    public void setKieuGiaoDich(KieuGiaoDich kieuGiaoDich) {
        this.kieuGiaoDich = kieuGiaoDich;
    }

    public LocalDateTime getThoiGian() {
        return thoiGian;
    }

    @Override
    public String toString() {
        String timeStr = (thoiGian != null) ? thoiGian.format(FORMATTER) : "";
        return String.format("[%s] %s | Kieu: %s | So tien: %,.0f VND",
                timeStr, giaoDich, kieuGiaoDich, soTien);
    }
}
