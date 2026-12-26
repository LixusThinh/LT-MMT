package bai10_rmi.vd1;

import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.Scanner;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Bai 10 - RMI - Vi du 1 (Slide 13): Chuong trinh Client
 */
public class CalculatorClient {

    public static void main(String[] args) throws NotBoundException {
        try (Scanner in = new Scanner(System.in)) {
            Registry r = LocateRegistry.getRegistry("127.0.0.1", CalculatorServer.PORT);
            ICalculator c = (ICalculator) r.lookup(CalculatorServer.SERVICE_NAME);

            System.out.print("a = ");
            int a = in.nextInt();
            System.out.print("b = ");
            int b = in.nextInt();

            System.out.println("Result: " + c.addNum(a, b));
        } catch (RemoteException ex) {
            Logger.getLogger(CalculatorClient.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
}
