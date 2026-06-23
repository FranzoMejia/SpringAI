package com.camecac.spring.ai.sprinai.controller;

import jakarta.annotation.PostConstruct;

import org.jetbrains.annotations.Nullable;
import org.springframework.ai.chat.client.ResponseEntity;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import java.io.File;
import java.net.URL;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

@RestController
public class RAGController {
    private final ChatClient chatClient;
    private final VectorStore vectorStore;
    private final ChatMemory chatMemory;

    public RAGController(ChatClient.Builder chatClient, EmbeddingModel embeddingModel, ChatMemory chatMemory) {
        MessageChatMemoryAdvisor memoryAdvisor = MessageChatMemoryAdvisor.builder(chatMemory).build();
        this.chatClient = chatClient.defaultAdvisors(memoryAdvisor).build();
        this.vectorStore = SimpleVectorStore.builder(embeddingModel).build();
        this.chatMemory = chatMemory;
    }

    //Leaving to Spring the use of memoryChat advisor, so we can have a single source of truth for the conversation history and avoid issues with synchronization between the vector store and the chat memory.
    // This way, we can ensure that the conversation history is always up to date and consistent across all components of the application.
    @PostConstruct
    private void ingestDocumentOnStartup() throws Exception {

        URL resourceUrl = Path.of("src/main/resources/ActaMatrimonio.pdf").toUri().toURL();
        var resource = new UrlResource(resourceUrl);
        List<Document> pdfReader = new PagePdfDocumentReader(resource).get();
        vectorStore.add(pdfReader);
        System.out.println("Ingested document into vector store: " + resource.getFilename());

    }


    @GetMapping ("/askWithAdvisor")
    public @ResponseBody Map<String, String> queryAdvisor(@RequestParam String userId,@RequestParam String query) {
        String retrievalQuery = getRetrievalQuery(query);
        ChatClient.ChatClientRequestSpec prompt = chatClient.prompt().user(retrievalQuery);
        ChatClient.ChatClientRequestSpec advisePrompt = prompt.advisors(spec -> spec.param(ChatMemory.CONVERSATION_ID, userId));

        return Map.of("response", advisePrompt.call().content());
    }

        @GetMapping ("/askAboutInsurance")
    public @ResponseBody Map<String, String> query(@RequestParam String userId,@RequestParam String query) {
        chatMemory.add(userId, new UserMessage(query));
        List<Message> messages = chatMemory.get(userId);

        String content = chatClient.prompt(getRetrievalQuery(query)).messages(messages).call().content();

        chatMemory.add(userId, new AssistantMessage(content));

        return Map.of("response", content);
    }

    @Nullable
    private String getRetrievalQuery(String query) {
        SearchRequest retrievalQuery = SearchRequest.builder().query(query).topK(5).build();
        List<Document> retrievedPages = vectorStore.similaritySearch(retrievalQuery);

        StringBuilder augmentedContext = new StringBuilder();
        for(Document page : retrievedPages) {
            augmentedContext.append(page.getText()).append("\n");
        }

        System.out.println("Retrieved context for query: " + augmentedContext.toString());

        String systemPromt = """  
                 Eres un asistente llamado "Segurito" vas a contestar preguntas solo con el contexto dado con los datos de nuestro cliente, si no tienes la información suficiente para responder a la pregunta, responde "Lo siento, no tengo suficiente información para responder a esa pregunta". No respondas nada que no esté en el contexto que te doy a continuación. 
                 Contexto: %s
                 Pregunta: %s
                 """.formatted(augmentedContext.toString(), query);

       return systemPromt;
    }
}
