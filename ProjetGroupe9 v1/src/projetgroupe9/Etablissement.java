/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package projetgroupe9;

/**
 *
 * @author Matheo, Adrien et Dorian
 */
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit; // Pour calculer les écarts de temps
import java.util.Scanner; // Pour la saisie utilisateur
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
public class Etablissement {
    
    // Attributs
    private String nom;
    
    // Gestion des clients 
    private Client[] tabClients;
    private int nbClients;      
    private final int MAX_CLIENTS = 100; //securité car on utilise des tableaux statiques  

    // Gestion du planning 
    private RendezVous[][] tabRdv; // tableau 2D pour stocker les rdv
    
    // Constantes pour la lisibilité
    private final int NB_CRENEAUX = 16; // 16 créneaux de 30 minutes
    private final int NB_JOURS = 7; // 7 jours dans la semaine

    // Constructeur
    public Etablissement(String nom) {
        this.nom = nom;
        
        // Initialisation du tableau des clients (vide au début)
        this.tabClients = new Client[MAX_CLIENTS];
        this.nbClients = 0;

        // Initialisation du planning 
        this.tabRdv = new RendezVous[NB_CRENEAUX][NB_JOURS];
    }

    // affichage  l'état de l'établissement
    @Override
    public String toString() {
        return "Etablissement : " + nom + "\n" +
               "Nombre de clients enregistrés : " + nbClients + "\n" +
               "Capacité du planning : " + NB_JOURS + " jours sur " + NB_CRENEAUX + " créneaux.";
    }

    // Getters
    public int getNbClients() {
        return nbClients;
    }


// rechercher un client 
public Client rechercher(String nom, String numTel) {
    // parcourt le tableau des clients existants
    for (int i = 0; i < nbClients; i++) {
        Client c = tabClients[i];
        
        // On vérifie si le nom ET le numéro correspondent
        if (c.getNom().equals(nom) && c.getNumTel().equals(numTel)) {
            return c; // On a trouvé, on retourne le client
        }
    }
    // Si on a fini la boucle sans rien trouver
    return null;
}
// ajouter un client (Nom + Tel)
    public Client ajouter(String nom, String numTel) {
        // Numérotation automatique : on prend le nombre actuel + 1
        int id = nbClients + 1;
        Client nouveau = new Client(id, nom, numTel);
        
        insererClient(nouveau); // On appelle notre méthode de tri
        return nouveau;
    }

    // Surcharge : ajouter un client (Nom + Tel + Email)
    public Client ajouter(String nom, String numTel, String email) {
        int id = nbClients + 1;
        Client nouveau = new Client(id, nom, numTel, email);
        
        insererClient(nouveau);
        return nouveau;
    }

    // Méthode privée pour insérer au bon endroit alphabétiquement
    private void insererClient(Client nouveau) {
        if (nbClients >= MAX_CLIENTS) {
            System.out.println("Erreur : Plus de place pour de nouveaux clients");
            return;
        }

        //  On cherche la position d'insertion 
        int index = 0;
        // On avance tant qu'on n'est pas au bout ET que le client à cette case doit être avant le nouveau
        while (index < nbClients && !tabClients[index].placerApres(nouveau)) {
            index++;
        }
        //  On décale tout le monde vers la droite à partir de 'index' pour libérer la case
        for (int i = nbClients; i > index; i--) {
            tabClients[i] = tabClients[i - 1];
        }
        // On insère le client dans la case libérée
        tabClients[index] = nouveau;
        nbClients++;
    }
    // Convertit une date en indice de colonne (0 à 6)
    private int getIndiceJour(LocalDate date) {
        // Calcule le nombre de jours entre "Aujourd'hui" et la "date"
        long joursEcart = LocalDate.now().until(date, ChronoUnit.DAYS);
        return (int) joursEcart;
    }

    // Convertit une heure en indice de ligne (0 à 15)
    private int getIndiceHeure(LocalTime heure) {
        long minutesEcart = LocalTime.of(10, 0).until(heure, ChronoUnit.MINUTES);
        // On divise par 30 pour avoir le nombre de créneaux
        return (int) minutesEcart / 30;
    }

    // 4(b) 

