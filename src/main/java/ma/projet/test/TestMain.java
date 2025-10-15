/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package ma.projet.test;



import ma.projet.classes.*;
import ma.projet.services.*; // Vos classes Services
import ma.projet.util.HibernateUtil;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class TestMain {
    public static void main(String[] args) throws Exception {
        
        // 1. Instanciation Manuelle des Services (Sans Spring)
        ProduitServices produitService = new ProduitServices();
        CommandesServices commandeService = new CommandesServices();
        LigneCommandeProduitServices ligneService = new LigneCommandeProduitServices();
        // Assumez que CategorieServices existe (à créer si manquant)
        // CategorieServices categorieService = new CategorieServices(); 
        
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

        // --- PHASE 1: JEU DE DONNÉES DE BASE ---
        
        System.out.println("--- 1. Création des Données Initiales ---");
        
        // Categorie
        Categorie cat1 = new Categorie();
        cat1.setCode("SM");
        cat1.setLibelle("Smartphones");
        // categorieService.create(cat1); // Décommenter si CategorieServices est prêt
        
        // Produits
        
        Produit p1 = new Produit();
        p1.setReference("ZR85");
        p1.setPrix(1500.0);
        p1.setCategorie(cat1);
        produitService.create(p1);
        
        Produit p2 = new Produit();
        p2.setReference("E988");
        p2.setPrix(2200.0);
        p2.setCategorie(cat1);
        produitService.create(p2);
        
        // Commande (La commande utilisée dans l'exemple de sortie)
        Date dCommande = sdf.parse("2025-10-14"); 
        Commande c1 = new Commande();
        c1.setDate(dCommande);
        commandeService.create(c1);

        // Lignes de Commande (Doit utiliser la classe corrigée LigneCommandeProduit)
        LigneCommandeProduit l1 = new LigneCommandeProduit(4, c1, p1);
        LigneCommandeProduit l2 = new LigneCommandeProduit(2, c1, p2);
        ligneService.create(l1);
        ligneService.create(l2);


        // --- PHASE 2: TESTS DES FONCTIONNALITÉS SPÉCIFIQUES ---

        // Test 3: Liste des produits par catégorie
        System.out.println("\n--- 2. Test: Produits de la catégorie 'SM' ---");
        List<Produit> produitsSM = produitService.getProduitsByCategorie("SM");
        produitsSM.forEach(p -> System.out.printf("  - Réf: %s, Prix: %.2f\n", p.getReference(), p.getPrix()));

        // Test 4: Liste des commandes entre deux dates
        Date dateDebut = sdf.parse("2025-10-01");
        Date dateFin = sdf.parse("2025-10-31");
        System.out.printf("\n--- 3. Test: Commandes entre %s et %s ---\n", sdf.format(dateDebut), sdf.format(dateFin));
        List<Commande> commandesFiltrees = commandeService.getCommandesBetweenDates(dateDebut, dateFin);
        commandesFiltrees.forEach(c -> System.out.printf("  - Commande ID: %d, Date: %s\n", c.getId(), sdf.format(c.getDate())));

        // Test 5: Affichage des produits commandés dans une commande donnée
        System.out.printf("\n--- 4. Test: Détails de la Commande ID %d ---\n", c1.getId());
        System.out.println(" Référence | Prix (DH) | Quantité");
        System.out.println("--------------------------------");

        List<LigneCommandeProduit> lignesC1 = ligneService.getLignesCommandeByCommandeId(c1.getId());
        for (LigneCommandeProduit ligne : lignesC1) {
            System.out.printf(" %-9s | %-9.2f | %d\n", 
                ligne.getProduit().getReference(), 
                ligne.getProduit().getPrix(), 
                ligne.getQuantite());
        }

        // 5. Fermeture de la SessionFactory
        HibernateUtil.shutdown();
    }
}