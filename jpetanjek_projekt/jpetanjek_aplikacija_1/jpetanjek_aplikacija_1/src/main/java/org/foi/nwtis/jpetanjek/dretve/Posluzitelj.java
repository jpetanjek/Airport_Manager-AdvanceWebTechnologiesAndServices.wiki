package org.foi.nwtis.jpetanjek.dretve;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.foi.nwtis.jpetanjek.konfiguracije.bp.BP_Konfiguracija;
import org.foi.nwtis.jpetanjek.web.slusaci.SlusacAplikacije;

/**
 *
 * @author NWTiS_1
 */
public class Posluzitelj extends Thread{

    private int port;
    public static  AtomicBoolean kraj;
    private ServerSocket serverSocket;
    private Socket klijentSocket;
    private DretvaZahtjeva dretvaZahtjeva;
    public static boolean korisnikStatus = false;

    @Override
    public void interrupt() {
        kraj.set(true);
        try {
            serverSocket.close();
            klijentSocket.close();
            dretvaZahtjeva.interrupt();
        } catch (IOException ex) {
            Logger.getLogger(Posluzitelj.class.getName()).log(Level.SEVERE, null, ex);
        }
        super.interrupt();
    }

    @Override
    public void run() {
        try {
            serverSocket = new ServerSocket(port);
            while (!kraj.get()) {

                System.out.println("Cekam");
                klijentSocket = serverSocket.accept();
                System.out.println("Primljen zahtjev");
                dretvaZahtjeva = new DretvaZahtjeva(klijentSocket);
                dretvaZahtjeva.start();
                dretvaZahtjeva.join();
            }
        } catch (IOException | InterruptedException ex) {
            Logger.getLogger(Posluzitelj.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    @Override
    public synchronized void start() {
        kraj = new AtomicBoolean(false);
        BP_Konfiguracija bpk = SlusacAplikacije.bpk;
        port = Integer.parseInt(bpk.getKonfig().dajPostavku("server.port"));
        System.out.println("Port: " + port);
        super.start();
    }

}