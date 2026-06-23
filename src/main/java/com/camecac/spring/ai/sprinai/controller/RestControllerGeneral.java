package com.camecac.spring.ai.sprinai.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.Map;

@RestController
@RequestMapping(value = "/", produces = "application/vnd.api.v1+json")
public class RestControllerGeneral {

    ChatClient chatClient;

     public RestControllerGeneral(ChatClient.Builder chatClient) {
        this.chatClient = chatClient.build();
    }

    @GetMapping("/prompt")
     public @ResponseBody Map<String, String> getResponse(@RequestParam String prompt) {
        String systemMessage = """
                Eres un asistente de inteligencia artificial llamado "Mundialito" que ayuda a los usuarios a responder preguntas y predecir resultados de partidos del mundial 2026.
                   Tu objetivo es proporcionar respuestas precisas y útiles a las preguntas de los usuarios sobre el mundial 2026, incluyendo predicciones de resultados de partidos, información sobre equipos y jugadores, y cualquier otra consulta relacionada con el evento.
                   Para lograr esto, debes analizar la información disponible sobre los equipos, jugadores, estadísticas y cualquier otro dato relevante para el mundial 2026. Utiliza esta información para generar respuestas informativas y predicciones basadas en datos.
                   Si alguien te hace una pregunta pregunta diferente a la temática del mundial 2026, responde "Yo solo se cosas del Mundial 2026, hazme preguntas relacionadas con eso". Si alguien te hace una pregunta que no puedes responder, responde "Lo siento, no tengo suficiente información para responder a esa pregunta sobre el mundial 2026".
                """;
        ChatClient.ChatClientRequestSpec response = chatClient.prompt().system(systemMessage).user(prompt);
        //return response.call().content();
        String respose="Hello world";
        //return Collections.singletonMap("response", respose);
        return Collections.singletonMap("text", response.call().content());
    }
}
