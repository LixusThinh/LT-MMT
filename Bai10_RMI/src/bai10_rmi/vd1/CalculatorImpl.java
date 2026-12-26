package bai10_rmi.vd1;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

/**
 * Bai 10 - RMI - Vi du 1 (Slide 11): Cai dat giao dien Remote
 */
public class CalculatorImpl extends UnicastRemoteObject implements ICalculator {

    public CalculatorImpl() throws RemoteException {
        super();
    }

    @Override
    public int addNum(int x, int y) throws RemoteException {
        System.out.println("Client request to Calculator!! (" + x + " + " + y + ")");
        return (x + y);
    }
}
