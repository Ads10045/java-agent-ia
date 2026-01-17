# 🤖 Java Agent IA - Chatbot Intelligent

Un agent IA conversationnel avec interface web moderne, capable d'analyser des données et d'effectuer des calculs grâce à des outils personnalisés.

![Java](https://img.shields.io/badge/Java-21+-orange?style=flat&logo=openjdk)
![LangChain4j](https://img.shields.io/badge/LangChain4j-0.35-blue?style=flat)
![Tailwind CSS](https://img.shields.io/badge/Tailwind-3.x-06B6D4?style=flat&logo=tailwindcss)

## ✨ Fonctionnalités

- 💬 **Chat IA conversationnel** avec mémoire de contexte
- 🎙️ **Reconnaissance vocale** (Speech-to-Text)
- 📊 **Analyse de données CSV** (inventaire, stock, produits)
- 🧮 **Outils de calcul** intégrés (addition, multiplication)
- 🎨 **Interface web premium** (glassmorphism, animations)
- 🔌 **Widget intégrable** sur n'importe quel site

## 🛠️ Technologies

| Backend | Frontend | IA |
|---------|----------|-----|
| Java 21+ | HTML5 / CSS3 | Google Gemini API |
| Maven | Tailwind CSS | LangChain4j |
| Javalin (API REST) | JavaScript ES6+ | — |

## 📁 Structure du Projet

```
java-agent-ia/
├── assets/
│   ├── images/
│   │   └── bot-icon.png
│   └── js/
│       └── chat-widget.js
├── web/
│   └── widget.html
├── src/main/
│   ├── java/com/agent/
│   │   ├── AgentServer.java    # Serveur API
│   │   ├── AgentIa.java        # Agent standalone
│   │   └── StockTool.java      # Outil d'inventaire
│   └── resources/
│       ├── config/
│       │   └── config.properties
│       └── data/
│           └── inventaire.csv
└── pom.xml
```

## ⚙️ Prérequis

- **Java 21+** (ou version supérieure)
- **Maven 3.8+**
- **Clé API Google Gemini** ([Obtenir une clé](https://aistudio.google.com/))

## 🚀 Installation

1. **Cloner le repository**
   ```bash
   git clone https://github.com/Ads10045/java-agent-ia.git
   cd java-agent-ia
   ```

2. **Configurer la clé API**
   ```bash
   # Éditer le fichier de configuration
   nano src/main/resources/config/config.properties
   ```
   ```properties
   google.api.key=VOTRE_CLE_API_ICI
   google.model.name=gemini-flash-latest
   ```

3. **Compiler et lancer**
   ```bash
   mvn compile exec:java -Dexec.mainClass="com.agent.AgentServer"
   ```

4. **Ouvrir l'interface**
   - Ouvrez `web/widget.html` dans votre navigateur
   - Cliquez sur la bulle en bas à droite pour discuter

## 💡 Utilisation

### Questions d'inventaire
- "Quel produit a le moins de stock ?"
- "Combien d'AirPods ont été vendus ?"
- "Donne-moi l'inventaire complet"

### Calculs
- "Combien font 42 multiplié par 3.14 ?"
- "Additionne 150 et 275"

### Reconnaissance vocale
- Cliquez sur le 🎙️ micro pour parler

## 🔧 Personnalisation

### Ajouter un nouvel outil

```java
public class MonOutil {
    @Tool("Description de ce que fait l'outil")
    public String maMethode(String param) {
        return "Résultat";
    }
}
```

Puis l'enregistrer dans `AgentServer.java` :
```java
.tools(new CalculatriceOutil(), new StockTool(), new MonOutil())
```

### Modifier les données d'inventaire

Éditez `src/main/resources/data/inventaire.csv` :
```csv
Nom,Prix,Stock,Vendu,Categorie
MonProduit,99,50,10,MaCategorie
```

## 📄 Licence

MIT License - Libre d'utilisation et de modification.

## 👤 Auteur

Développé avec ❤️ par [Ads10045](https://github.com/Ads10045)
