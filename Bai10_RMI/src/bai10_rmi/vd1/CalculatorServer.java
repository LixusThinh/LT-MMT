package bai10_rmi.vd1;

import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

/**
 * Bai 10 - RMI - Vi du 1 (Slide 12): Chuong trinh Server
 */
public class CalculatorServer {

    public static final int PORT = 34560;
    public static final String SERVICE_NAME = "MyCalculator";

    public static void main(String[] args) {
        try {
            CalculatorImpl c = new CalculatorImpl();
            Registry r = LocateRegistry.createRegistry(PORT);
            r.rebind(SERVICE_NAME, c);
            System.out.println("CalculatorServer dang chay tren cong " + PORT
                    + " (ten dich vu: " + SERVICE_NAME + ")...");
        } catch (RemoteException e) {
            System.out.println("Loi khoi dong CalculatorServer: " + e);
        }
    }
}
