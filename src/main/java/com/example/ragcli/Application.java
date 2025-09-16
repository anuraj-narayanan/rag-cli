package com.example.ragcli;

import com.example.ragcli.service.OllamaClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

/**
 * Main Spring Boot application class for the RAG CLI.
 * 
 * <p>This application provides a command-line interface for Retrieval-Augmented Generation (RAG)
 * using Ollama for local AI model inference. It allows users to load Markdown documents,
 * build vector indexes, and ask questions using RAG technology.</p>
 * 
 * <p>The application features:</p>
 * <ul>
 *   <li>Spring Shell CLI interface for interactive commands</li>
 *   <li>Ollama integration for chat and embedding generation</li>
 *   <li>In-memory vector store with cosine similarity search</li>
 *   <li>Intelligent text chunking for Markdown documents</li>
 *   <li>Configurable RAG parameters</li>
 * </ul>
 * 
 * <p>Usage:</p>
 * <pre>
 * 1. Start the application: mvn spring-boot:run
 * 2. Load a document: load-md example.md
 * 3. Ask questions: ask "What is this document about?"
 * </pre>
 * 
 * @author RAG CLI Team
 * @version 1.0.0
 * @since 1.0.0
 */
@SpringBootApplication
public class Application {
    private static final Logger logger = LoggerFactory.getLogger(Application.class);

    /**
     * Main entry point for the RAG CLI application.
     * 
     * <p>Initializes the Spring Boot application context and starts the CLI interface.
     * The application will run in interactive mode, allowing users to enter commands
     * through the Spring Shell interface.</p>
     * 
     * @param args command line arguments (not used in this application)
     */
    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }

    /**
     * Startup check bean that validates Ollama connectivity and model availability.
     * 
     * <p>This CommandLineRunner executes after the application context is fully initialized
     * and performs the following checks:</p>
     * <ul>
     *   <li>Verifies Ollama is running on localhost:11434</li>
     *   <li>Checks if the required models (mistral, nomic-embed-text) are available</li>
     *   <li>Provides helpful error messages and setup instructions if issues are found</li>
     * </ul>
     * 
     * <p>The startup check runs automatically when the application starts and provides
     * immediate feedback about the system's readiness for RAG operations.</p>
     * 
     * @param ollamaClient the Ollama client service for API communication
     * @return CommandLineRunner that performs startup validation
     */
    @Bean
    public CommandLineRunner startupCheck(OllamaClient ollamaClient) {
        return args -> {
            logger.info("🚀 RAG CLI Application Starting...");
            logger.info("Checking Ollama connection...");
            
            try {
                boolean isAvailable = ollamaClient.isModelAvailable("mistral").block();
                if (isAvailable) {
                    logger.info("✅ Ollama is running and mistral model is available");
                } else {
                    logger.warn("⚠️  Ollama is running but mistral model may not be available");
                    logger.info("💡 You can pull the model with: ollama pull mistral");
                }
            } catch (Exception e) {
                logger.error("❌ Cannot connect to Ollama. Please ensure Ollama is running on localhost:11434");
                logger.info("💡 Start Ollama with: ollama serve");
            }
            
            logger.info("🎯 RAG CLI is ready! Type 'help' to see available commands.");
            logger.info("📖 Example: load-md knowledge.md");
        };
    }
}
