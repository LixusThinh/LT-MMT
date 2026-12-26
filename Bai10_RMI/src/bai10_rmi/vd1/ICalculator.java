package bai10_rmi.vd1;

import java.rmi.Remote;
import java.rmi.RemoteException;

/**
 * Bai 10 - RMI - Vi du 1 (Slide 10): Dinh nghia giao dien Remote
 */
public interface ICalculator extends Remote {

    public int addNum(int x, int y) throws RemoteException;
}
