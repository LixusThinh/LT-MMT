package bai10_rmi.vd2;

import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

/**
 * Bai 10 - RMI - Vi du 2 (Slide 15): Chuong trinh ATM Server
 */
public class ATMServer {

    public static final int PORT = 34561;
    public static final String SERVICE_NAME = "ATMManager";

    public static void main(String[] args) {
        try {
            ATMManagerImpl atmManager = new ATMManagerImpl();
            Registry registry = LocateRegistry.createRegistry(PORT);
            registry.rebind(SERVICE_NAME, atmManager);
            System.out.println("ATMServer dang chay tren cong " + PORT
                    + " (ten dich vu: " + SERVICE_NAME + ")...");
            System.out.println("Tai khoan mau: ten = nguyenvana, mat khau = 123456");
        } catch (RemoteException e) {
            System.out.println("Loi khoi dong ATMServer: " + e);
        }
    }
}
