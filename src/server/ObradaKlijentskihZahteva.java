/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package server;

import forme.ServerskaForma;
import java.io.EOFException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.DoubleStream;
import model.Korisnik;
import operacije.Operacije;
import transfer.KlijentskiZahtev;
import transfer.ServerskiOdgovor;

/**
 *
 * @author Korisnik
 */
public class ObradaKlijentskihZahteva extends Thread{
    private Socket s;
    private String korIme;
    private Korisnik korisnik;
    private ObjectOutputStream oos;
    private ObjectInputStream ois;
    private List<Korisnik> korisnici = controller.Controller.getInstance().getKorisnici();
   
    
    
    public ObradaKlijentskihZahteva(Socket s) {
        
        try {
            
            this.s = s;
            oos = new ObjectOutputStream(s.getOutputStream());
            oos.flush();
            ois = new ObjectInputStream(s.getInputStream());
        } catch (IOException ex) {
            Logger.getLogger(ObradaKlijentskihZahteva.class.getName()).log(Level.SEVERE, null, ex);
        }
        
    }

    @Override
    public void run() {
        while(!s.isClosed()) {
            KlijentskiZahtev kz = primiZahtev();
            if(kz == null) break;
            
            ServerskiOdgovor so = new ServerskiOdgovor();
            
            switch(kz.getOperacije()) {
                case operacije.Operacije.LOGIN:

                    Korisnik k = (Korisnik) kz.getParametar();
                    System.out.println("DEBUG: kz = " + kz);
                    if (kz != null) {
                        System.out.println("DEBUG: parametar = " + kz.getParametar());
                        if (kz.getParametar() != null)
                            System.out.println("DEBUG: KorIme = '" + ((Korisnik) kz.getParametar()).getKorIme() + "'");
                    }

                    // 1. VALIDACIJA ODMAH
                    if (k == null || k.getKorIme() == null || k.getKorIme().trim().isEmpty()) {
                        so.setOdgovor(false);
                        System.out.println("NEVALIDNI PODACI");
                        posaljiOdgovor(so);
                        continue;
                    }

                    String korIme = k.getKorIme();

                    // 2. SERVER PUN
                    if (controller.Controller.getInstance().serverPun()) {
                        so.setOdgovor(false);
                        System.out.println("SERVER JE PUN");
                    }
                    // 3. KORISNIK NE POSTOJI
                    else if (!controller.Controller.getInstance().daLiPostojiKorisnik(korIme)) {
                        so.setOdgovor(false);
                        System.out.println("TAKAV KORISNIK NE POSTOJI!");
                    }
                    // 4. VEC ULOGOVAN
                    else if (controller.Controller.getInstance().vecUlogovan(korIme)) {
                        so.setOdgovor(false);
                        System.out.println("KORISNIK JE VEC ULOGOVAN");
                    }
                    // 5. USPESAN LOGIN
                    else {
                        so.setOdgovor(true);
                        this.korisnik = k;
                        this.korIme = korIme;
                        controller.Controller.getInstance().getKlijenti().add(this);
                        for (Korisnik korisnik1 : korisnici) {
                            if(korisnik1.getKorIme().equals(korIme)){
                                korisnik1.setUlogovan(true);
                            }
                        }
                        System.out.println(korisnici);
                        
                         System.out.println("PRIJAVLJEN JE KORISNIK: " + korIme);
                    }
                    break;
                case operacije.Operacije.IZVRSI_OP:
                    String izraz = (String) kz.getParametar();
                    String[] tokeni = izraz.trim().split("\\s+");
                    String operacija = tokeni[0].toUpperCase();
                    switch(operacija) {
                        case "ADD":
                            if(tokeni.length != 3){
                                so.setOdgovor("GRESKA: ADD ZAHTEVA 2 BROJA");
                            } else{
                                int a = Integer.parseInt(tokeni[1]);
                                int b = Integer.parseInt(tokeni[2]);
                                so.setOdgovor(a+b+"");
                            }
                            break;
                        case "DATE":
                            java.time.LocalDate danas = java.time.LocalDate.now();
                            so.setOdgovor("CURRENT DATE " + danas.toString());
                            break;
                        case "LOGOUT":
                            controller.Controller.getInstance().getKlijenti().remove(this);
                           
                            so.setOdgovor("USPESNO LOGOUT");
                            break;
                        case "MIN":
                            if(tokeni.length < 2) {
                                so.setOdgovor("GRESKA: MIN I MAX ZAHTEVAJU BROJEVE!");
                            }else {
                                int[] brojevi = new int[tokeni.length-2];
                                for(int i = 2;i < tokeni.length; i++) {
                                    brojevi[i-2]=Integer.parseInt(tokeni[i]);
                                }
                                int min = brojevi[0], max = brojevi[0];
                                for(int n : brojevi) {
                                    if(n < min) min = n;
                                    if(n > max) max = n;
                                }
                                so.setOdgovor("MIN: "+ min+" MAX: "+max);
                            }
                            break;
                        default:
                            so.setOdgovor("GRESKA NEPOZNATA KOMANDA!");
                            break;
                    }
                case operacije.Operacije.LOGOUT:
                    Korisnik kor = (Korisnik) kz.getParametar();
                    controller.Controller.getInstance().obrisiKlijenta(kor);
                    for (Korisnik korisnik1 : korisnici) {
                            if(korisnik1.getKorIme().equals(kor.getKorIme())){
                                korisnik1.setUlogovan(false);
                            }
                        }
                        System.out.println(korisnici);
                    so.setOdgovor(null);
                    break;
            }
            posaljiOdgovor(so);
        }
        try {
            s.close();
        } catch (IOException ex) {
            Logger.getLogger(ObradaKlijentskihZahteva.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    private KlijentskiZahtev primiZahtev() {
        try {
            
            return (KlijentskiZahtev) ois.readObject();
        } catch (IOException ex) {
            Logger.getLogger(ObradaKlijentskihZahteva.class.getName()).log(Level.SEVERE, null, ex);
        } catch (ClassNotFoundException ex) {
            Logger.getLogger(ObradaKlijentskihZahteva.class.getName()).log(Level.SEVERE, null, ex);
        }
        
        return null;
    }

    private void posaljiOdgovor(ServerskiOdgovor so) {
        try {
            oos.writeObject(so);
            oos.flush();
        } catch (IOException ex) {
            Logger.getLogger(ObradaKlijentskihZahteva.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    public String getKorIme() {
        return korIme;
    }

    public Korisnik getKorisnik() {
        return korisnik;
    }

    public void setKorisnik(Korisnik korisnik) {
        this.korisnik = korisnik;
    }
    
    
    
}
