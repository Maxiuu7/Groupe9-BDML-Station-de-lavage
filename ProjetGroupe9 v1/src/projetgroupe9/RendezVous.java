/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package projetgroupe9;

/**
 *
 * @author Matheo, Adrien et Dorian
 */
import java.time.LocalDateTime; 

public class RendezVous {
    private Client client;
    private Prestation prestation;
    private LocalDateTime dateHeure;

    public RendezVous(Client client, Prestation prestation, LocalDateTime dateHeure) {
        this.client = client;
        this.prestation = prestation;
        this.dateHeure = dateHeure;
    }

    public LocalDateTime getDateHeure() {
        return dateHeure;
    }

    public Client getClient() {
        return client;
    }
    
    public Prestation getPrestation() {
        return prestation;
    }

    @Override
    public String toString() {
        return "Le " + dateHeure + " : " + client.toString() + " - Prestation : " + prestation.toString();
    }

    public String versFichier() {
        StringBuilder sb = new StringBuilder();
        
        // Ligne 1 : Date
        sb.append(dateHeure.toString()).append(System.lineSeparator());
        
        // Ligne 2 : ID Client
        sb.append(client.getNumero()).append(System.lineSeparator());
        
        // Ligne 3 : Prestation formatée avec le VRAI PRIX à la fin
        if (prestation instanceof PrestationExpress) {
            PrestationExpress pe = (PrestationExpress) prestation;
            sb.append(pe.getCategorie()).append(":")
              .append(pe.isLavageInterieur()).append(":")
              .append(pe.nettoyage()); 
              
        } else if (prestation instanceof PrestationTresSale) {
            PrestationTresSale pts = (PrestationTresSale) prestation;
            sb.append(pts.getCategorie()).append(":")
              .append(pts.getTypeSalissure()).append(":")
              .append(pts.nettoyage()); 
              
        } else {
            // Prestation Sale, le Standard
            sb.append(prestation.getCategorie()).append(":")
              .append(prestation.nettoyage()); 
        }
        
        sb.append(System.lineSeparator());
        return sb.toString();
    }
}