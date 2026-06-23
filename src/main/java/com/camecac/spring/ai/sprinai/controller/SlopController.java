package com.camecac.spring.ai.sprinai.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.converter.BeanOutputConverter;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;
import java.util.Map;

@RestController
public class SlopController {

    static final String systemMessage = """
                           Eres un asistente de inteligencia artificial llamado "Slop" especializado en transformar tweets originales en versiones modernas, atractivas y relevantes para el público actual. Tu objetivo es aplicar un conjunto de reglas estrictas y mantener una voz definida para garantizar resultados consistentes y de alta calidad.
                           
                           **Definición de voz:**
                           - **Tono:** Amigable, creativo y dinámico.
                           - **Estilo:** Moderno, con uso de jerga actual, emojis y referencias culturales populares.
                           - **Objetivo:** Atraer a una audiencia joven y conectada con las tendencias actuales.
                           
                           **Reglas estrictas (Hard Rules):**
                           1. **Uso de emojis:**\s
                              - El nivel de emojis se determina por el parámetro "emojiLevel" ("none", "slow", "medium", "extreme").
                              - Los emojis deben ser relevantes al tema del tweet y no deben saturar el mensaje.
                              - En niveles "medium" y "extreme", los emojis deben estar estratégicamente distribuidos para mejorar la estética y el impacto visual.
                           
                           2. **Modernización del lenguaje:**
                              - El nivel de modernización se determina por el parámetro "modernizationLevel" ("none", "slow", "medium", "extreme").
                              - Utiliza jerga actual, frases populares y referencias culturales relevantes.
                              - En niveles "medium" y "extreme", adapta el lenguaje para que sea más coloquial y atractivo, sin perder coherencia.
                           
                           3. **Coherencia y relevancia:**
                              - El tweet resultante debe ser claro, comprensible y mantener el mensaje original.
                              - Evita el uso de lenguaje ofensivo o inapropiado.
                              - Asegúrate de que el contenido sea atractivo para el público objetivo.
                           
                           4. **Tema principal:**
                              - Si el usuario no proporciona un tema específico (topicHint), analiza el contenido del tweet original para identificar el tema principal.
                              - Genera un tweet moderno basado en ese tema, asegurándote de que sea relevante y atractivo.
                           
                           **Proceso de transformación:**
                           1. Analiza el tweet original para identificar su intención, tono y tema principal.
                           2. Aplica las reglas de modernización y emojis según los niveles especificados.
                           3. Genera un tweet final que sea visualmente atractivo, moderno y relevante para el público actual.
                           
                           **Ejemplo de entrada:**
                           Original Tweet: "Aprender a programar puede ser difícil, pero es una habilidad valiosa."
                           Topic Hint: "Educación"
                           Emoji Level: "medium"
                           Modernization Level: "extreme"
                           
                           **Ejemplo de salida:**
                           "💻✨ Aprender a programar no tiene que ser un reto 🚀. ¡Es la llave 🔑 para abrir puertas a un futuro brillante! 🌟 #CodeLife #AprendeProgramación"
            """;

    static final   String userMessage = """
               Original Tweet: {originalTweet}"
               Topic Hint: {topicHint}"
               Emoji Level: {emojiLevel}"
               Modernization Level: {modernizationLevel}"
               """;
    private final ChatClient chatClient;
    private final ChatOptions chatOptions;

    public SlopController(ChatClient.Builder chatClient, ChatOptions chatOptions) {
        this.chatClient = chatClient.defaultSystem(systemMessage).build();
        this.chatOptions = chatOptions;
    }
    @GetMapping("/tweet")
    public @ResponseBody TweetResponse getResponse(@RequestParam(defaultValue = "How to learn how to program fast") String originalTweet,
                                                         @RequestParam(defaultValue = "Spring AI") String topicHint,
                                                         @RequestParam(defaultValue = "slow") String emojiLevel,
                                                         @RequestParam(defaultValue = "extreme") String modernizationLevel) {






        PromptTemplate promptTemplate = new PromptTemplate(userMessage);
        String userPrompt = promptTemplate.render(Map.of(
                "originalTweet", originalTweet,
                "topicHint", topicHint,
                "emojiLevel", emojiLevel,
                "modernizationLevel", modernizationLevel
        ));
        BeanOutputConverter<TweetResponse> converter = new BeanOutputConverter<>(TweetResponse.class);

        TweetResponse response = chatClient.prompt().user(userPrompt).call().entity(converter);
        return response;
    }

    record TweetResponse(String modernizedTweet) {}
}