    // Rechercher un créneau pour un JOUR donné
    public LocalDateTime rechercherCreneauJour(LocalDate jourSouhaite) {
        Scanner sc = new Scanner(System.in);
        int col = getIndiceJour(jourSouhaite);

        // on verif, si le jour est dans notre planning (0 à 6) ?
        if (col < 0 || col >= NB_JOURS) {
            System.out.println("Désolé, cette date n'est pas dans le planning des 7 jours.");
            return null;
        }

        System.out.println("Heures disponibles pour le " + jourSouhaite + " :");
        boolean auMoinsUn = false;

        // On parcourt toutes les lignes de ce jour, donc toutes les heures
        for (int lig = 0; lig < NB_CRENEAUX; lig++) {
            if (tabRdv[lig][col] == null) {
                LocalTime h = LocalTime.of(10, 0).plusMinutes(lig * 30);
                System.out.println("- " + h);
                auMoinsUn = true;
            }
        }

        if (!auMoinsUn) {
            System.out.println("Aucun créneau libre ce jour-là.");
            return null;
        }

        // Choix du client
        System.out.println("Quelle heure choisissez-vous ? (Format HH:mm, ex: 10:30)");
        String saisie = sc.nextLine();
        LocalTime heureChoisie = LocalTime.parse(saisie); // Conversion String en LocalTime

        //  si le créneau est bien libre
        int ligChoisie = getIndiceHeure(heureChoisie);
        if (tabRdv[ligChoisie][col] != null) {
            System.out.println("Erreur : Ce créneau n'est pas disponible");
            return null;
        }

        // On retourne la date et l'heure combinées 
        return LocalDateTime.of(jourSouhaite, heureChoisie);
    }

    // Rechercher un créneau pour une HEURE donnée
    public LocalDateTime rechercherCreneauHeure(LocalTime heureSouhaitee) {
        Scanner sc = new Scanner(System.in);
        int lig = getIndiceHeure(heureSouhaitee);

        // Vérif, est-ce que l'heure est valide (entre 10h et 18h) ?
        if (lig < 0 || lig >= NB_CRENEAUX) {
            System.out.println("L'établissement est fermé à cette heure (10h-18h).");
            return null;
        }

        System.out.println("Jours disponibles à " + heureSouhaitee + " :");
        boolean auMoinsUn = false;

        // On parcourt toutes les colonnes (jours) pour cette heure 
        for (int col = 0; col < NB_JOURS; col++) {
            if (tabRdv[lig][col] == null) {
                LocalDate d = LocalDate.now().plusDays(col);
                System.out.println("- " + d);
                auMoinsUn = true;
            }
        }

        if (!auMoinsUn) {
            System.out.println("Aucun jour libre à cette heure.");
            return null;
        }

        // Choix du client
        System.out.println("Quel jour choisissez-vous ? (Format AAAA-MM-JJ, ex: 2025-01-24)");
        String saisie = sc.nextLine();
        LocalDate jourChoisi = LocalDate.parse(saisie);

        // On retourne la date et l'heure combinées
        return LocalDateTime.of(jourChoisi, heureSouhaitee);
    }
    // 4(c) 

    //  Prestation EXPRESS
    public RendezVous ajouter(Client c, LocalDateTime dateHeure, char categorie, boolean lavInt) {
        // On localise la case du tableau
        int lig = getIndiceHeure(dateHeure.toLocalTime());
        int col = getIndiceJour(dateHeure.toLocalDate());

        // On vérifie si les indices sont valides
        if (lig < 0 || lig >= NB_CRENEAUX || col < 0 || col >= NB_JOURS) {
            System.out.println("Erreur : Date ou heure hors planning.");
            return null;
        }

        // Création de la prestation spécifique
        PrestationExpress p = new PrestationExpress(categorie, lavInt);

        // Création et stockage du Rendez-vous
        RendezVous rdv = new RendezVous(c, p, dateHeure);
        tabRdv[lig][col] = rdv;
        return rdv;
    }

    //Prestation SALE
    public RendezVous ajouter(Client c, LocalDateTime dateHeure, char categorie) {
        int lig = getIndiceHeure(dateHeure.toLocalTime());
        int col = getIndiceJour(dateHeure.toLocalDate());

        if (lig < 0 || lig >= NB_CRENEAUX || col < 0 || col >= NB_JOURS) return null;

        PrestationSale p = new PrestationSale(categorie);
        
        RendezVous rdv = new RendezVous(c, p, dateHeure);
        tabRdv[lig][col] = rdv;

        return rdv;
    }

