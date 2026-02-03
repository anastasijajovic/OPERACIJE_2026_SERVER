/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;

import forme.ServerskaForma;
import java.util.ArrayList;
import java.util.List;
import model.Korisnik;
import server.ObradaKlijentskihZahteva;

/**
 *
 * @author Korisnik
 */
public class Controller {
    private static Controller instance;
    private int limit = 5;
    private List<ObradaKlijentskihZahteva> klijenti = new ArrayList<>();
    private List<Korisnik> korisnici = new ArrayList<>();
    Korisnik k1 = new Korisnik("ana", false);
    Korisnik k2 = new Korisnik("pera", false);
    Korisnik k3 = new Korisnik("sara", false);
    Korisnik k4 = new Korisnik("una", false);
    Korisnik k5 = new Korisnik("iva", false);
    ServerskaForma sf;
    

    public Controller() {
        korisnici.add(k1);
        korisnici.add(k2);
        korisnici.add(k3);
        korisnici.add(k4);
        korisnici.add(k5); 
    }

    public static Controller getInstance() {
        if(instance == null)
            instance = new Controller();
        return instance;
    }

    public int getLimit() {
        return limit;
    }

    public void setLimit(int limit) {
        this.limit = limit;
    }

    public List<ObradaKlijentskihZahteva> getKlijenti() {
        return klijenti;
    }

    public void setKlijenti(List<ObradaKlijentskihZahteva> klijenti) {
        this.klijenti = klijenti;
    }

    public boolean vecUlogovan(String korIme) {
        if(korIme == null)
            return false;
        for (ObradaKlijentskihZahteva okz : klijenti) { 
            if (okz.getKorisnik() != null &&
                okz.getKorisnik().getKorIme().equals(korIme)) {
                return true;
            }  
        }
        return false;
    }

    public boolean daLiPostojiKorisnik(String korIme) {
        if(korIme==null)
            return false;
        for (Korisnik k : korisnici) {
            if(k.getKorIme().equals(korIme)) {
                return true;
            }
        }
        return false;
    }
    
    public boolean serverPun() {
        return klijenti.size() >= 5;
    }

    public List<Korisnik> getKorisnici() {
        return korisnici;
    }

    public void setKorisnici(List<Korisnik> korisnici) {
        this.korisnici = korisnici;
    }

    public void obrisiKlijenta(Korisnik ki) {
        for(int i = 0;i < klijenti.size();i++){
            if(klijenti.get(i).getKorIme().equals(ki.getKorIme())){
                klijenti.remove(i);
                for (Korisnik k : korisnici) {
                    if(k.getKorIme().equals(ki.getKorIme())){
                        k.setUlogovan(false);
                    }
                }
                return;
            }
        }
    }
    
    

   
    
    
     
}
