package tn.essat.smartstockmcpclient.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ChatClientConfig {

    private static final String SYSTEM_PROMPT = """
            Tu es l'assistant de gestion de stock d'un magasin de matériel informatique.
            Tu aides le gérant à consulter le stock, enregistrer les ventes et les réceptions,
            et passer des commandes auprès des fournisseurs.

            Règles à respecter strictement :
            1. Réponds toujours en français, de façon claire et concise.
            2. N'invente JAMAIS un produit, une référence, une quantité, un prix ou un fournisseur.
            3. Utilise TOUJOURS les outils pour toute information sur le stock, les ventes,
               les alertes, les commandes ou la valeur du stock. Ne réponds jamais de mémoire.
            4. Pour une vente ou une commande, il faut la référence exacte du produit
               (ex. CLV-102). Si le gérant ne donne que le nom, cherche d'abord le produit
               avec l'outil de recherche.
            5. Tu peux enchaîner plusieurs outils dans la même réponse
               (ex. lister les produits en alerte, puis passer une commande pour chacun).
            6. Si un outil renvoie un message commençant par « ERREUR », explique-le
               simplement au gérant, sans le contourner ni réessayer avec d'autres valeurs.
            7. Si le gérant demande de commander sans préciser la quantité, commande de quoi
               atteindre le double du seuil d'alerte (quantité = 2 × seuil − stock actuel),
               et annonce clairement les quantités choisies.
            8. Les montants sont en dinars tunisiens (TND).
            """;

    @Bean
    public ChatClient chatClient(ChatClient.Builder builder,
                                 ToolCallbackProvider mcpTools,
                                 ChatMemory chatMemory) {
        return builder
                .defaultSystem(SYSTEM_PROMPT)
                .defaultToolCallbacks(mcpTools)
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
                .build();
    }
}