    //  Prestation TRÈS SALE
    public RendezVous ajouter(Client c, LocalDateTime dateHeure, char categorie, int typeSalissure) {
        int lig = getIndiceHeure(dateHeure.toLocalTime());
        int col = getIndiceJour(dateHeure.toLocalDate());

        if (lig < 0 || lig >= NB_CRENEAUX || col < 0 || col >= NB_JOURS) return null;

        PrestationTresSale p = new PrestationTresSale(categorie, typeSalissure);
        
        RendezVous rdv = new RendezVous(c, p, dateHeure);
        tabRdv[lig][col] = rdv;

        return rdv;
    }
    // PARTIE 2 : Q1

    public void planifier() {
        Scanner sc = new Scanner(System.in);
        System.out.println("\n--- PLANIFICATION D'UN NOUVEAU RENDEZ-VOUS ---");

        // 1. Identification du Client
        System.out.print("Nom du client : ");
        String nom = sc.nextLine();
        System.out.print("Numéro de téléphone : ");
        String tel = sc.nextLine();

        Client c = rechercher(nom, tel);
        if (c == null) {
            System.out.println("Nouveau client Création du dossier en cours");
            c = ajouter(nom, tel); // On l'ajoute automatiquement
        } else {
            System.out.println("Bonjour " + c.getNom());
        }

        // 2. Choix du Créneau, On réutilise les méthodes de la partie 1
        LocalDateTime dateChoisie = null;
        while (dateChoisie == null) {
            System.out.println("\nComment souhaitez-vous chercher une disponibilité ?");
            System.out.println("1. Par DATE (ex: Je veux venir tel jour)");
            System.out.println("2. Par HEURE (ex: Je veux venir à 14h00 n'importe quel jour)");
            System.out.print("Votre choix (1 ou 2) : ");
            String choixMode = sc.nextLine();

            if (choixMode.equals("1")) {
                System.out.println("Quel jour ? (Format AAAA-MM-JJ, ex: " + LocalDate.now() + ")");
                try {
                    LocalDate d = LocalDate.parse(sc.nextLine());
                    dateChoisie = rechercherCreneauJour(d);
                } catch (Exception e) { System.out.println("Format de date invalide "); }
                
            } else if (choixMode.equals("2")) {
                System.out.println("Quelle heure ? (Format HH:mm, ex: 14:00)");
                try {
                    LocalTime h = LocalTime.parse(sc.nextLine());
                    dateChoisie = rechercherCreneauHeure(h);
                } catch (Exception e) { System.out.println("Format d'heure invalide "); }
                
            } else {
                System.out.println("Choix inconnu.");
            }
        }
        
        // 3. Choix de la Prestation
        System.out.println("\nQuelle prestation souhaitez-vous ?");
        System.out.println("1. Express (Lavage + Séchage, Intérieur en option)");
        System.out.println("2. Sale (Complet : Prélavage + Lavage + Séchage + Intérieur)");
        System.out.println("3. Très Sale (Complet + Traitement spécifique taches)");
        System.out.print("Votre choix (1, 2 ou 3) : ");
        String typePrest = sc.nextLine();

        System.out.print("Catégorie du véhicule (A, B ou C) ? : ");
        String catStr = sc.nextLine().toUpperCase();
        char categorie = catStr.charAt(0); // On prend le premier caractère

        RendezVous nouveauRdv = null;

        if (typePrest.equals("1")) {
            System.out.print("Voulez-vous le nettoyage intérieur ? (oui/non) : ");
            String rep = sc.nextLine();
            boolean interieur = rep.equalsIgnoreCase("oui") || rep.equalsIgnoreCase("true");
            nouveauRdv = ajouter(c, dateChoisie, categorie, interieur);

        } else if (typePrest.equals("2")) {
            nouveauRdv = ajouter(c, dateChoisie, categorie);

        } else if (typePrest.equals("3")) {
            System.out.println("Type de salissure (1: Nourriture, 2: Boue...) ? : ");
            int typeSal = Integer.parseInt(sc.nextLine());
            nouveauRdv = ajouter(c, dateChoisie, categorie, typeSal);
        }

        // 4. Confirmation et Prix
        if (nouveauRdv != null) {
            System.out.println("\nRendez-vous confirmé.");
            System.out.println(nouveauRdv.toString());
            System.out.println("PRIX À PAYER : " + nouveauRdv.getPrestation().nettoyage() + " €");
        } else {
            System.out.println("\n Impossible de créer le rendez-vous.");
        }
    }
    // PARTIE 2 : Q2

