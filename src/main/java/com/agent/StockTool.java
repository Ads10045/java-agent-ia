package com.agent;

import dev.langchain4j.agent.tool.Tool;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Outil permettant à l'agent d'accéder aux données d'inventaire stockées dans
 * un CSV.
 */
public class StockTool {

    private static final String CSV_PATH = "data/inventaire.csv";

    @Tool("Donne l'état complet de l'inventaire : nom, prix, stock, vendu et catégorie de chaque produit")
    public String lireInventaireComplet() {
        List<String> lignes = new ArrayList<>();
        try (InputStream is = getClass().getClassLoader().getResourceAsStream(CSV_PATH);
                BufferedReader br = new BufferedReader(new InputStreamReader(is))) {
            if (is == null)
                return "Fichier inventaire.csv introuvable.";
            String ligne;
            while ((ligne = br.readLine()) != null) {
                lignes.add(ligne);
            }
        } catch (Exception e) {
            return "Erreur lors de la lecture de l'inventaire : " + e.getMessage();
        }
        return String.join("\n", lignes);
    }

    @Tool("Récupère les détails d'un produit spécifique par son nom")
    public String rechercherProduit(String nomProduit) {
        try (InputStream is = getClass().getClassLoader().getResourceAsStream(CSV_PATH);
                BufferedReader br = new BufferedReader(new InputStreamReader(is))) {
            if (is == null)
                return "Fichier inventaire.csv introuvable.";
            String ligne;
            String enTete = br.readLine();
            while ((ligne = br.readLine()) != null) {
                if (ligne.toLowerCase().contains(nomProduit.toLowerCase())) {
                    return "Détails pour " + nomProduit + " (En-tête: " + enTete + "): " + ligne;
                }
            }
        } catch (Exception e) {
            return "Erreur lors de la recherche du produit : " + e.getMessage();
        }
        return "Produit '" + nomProduit + "' non trouvé dans l'inventaire.";
    }
}
