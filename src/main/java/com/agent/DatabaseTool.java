package com.agent;

import dev.langchain4j.agent.tool.Tool;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

/**
 * Outil permettant à l'agent d'accéder aux données stockées dans PostgreSQL.
 */
public class DatabaseTool {

    private final String dbUrl;
    private final String dbUser;
    private final String dbPassword;

    public DatabaseTool(Properties props) {
        this.dbUrl = props.getProperty("db.url");
        this.dbUser = props.getProperty("db.user");
        this.dbPassword = props.getProperty("db.password");
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(dbUrl, dbUser, dbPassword);
    }

    @Tool("Liste toutes les tables disponibles dans la base de données")
    public String listerTables() {
        StringBuilder result = new StringBuilder("Tables disponibles:\n");
        try (Connection conn = getConnection()) {
            DatabaseMetaData meta = conn.getMetaData();
            ResultSet rs = meta.getTables(null, "public", "%", new String[] { "TABLE" });
            while (rs.next()) {
                result.append("- ").append(rs.getString("TABLE_NAME")).append("\n");
            }
        } catch (SQLException e) {
            return "Erreur lors de la récupération des tables: " + e.getMessage();
        }
        return result.toString();
    }

    @Tool("Décrit la structure d'une table spécifique (colonnes et types)")
    public String decrireTable(String nomTable) {
        StringBuilder result = new StringBuilder("Structure de la table " + nomTable + ":\n");
        try (Connection conn = getConnection()) {
            DatabaseMetaData meta = conn.getMetaData();
            ResultSet rs = meta.getColumns(null, "public", nomTable, null);
            while (rs.next()) {
                result.append("- ").append(rs.getString("COLUMN_NAME"))
                        .append(" (").append(rs.getString("TYPE_NAME")).append(")\n");
            }
        } catch (SQLException e) {
            return "Erreur lors de la description de la table: " + e.getMessage();
        }
        return result.toString();
    }

    @Tool("Exécute une requête SELECT sur la base de données et retourne les résultats")
    public String executeQuery(String sqlQuery) {
        // Sécurité: n'autoriser que les SELECT
        if (!sqlQuery.trim().toLowerCase().startsWith("select")) {
            return "Erreur: Seules les requêtes SELECT sont autorisées.";
        }

        StringBuilder result = new StringBuilder();
        try (Connection conn = getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sqlQuery)) {

            ResultSetMetaData meta = rs.getMetaData();
            int columnCount = meta.getColumnCount();

            // En-têtes
            for (int i = 1; i <= columnCount; i++) {
                result.append(meta.getColumnName(i));
                if (i < columnCount)
                    result.append(" | ");
            }
            result.append("\n");
            result.append("-".repeat(50)).append("\n");

            // Données
            int rowCount = 0;
            while (rs.next() && rowCount < 50) { // Limite à 50 lignes
                for (int i = 1; i <= columnCount; i++) {
                    result.append(rs.getString(i) != null ? rs.getString(i) : "null");
                    if (i < columnCount)
                        result.append(" | ");
                }
                result.append("\n");
                rowCount++;
            }

            if (rowCount == 0) {
                return "Aucun résultat trouvé.";
            }

        } catch (SQLException e) {
            return "Erreur SQL: " + e.getMessage();
        }
        return result.toString();
    }

    @Tool("Compte le nombre de lignes dans une table")
    public String compterLignes(String nomTable) {
        try (Connection conn = getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM " + nomTable)) {
            if (rs.next()) {
                return "La table " + nomTable + " contient " + rs.getInt(1) + " enregistrements.";
            }
        } catch (SQLException e) {
            return "Erreur: " + e.getMessage();
        }
        return "Impossible de compter les lignes.";
    }
}
