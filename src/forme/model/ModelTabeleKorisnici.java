/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package forme.model;

import java.util.List;
import javax.swing.table.AbstractTableModel;
import model.Korisnik;

/**
 *
 * @author Korisnik
 */
public class ModelTabeleKorisnici extends AbstractTableModel{
    private List<Korisnik> sviKorisnici;
    private String[] kolone = {"korisnickoIme", "ulogovan?"};

    public ModelTabeleKorisnici(List<Korisnik> sviKorisnici) {
        this.sviKorisnici = sviKorisnici;
    }
    
    @Override
    public int getRowCount() {
        return sviKorisnici.size();
    }

    @Override
    public int getColumnCount() {
        return kolone.length;
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Korisnik k = sviKorisnici.get(rowIndex);
        switch(columnIndex){
            case 0:
                return k.getKorIme();
            case 1:
                return k.isUlogovan();
            default:
                return "greska";
        }
    }

    @Override
    public String getColumnName(int column) {
        return kolone[column];
    }
    
    
}
