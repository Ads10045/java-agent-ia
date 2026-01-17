package com.agent;

import io.javalin.Javalin;
import io.javalin.http.Context;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.googleai.GoogleAiGeminiChatModel;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.service.SystemMessage;
import java.util.Properties;

public class AgentServer {

    // On réutilise la même logique que AgentIa mais exposée via API
    static class CalculatriceOutil {
        @dev.langchain4j.agent.tool.Tool("Additionne deux nombres")
        public double additionner(double a, double b) {
            return a + b;
        }

        @dev.langchain4j.agent.tool.Tool("Multiplie deux nombres")
        public double multiplier(double a, double b) {
            return a * b;
        }
    }

    interface Assistant {
        @SystemMessage("""
                Tu es un assistant IA pour la gestion de stock.
                UTILISE ces outils automatiquement :

                - listerProduits : affiche TOUS les produits
                - rechercherProduit : cherche un produit
                - produitStockBas : trouve le stock le plus bas
                - valeurTotaleInventaire : calcule la valeur totale
                - produitsParCategorie : filtre par catégorie
                - additionner / multiplier : calculs

                Réponds dans la langue de l'utilisateur.
                """)
        String discuter(String message);
    }

    public static void main(String[] args) {
        Properties props = new Properties();
        try (var is = AgentServer.class.getClassLoader().getResourceAsStream("config/config.properties")) {
            if (is == null) {
                System.err.println("Erreur: config/config.properties non trouvé dans le classpath.");
                return;
            }
            props.load(is);
        } catch (Exception e) {
            System.err.println("Erreur config: " + e.getMessage());
            return;
        }

        String apiKey = props.getProperty("google.api.key");
        String modelName = props.getProperty("google.model.name", "gemini-flash-latest");

        GoogleAiGeminiChatModel model = GoogleAiGeminiChatModel.builder()
                .apiKey(apiKey)
                .modelName(modelName)
                .build();

        Assistant agent = AiServices.builder(Assistant.class)
                .chatLanguageModel(model)
                .chatMemory(MessageWindowChatMemory.withMaxMessages(10))
                .tools(new CalculatriceOutil(), new ProduitTool())
                .build();

        // Initialisation de Javalin
        Javalin app = Javalin.create(config -> {
            config.bundledPlugins.enableCors(cors -> {
                cors.addRule(it -> it.anyHost());
            });
        }).start(7070);

        // Endpoint POST pour le chat
        app.post("/chat", ctx -> {
            try {
                ChatRequest request = ctx.bodyAsClass(ChatRequest.class);
                if (request.message == null || request.message.isBlank()) {
                    ctx.status(400).result("Message requis");
                    return;
                }
                String reponse = agent.discuter(request.message);
                ctx.json(new ChatResponse(reponse));
            } catch (Exception e) {
                if (e.getMessage() != null
                        && (e.getMessage().contains("429") || e.getMessage().contains("RESOURCE_EXHAUSTED"))) {
                    System.err.println("Quota API dépassé.");
                    ctx.status(429).json(new ChatResponse(
                            "⚠️ Le cerveau de l'IA surchauffe (Quota API atteint). Merci d'attendre 30 secondes avant de réessayer."));
                } else {
                    e.printStackTrace();
                    ctx.status(500).json(new ChatResponse("Erreur technique : " + e.getMessage()));
                }
            }
        });

        System.out.println("--- API Agent IA démarrée sur http://localhost:7070 ---");
    }

    public static class ChatRequest {
        public String message;

        public ChatRequest() {
        }

        public ChatRequest(String message) {
            this.message = message;
        }
    }

    public static class ChatResponse {
        public String response;

        public ChatResponse() {
        }

        public ChatResponse(String response) {
            this.response = response;
        }
    }
}
