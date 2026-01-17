package com.agent;

import dev.langchain4j.agent.tool.Tool;
import java.util.*;

/**
 * Outil avec données de test en dur (bouchonnage) pour démonstration.
 */
public class ProduitTool {

    // Données de test simulant une base de données
    private static final List<Map<String, Object>> PRODUITS = Arrays.asList(
            Map.of("id", 1, "nom", "iPhone 15", "prix", 1000, "stock", 10, "vendu", 5, "categorie", "Électronique"),
            Map.of("id", 2, "nom", "MacBook Pro", "prix", 2500, "stock", 5, "vendu", 2, "categorie", "Électronique"),
            Map.of("id", 3, "nom", "AirPods Pro", "prix", 250, "stock", 25, "vendu", 12, "categorie", "Accessoires"),
            Map.of("id", 4, "nom", "Clavier Mécanique", "prix", 120, "stock", 15, "vendu", 3, "categorie",
                    "Périphériques"),
            Map.of("id", 5, "nom", "Écran 27 pouces", "prix", 400, "stock", 8, "vendu", 4, "categorie",
                    "Périphériques"),
            Map.of("id", 6, "nom", "Souris Gaming", "prix", 80, "stock", 30, "vendu", 10, "categorie", "Périphériques"),
            Map.of("id", 7, "nom", "Hub USB-C", "prix", 45, "stock", 50, "vendu", 20, "categorie", "Accessoires"),
            Map.of("id", 8, "nom", "Support Ordinateur", "prix", 35, "stock", 40, "vendu", 5, "categorie",
                    "Accessoires"));

    @Tool("Affiche la liste complète des produits avec tous leurs détails (nom, prix, stock, vendu, catégorie)")
    public String listerProduits() {
        StringBuilder sb = new StringBuilder();
        sb.append("| Nom | Prix (€) | Stock | Vendu | Catégorie |\n");
        sb.append("|-----|----------|-------|-------|------------|\n");
        for (Map<String, Object> p : PRODUITS) {
            sb.append("| **").append(p.get("nom")).append("** | ")
                    .append(p.get("prix")).append(" | ")
                    .append(p.get("stock")).append(" | ")
                    .append(p.get("vendu")).append(" | ")
                    .append(p.get("categorie")).append(" |\n");
        }
        return sb.toString();
    }

    @Tool("Recherche un produit par son nom et retourne ses détails")
    public String rechercherProduit(String nomProduit) {
        for (Map<String, Object> p : PRODUITS) {
            if (p.get("nom").toString().toLowerCase().contains(nomProduit.toLowerCase())) {
                return String.format("**%s**\n- Prix: %s€\n- Stock: %s unités\n- Vendu: %s unités\n- Catégorie: %s",
                        p.get("nom"), p.get("prix"), p.get("stock"), p.get("vendu"), p.get("categorie"));
            }
        }
        return "Produit '" + nomProduit + "' non trouvé.";
    }

    @Tool("Retourne le produit avec le stock le plus bas")
    public String produitStockBas() {
        Map<String, Object> min = PRODUITS.stream()
                .min(Comparator.comparingInt(p -> (Integer) p.get("stock")))
                .orElse(null);
        if (min != null) {
            return String.format(
                    "Le produit avec le stock le plus bas est **%s** avec seulement **%s unités** en stock.",
                    min.get("nom"), min.get("stock"));
        }
        return "Aucun produit trouvé.";
    }

    @Tool("Calcule la valeur totale de l'inventaire (prix × stock pour chaque produit)")
    public String valeurTotaleInventaire() {
        int total = 0;
        for (Map<String, Object> p : PRODUITS) {
            total += (Integer) p.get("prix") * (Integer) p.get("stock");
        }
        return String.format("La valeur totale de l'inventaire est de **%,d €**.", total);
    }

    @Tool("Retourne les produits d'une catégorie spécifique")
    public String produitsParCategorie(String categorie) {
        StringBuilder sb = new StringBuilder("Produits dans la catégorie **" + categorie + "**:\n");
        boolean found = false;
        for (Map<String, Object> p : PRODUITS) {
            if (p.get("categorie").toString().toLowerCase().contains(categorie.toLowerCase())) {
                sb.append("- **").append(p.get("nom")).append("**: ")
                        .append(p.get("stock")).append(" en stock, ").append(p.get("prix")).append("€\n");
                found = true;
            }
        }
        return found ? sb.toString() : "Aucun produit trouvé dans cette catégorie.";
    }
}
