/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package projetgroupe9;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Scanner;

/**
 *
 * @author Matheo, Adrien et Dorian
 */
public class main {

    /**
     * @param args the command line arguments
     */
public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        
        // Création de l'établissement
        Etablissement station = new Etablissement("Lavage Auto Efrei");

        // Chargement des données au démarrage (Q4 - charger fichiers)
        System.out.println("--- Démarrage du système ---");
        System.out.println("Chargement des données en cours");
        station.depuisFichierClients();
        station.depuisFichierRDV();
        System.out.println("Données chargées");

        // Boucle du Menu Principal
        int choix = 0;
        do {
            System.out.println("\n==========================================");
            System.out.println("   MENU PRINCIPAL - " + station.getNom()); 
            System.out.println("==========================================");
            System.out.println("1. Planifier un nouveau rendez-vous");
            System.out.println("2. Afficher le planning d'une journée");
            System.out.println("3. Rechercher un client (Nom ou Tel)");
            System.out.println("4. Voir les rendez-vous d'un client (par Numéro)");
            System.out.println("5. QUITTER et SAUVEGARDER");
            System.out.print(">> Votre choix : ");

            try {
                //éviter les bugs de scanner
                String saisie = sc.nextLine();
                choix = Integer.parseInt(saisie);
            } catch (NumberFormatException e) {
                choix = 0; //Si l'utilisateur tape n'importe quoi
            }

            System.out.println(""); 

            switch (choix) {
                case 1:
                    // Appel de ta méthode de la Partie 2 Q1
                    station.planifier();
                    break;
                    
                case 2:
                    // Affichage Planning Partie 2 Q2
                    System.out.print("Quelle date voulez-vous afficher ? (AAAA-MM-JJ) : ");
                    try {
                        LocalDate dateDemandee = LocalDate.parse(sc.nextLine());
                        station.afficherPlanning(dateDemandee);
                    } catch (Exception e) {
                        System.out.println("Date invalide - Format attendu : 2025-01-30");
                    }
                    break;
                    
                case 3:
                    // Recherche Client (Partie 2 Q2)
                    System.out.print("Entrez le nom ou le téléphone à chercher : ");
                    String rech = sc.nextLine();
                    station.afficherClients(rech);
                    break;
                    
                case 4:
                    // Liste des RDV d'un client (Partie 2 Q2)
                    System.out.print("Entrez le NUMÉRO du client : ");
                    try {
                        int numClient = Integer.parseInt(sc.nextLine());
                        station.afficherRdvClient(numClient);
                    } catch (NumberFormatException e) {
                        System.out.println("Numéro invalide ");
                    }
                    break;

                    
                case 5:
                    // Quitter et Sauvegarder (Partie 2 Q3 & Q4)
                    System.out.println("Sauvegarde des données en cours");
                    station.versFichierClients();
                    station.versFichierRDV();
                    System.out.println("Au revoir ");
                    break;
                    
                default:
                    System.out.println("Choix inconnu veuillez taper un chiffre entre 1 et 5");
            }

        } while (choix != 5); // On boucle tant qu'on ne quitte pas
        
        sc.close();
    }
}
