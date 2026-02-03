/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package server;

import forme.ServerskaForma;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 *
 * @author Korisnik
 */
public class PokreniServer extends Thread{
    private boolean kraj = false;
    private ServerSocket serverskiSoket;
    private static int broj = 0;
    

    @Override
    public void run() {
        try {
            serverskiSoket = new ServerSocket(9000);
            System.out.println("SOKET OTVOREN");
            while(!kraj) {
                if(broj >= controller.Controller.getInstance().getLimit()) {
                    System.out.println("DOSTIGNUT LIMIT!");
                    Socket s = serverskiSoket.accept();
                    s.close();
                    continue;
                }
                Socket s = serverskiSoket.accept();
                broj++;
                
                System.out.println("POVEZAN JE KLIJENT BROJ: "+broj);
                ObradaKlijentskihZahteva nit = new ObradaKlijentskihZahteva(s);
                nit.start();
            }
        } catch (IOException ex) {
            Logger.getLogger(PokreniServer.class.getName()).log(Level.SEVERE, null, ex);
        }
        
    }
    
    
}
