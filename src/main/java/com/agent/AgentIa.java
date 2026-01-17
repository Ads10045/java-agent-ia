package com.agent;

import dev.langchain4j.agent.tool.Tool;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.googleai.GoogleAiGeminiChatModel;
import dev.langchain4j.service.AiServices;

/**
 * Un exemple d'Agent IA en Java utilisant LangChain4j.
 * Cet agent peut discuter et utiliser des outils externes.
 */
public class AgentIa {

    // 1. Définition d'un outil (Tool) que l'agent peut utiliser
    static class CalculatriceOutil {
        @Tool("Additionne deux nombres")
        public double additionner(double a, double b) {
            System.out.println("--- L'agent utilise l'outil: additionner(" + a + ", " + b + ")");
            return a + b;
        }

        @Tool("Multiplie deux nombres")
        public double multiplier(double a, double b) {
            System.out.println("--- L'agent utilise l'outil: multiplier(" + a + ", " + b + ")");
            return a * b;
        }
    }

    // 2. Interface définissant le service d'IA
    interface Assistant {
        String discuter(String message);
    }

    public static void main(String[] args) {
        java.util.Properties props = new java.util.Properties();
        try (java.io.FileInputStream fis = new java.io.FileInputStream("config.properties")) {
            props.load(fis);
        } catch (java.io.IOException e) {
            System.err.println("Erreur: Impossible de charger config.properties. Assurez-vous que le fichier existe.");
            return;
        }

        String apiKey = props.getProperty("google.api.key");
        String modelName = props.getProperty("google.model.name", "gemini-1.5-flash");

        if (apiKey == null || apiKey.isEmpty() || "VOTRE_CLE_ICI".equals(apiKey)) {
            System.err.println("Erreur: La clé API dans config.properties est manquante ou invalide.");
            return;
        }

        // 3. Configuration du modèle Cerveau (Gemini)
        GoogleAiGeminiChatModel model = GoogleAiGeminiChatModel.builder()
                .apiKey(apiKey)
                .modelName(modelName)
                .build();

        // 4. Création de l'agent avec Mémoire et Outils
        Assistant agent = AiServices.builder(Assistant.class)
                .chatLanguageModel(model)
                .chatMemory(MessageWindowChatMemory.withMaxMessages(10))
                .tools(new CalculatriceOutil())
                .build();

        // 5. Test de l'agent
        String prompt = "Combien font 42 multiplié par 3.14, puis ajoute 10 ?";
        System.out.println("Utilisateur: " + prompt);

        String reponse = agent.discuter(prompt);
        System.out.println("Agent: " + reponse);
    }
}
