# SmartStock — Assistant IA de gestion de stock

Mini-projet **Systèmes Distribués** (ESSAT Gabès). Un magasin de matériel informatique gère son stock en langage naturel : consultation, ventes, réceptions et commandes fournisseurs, via un assistant conversationnel relié à un serveur **MCP** (Model Context Protocol).

## Architecture

| Module | Port | Rôle |
|---|---|---|
| `smartstock-mcp-server` | 8081 | Logique métier exposée en outils MCP (`@McpTool`), transport Streamable HTTP sur `/mcp`. Aucune dépendance vers un LLM. |
| `smartstock-mcp-client` | 8080 | `ChatClient` Spring AI + LLM (Gemini), découverte automatique des outils, endpoint `POST /api/chat` avec mémoire de conversation, page web de chat. |

Le client n'accède jamais à la base de données : il passe uniquement par les outils du serveur.

## Stack

Java 17 · Spring Boot 4.2 · Spring AI 2.1 (starters MCP) · Spring Data JPA · H2 · Gemini (Google GenAI)

## Outils MCP exposés

| Outil | Rôle |
|---|---|
| `rechercherProduits` | Recherche par mot-clé ou catégorie, avec la quantité en stock |
| `enregistrerVente` | Enregistre une sortie de stock (référence, quantité) |
| `produitsEnAlerte` | Liste les produits dont le stock est ≤ seuil d'alerte |
| `passerCommande` | Crée une commande fournisseur pour un produit |
| `receptionnerCommande` | Marque une commande RECUE et augmente le stock |
| `valeurStock` | Valeur totale du stock et répartition par catégorie |

## Règles métier

- une vente est refusée si la quantité demandée dépasse le stock
- on ne peut pas passer une seconde commande EN_ATTENTE pour le même produit
- chaque vente et chaque réception crée un mouvement de stock
- en cas d'erreur, l'outil renvoie un message clair

## Données

Modèle : `Produit`, `Fournisseur`, `Mouvement`, `CommandeFournisseur`. Un jeu de données initial (25 produits, 4 fournisseurs) est chargé au démarrage dans une base H2 en mémoire. Diagramme de classe : [`docs/`](docs).

## Lancer le projet

1. Démarrer le serveur (port 8081) :
   ```
   cd smartstock-mcp-server
   mvnw spring-boot:run
   ```
2. Définir la clé du LLM dans une variable d'environnement, puis démarrer le client (port 8080) :
   ```
   set GEMINI_API_KEY=votre_cle
   cd smartstock-mcp-client
   mvnw spring-boot:run
   ```
3. Ouvrir http://localhost:8080

## Test du serveur avec MCP Inspector

```
npx @modelcontextprotocol/inspector
```

Transport **Streamable HTTP**, URL `http://localhost:8081/mcp`. Captures dans [`docs/images`](docs/images).

## Scénarios de démonstration prévus

1. « Combien de souris sans fil reste-t-il ? »
2. « J'ai vendu 3 claviers réf. CLV-102. » → sortie de stock
3. « Quels produits sont en rupture ? Commande-les. » → deux outils enchaînés
4. Vente d'une quantité supérieure au stock → refus expliqué
5. « Quelle est la valeur de mon stock ? »