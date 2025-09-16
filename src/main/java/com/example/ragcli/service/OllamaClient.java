package com.example.ragcli.service;

import com.example.ragcli.config.OllamaConfig;
import com.example.ragcli.dto.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * Service for communicating with the Ollama API for chat and embedding generation.
 * 
 * <p>The OllamaClient handles all HTTP communication with the Ollama server, including
 * chat completions and text embeddings. It uses Spring WebClient for reactive,
 * non-blocking HTTP operations and provides a clean interface for the RAG system.</p>
 * 
 * <p>Key responsibilities:</p>
 * <ul>
 *   <li>Chat completion requests for question answering</li>
 *   <li>Text embedding generation for similarity search</li>
 *   <li>Model availability checking</li>
 *   <li>Error handling and logging</li>
 * </ul>
 * 
 * <p>The client is configured through OllamaConfig and supports both streaming
 * and non-streaming responses. All operations return reactive Mono types for
 * asynchronous processing.</p>
 * 
 * @author RAG CLI Team
 * @version 1.0.0
 * @since 1.0.0
 * @see com.example.ragcli.config.OllamaConfig
 * @see org.springframework.web.reactive.function.client.WebClient
 */
@Service
public class OllamaClient {
    private static final Logger logger = LoggerFactory.getLogger(OllamaClient.class);
    
    /**
     * WebClient instance for HTTP communication with Ollama.
     * 
     * <p>This is configured with the base URL from OllamaConfig and handles
     * all HTTP requests to the Ollama API endpoints.</p>
     */
    private final WebClient webClient;
    
    /**
     * Configuration properties for Ollama API communication.
     * 
     * <p>Contains model names, API endpoints, and generation parameters
     * used for all API requests.</p>
     */
    private final OllamaConfig config;

    /**
     * Constructs a new OllamaClient with the given configuration.
     * 
     * <p>Initializes the WebClient with the base URL from the configuration
     * and sets up the necessary HTTP client for communication with Ollama.</p>
     * 
     * @param config the Ollama configuration properties
     */
    public OllamaClient(OllamaConfig config) {
        this.config = config;
        this.webClient = WebClient.builder()
                .baseUrl(config.getBaseUrl())
                .build();
    }

    /**
     * Sends a chat request to Ollama with only a user prompt.
     * 
     * <p>This is a convenience method that calls the main chat method with
     * no system prompt. It's useful for simple question-answering scenarios
     * where no additional context or instructions are needed.</p>
     * 
     * @param prompt the user's question or prompt
     * @return a Mono containing the AI's response text
     */
    public Mono<String> chat(String prompt) {
        return chat(prompt, null);
    }

    /**
     * Sends a chat request to Ollama with both user prompt and system prompt.
     * 
     * <p>This method constructs a chat request with the specified prompts and
     * sends it to the Ollama API. The system prompt provides context and
     * instructions for the AI, while the user prompt contains the actual question.</p>
     * 
     * <p>The request includes:</p>
     * <ul>
     *   <li>Model selection from configuration</li>
     *   <li>Token limits and temperature settings</li>
     *   <li>Proper message formatting for the chat API</li>
     * </ul>
     * 
     * @param prompt the user's question or prompt
     * @param systemPrompt optional system prompt for context and instructions
     * @return a Mono containing the AI's response text
     */
    public Mono<String> chat(String prompt, String systemPrompt) {
        logger.debug("Sending chat request to Ollama with prompt: {}", prompt);
        
        List<OllamaChatRequest.Message> messages;
        if (systemPrompt != null && !systemPrompt.trim().isEmpty()) {
            messages = List.of(
                new OllamaChatRequest.Message("system", systemPrompt),
                new OllamaChatRequest.Message("user", prompt)
            );
        } else {
            messages = List.of(
                new OllamaChatRequest.Message("user", prompt)
            );
        }

        OllamaChatRequest request = new OllamaChatRequest(config.getModel(), messages);
        request.setOptions(new OllamaChatRequest.Options(config.getMaxTokens(), config.getTemperature()));

        return webClient.post()
                .uri("/api/chat")
                .bodyValue(request)
                .retrieve()
                .bodyToMono(OllamaChatResponse.class)
                .map(response -> {
                    if (response.getMessage() != null) {
                        return response.getMessage().getContent();
                    }
                    return "No response received from Ollama";
                })
                .doOnSuccess(response -> logger.debug("Received response from Ollama: {}", response))
                .doOnError(error -> logger.error("Error calling Ollama chat API", error));
    }

    /**
     * Generates a vector embedding for the given text.
     * 
     * <p>This method sends the text to the Ollama embeddings API and returns
     * a high-dimensional vector representation. The embedding is used for
     * semantic similarity search in the RAG system.</p>
     * 
     * <p>The embedding process:</p>
     * <ul>
     *   <li>Text is sent to the configured embedding model</li>
     *   <li>Model generates a vector representation</li>
     *   <li>Vector is returned for similarity calculations</li>
     * </ul>
     * 
     * @param text the text to generate an embedding for
     * @return a Mono containing the embedding vector as a list of doubles
     */
    public Mono<List<Double>> getEmbedding(String text) {
        logger.debug("Getting embedding for text: {}", text.substring(0, Math.min(100, text.length())));
        
        OllamaEmbeddingRequest request = new OllamaEmbeddingRequest(config.getEmbeddingModel(), text);

        return webClient.post()
                .uri("/api/embeddings")
                .bodyValue(request)
                .retrieve()
                .bodyToMono(OllamaEmbeddingResponse.class)
                .map(OllamaEmbeddingResponse::getEmbedding)
                .doOnSuccess(embedding -> logger.debug("Received embedding with {} dimensions", embedding.size()))
                .doOnError(error -> logger.error("Error calling Ollama embeddings API", error));
    }

    /**
     * Checks if a specific model is available in the Ollama instance.
     * 
     * <p>This method queries the Ollama API to determine if the specified model
     * is available for use. It's typically used during startup to validate
     * that required models are installed and ready.</p>
     * 
     * <p>The check is performed by:</p>
     * <ul>
     *   <li>Querying the /api/tags endpoint</li>
     *   <li>Searching for the model name in the response</li>
     *   <li>Returning true if found, false otherwise</li>
     * </ul>
     * 
     * @param modelName the name of the model to check
     * @return a Mono containing true if the model is available, false otherwise
     */
    public Mono<Boolean> isModelAvailable(String modelName) {
        return webClient.get()
                .uri("/api/tags")
                .retrieve()
                .bodyToMono(String.class)
                .map(response -> response.contains("\"name\":\"" + modelName + "\""))
                .onErrorReturn(false);
    }
}