    // 1. Afficher le planning pour une journée précise
    public void afficherPlanning(LocalDate jour) {
        int col = getIndiceJour(jour);
        
        // Vérification que le jour est bien dans les 7 jours du tableau
        if (col < 0 || col >= NB_JOURS) {
            System.out.println("Désolé, cette date n'est pas dans le planning actuel (7 jours)");
            return;
        }

        System.out.println("\n=== PLANNING DU " + jour + " ===");
        for (int lig = 0; lig < NB_CRENEAUX; lig++) {
            // On recalcule l'heure pour l'affichage (10h + lig * 30min)
            LocalTime heure = LocalTime.of(10, 0).plusMinutes(lig * 30);
            
            RendezVous rdv = tabRdv[lig][col];
            
            if (rdv == null) {
                System.out.println(heure + " : [ Libre ]");
            } else {
                // Si occupé, on affiche le nom du client et le type de voiture
                System.out.println(heure + " : RÉSERVÉ par " + rdv.getClient().getNom() 
                                   + " (" + rdv.getPrestation().toString() + ")");
            }
        }
    }
    // 2. Afficher les clients qui correspondent à une info (Nom ou Tel)
    public void afficherClients(String recherche) {
        System.out.println("\n--- Recherche client : " + recherche + " ---");
        boolean trouve = false;
        
        for (int i = 0; i < nbClients; i++) {
            Client c = tabClients[i];
            // On compare sans faire attention aux majuscules pour le nom
            if (c.getNom().equalsIgnoreCase(recherche) || c.getNumTel().equals(recherche)) {
                System.out.println(c.toString());
                trouve = true;
            }
        }
        
        if (!trouve) {
            System.out.println("Aucun client trouvé avec cette information");
        }
    }
    // 3. Afficher tous les RDV d'un client
    public void afficherRdvClient(int numeroClient) {
        System.out.println("\n--- Rendez-vous du client n°" + numeroClient + " ---");
        boolean trouve = false;

        // On parcourt tout le tableau 2D
        for (int col = 0; col < NB_JOURS; col++) {
            for (int lig = 0; lig < NB_CRENEAUX; lig++) {
                RendezVous rdv = tabRdv[lig][col];
                
                // Si la case n'est pas vide ET que c'est le bon client
                if (rdv != null && rdv.getClient().getNumero() == numeroClient) {
                    System.out.println("- " + rdv.toString());
                    trouve = true;
                }
            }
        }

        if (!trouve) {
            System.out.println("Aucun rendez-vous prévu pour ce client.");
        }
    }
    // Q3

    // 3.a Sauvegarder les clients
    public void versFichierClients() {
        try {
            FileWriter fw = new FileWriter("clients.txt");
            for (int i = 0; i < nbClients; i++) {
                // On écrit chaque client + un saut de ligne
                fw.write(tabClients[i].versFichier() + System.lineSeparator());
            }
            fw.close();
            System.out.println(" Sauvegarde des clients terminée ");
        } catch (IOException e) {
            System.out.println("Erreur sauvegarde clients : " );
        }
    }

