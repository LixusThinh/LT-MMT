package bai10_rmi.vd2;

/**
 * Bai 10 - RMI - Vi du 2 (Slide 15): Kieu giao dich ATM
 */
public enum KieuGiaoDich {
    GUI_TIEN("Gui tien"),
    RUT_TIEN("Rut tien");

    private final String moTa;

    KieuGiaoDich(String moTa) {
        this.moTa = moTa;
    }

    public String getMoTa() {
        return moTa;
    }

    @Override
    public String toString() {
        return moTa;
    }
}
