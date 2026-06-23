package com.camecac.spring.ai.sprinai;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class SpringAiApplication implements CommandLineRunner {

	@Autowired
	ChatClient.Builder builder;

	public static void main(String[] args) {
		SpringApplication.run(SpringAiApplication.class, args);
	}

	@Override
	public void run(String... args) throws Exception {
		System.out.println("Spring AI Application is running...");
		//ChatClient chatClient = builder.build();
		//var response = chatClient.prompt("Hello, how are you?");
		//System.out.println("AI Response: " + response.call().content());

	}
}