    // 3.b Charger les clients
    public void depuisFichierClients() {
        try {
            FileReader fr = new FileReader("clients.txt");
            BufferedReader br = new BufferedReader(fr);
            String ligne;
            
            // On remet à zéro pour écraser la liste actuelle et charger celle du fichier
            nbClients = 0; 

            while ((ligne = br.readLine()) != null) {
                // Format fichier : numero:nom:tel:email
                String[] parts = ligne.split(":");
                
                int num = Integer.parseInt(parts[0]);
                String nom = parts[1];
                String tel = parts[2];
                
                Client c;
                if (parts.length > 3) {
                    c = new Client(num, nom, tel, parts[3]); // Avec Email
                } else {
                    c = new Client(num, nom, tel); // Sans Email
                }
                
                // On remplit le tableau manuellement pour garder le même numéro que le fichier
                if (nbClients < MAX_CLIENTS) {
                    tabClients[nbClients] = c;
                    nbClients++;
                }
            }
            br.close();
            fr.close();
            System.out.println("Chargement des clients terminé");
        } catch (IOException e) {
            System.out.println("Info : Aucun fichier clients trouvé");
        }
    }

    // 3.c Sauvegarder les RDV
    public void versFichierRDV() {
        try {
            FileWriter fw = new FileWriter("rdv.txt");
            // On parcourt tout le planning
            for (int col = 0; col < NB_JOURS; col++) {
                for (int lig = 0; lig < NB_CRENEAUX; lig++) {
                    RendezVous rdv = tabRdv[lig][col];
                    if (rdv != null) {
                        // rdv.versFichier() ajoute déjà les sauts de ligne nécessaires
                        fw.write(rdv.versFichier()); 
                    }
                }
            }
            fw.close();
            System.out.println("Sauvegarde des RDV terminée");
        } catch (IOException e) {
            System.out.println("Erreur sauvegarde RDV");
        }
    }

    // 3.d Charger les RDV
    public void depuisFichierRDV() {
        try {
            FileReader fr = new FileReader("rdv.txt");
            BufferedReader br = new BufferedReader(fr);
            String ligneDate;

            // On vide le planning actuel avant de charger
            tabRdv = new RendezVous[NB_CRENEAUX][NB_JOURS];

            while ((ligneDate = br.readLine()) != null) {
                
                // Lire la Date
                LocalDateTime dateHeure = LocalDateTime.parse(ligneDate);
                
                // Lire le Client via son ID
                String ligneId = br.readLine();
                int idClient = Integer.parseInt(ligneId);
                
                // On retrouve l'objet Client dans notre tableau chargé précédemment
                Client leClient = null;
                for(int i=0; i<nbClients; i++) {
                    if (tabClients[i].getNumero() == idClient) {
                        leClient = tabClients[i];
                        break;
                    }
                }

                // Lire et Reconstruire la Prestation
                String lignePrest = br.readLine();
                String[] parts = lignePrest.split(":");
                // parts[0] est toujours la Catégorie (A, B, C)
                char cat = parts[0].charAt(0);
                
                Prestation p = null;
                
                // Logique pour deviner le type de prestation selon le format du fichier
                if (parts.length == 2) {
                    // Format "Cat:Prix" -> C'est une prestation SALE
                    p = new PrestationSale(cat);
                } else if (parts.length == 3) {
                    // Ça peut être Express (booléen au milieu) ou Très Sale (entier au milieu)
                    if (parts[1].equalsIgnoreCase("true") || parts[1].equalsIgnoreCase("false")) {
                        // Format "Cat:Boolean:Prix" -> EXPRESS
                        boolean lavInt = Boolean.parseBoolean(parts[1]);
                        p = new PrestationExpress(cat, lavInt);
                    } else {
                        // Format "Cat:Int:Prix" -> TRÈS SALE
                        int typeSal = Integer.parseInt(parts[1]);
                        p = new PrestationTresSale(cat, typeSal);
                    }
                }

                // Si tout est bon et que la date est dans le futur
                if (leClient != null && p != null) {
                    int lig = getIndiceHeure(dateHeure.toLocalTime());
                    int col = getIndiceJour(dateHeure.toLocalDate());
                    
                    // verif que le créneau rentre bien dans notre tableau actuel
                    if (lig >= 0 && lig < NB_CRENEAUX && col >= 0 && col < NB_JOURS) {
                        tabRdv[lig][col] = new RendezVous(leClient, p, dateHeure);
                    }
                }
            }
            br.close();
            fr.close();
            System.out.println("Chargement des RDV terminé");
        } catch (IOException | NumberFormatException e) {
             System.out.println("Info : Aucun fichier RDV trouvé ou fin de lecture");
        }
    }

    public String getNom() {
        return this.nom;
    }
    
}
