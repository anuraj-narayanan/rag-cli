package com.example.ragcli.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration properties for Ollama API integration.
 * 
 * <p>This class holds all configuration parameters related to Ollama API communication,
 * including model selection, API endpoints, and generation parameters. The configuration
 * is automatically populated from application.yml using Spring Boot's configuration
 * properties binding.</p>
 * 
 * <p>Configuration properties are prefixed with 'ollama' in the YAML file:</p>
 * <pre>
 * ollama:
 *   base-url: http://localhost:11434
 *   model: mistral
 *   embedding-model: nomic-embed-text
 *   max-tokens: 1000
 *   temperature: 0.7
 * </pre>
 * 
 * <p>Default values are provided for all properties to ensure the application
 * can start without explicit configuration.</p>
 * 
 * @author RAG CLI Team
 * @version 1.0.0
 * @since 1.0.0
 * @see org.springframework.boot.context.properties.ConfigurationProperties
 */
@Configuration
@ConfigurationProperties(prefix = "ollama")
public class OllamaConfig {
    
    /**
     * Base URL for the Ollama API server.
     * 
     * <p>This is the root URL where the Ollama server is running. The default
     * value assumes Ollama is running locally on the standard port.</p>
     * 
     * <p>Example values:</p>
     * <ul>
     *   <li>http://localhost:11434 (local default)</li>
     *   <li>http://192.168.1.100:11434 (remote server)</li>
     *   <li>https://ollama.example.com (HTTPS endpoint)</li>
     * </ul>
     */
    private String baseUrl = "http://localhost:11434";
    
    /**
     * Chat model name for text generation.
     * 
     * <p>This model is used for generating responses to user questions in the RAG workflow.
     * The model must be available in the Ollama instance and support the chat API format.</p>
     * 
     * <p>Popular models include:</p>
     * <ul>
     *   <li>mistral - Fast, efficient model</li>
     *   <li>llama2 - Meta's Llama 2 model</li>
     *   <li>codellama - Code-focused model</li>
     *   <li>llava - Vision-language model</li>
     * </ul>
     */
    private String model = "mistral";
    
    /**
     * Embedding model name for vector generation.
     * 
     * <p>This model is used to generate vector embeddings for document chunks and user queries.
     * The model must support the embeddings API and produce consistent vector dimensions.</p>
     * 
     * <p>Recommended embedding models:</p>
     * <ul>
     *   <li>nomic-embed-text - High-quality text embeddings (768 dimensions)</li>
     *   <li>all-minilm - Smaller, faster model (384 dimensions)</li>
     *   <li>mxbai-embed-large - Large model with high accuracy</li>
     * </ul>
     */
    private String embeddingModel = "nomic-embed-text";
    
    /**
     * Maximum number of tokens to generate in chat responses.
     * 
     * <p>This parameter controls the maximum length of generated responses. Higher values
     * allow for longer, more detailed answers but may increase response time and cost.</p>
     * 
     * <p>Typical values:</p>
     * <ul>
     *   <li>500-1000: Short, concise answers</li>
     *   <li>1000-2000: Medium-length responses</li>
     *   <li>2000+: Long, detailed explanations</li>
     * </ul>
     */
    private int maxTokens = 1000;
    
    /**
     * Temperature parameter for response generation.
     * 
     * <p>Controls the randomness and creativity of generated responses. Lower values
     * produce more focused, deterministic answers, while higher values increase
     * creativity and variation.</p>
     * 
     * <p>Value ranges:</p>
     * <ul>
     *   <li>0.0-0.3: Very focused, deterministic</li>
     *   <li>0.4-0.7: Balanced creativity and focus</li>
     *   <li>0.8-1.0: High creativity, more random</li>
     * </ul>
     */
    private double temperature = 0.7;

    /**
     * Gets the base URL for the Ollama API server.
     * 
     * @return the base URL string
     */
    public String getBaseUrl() {
        return baseUrl;
    }

    /**
     * Sets the base URL for the Ollama API server.
     * 
     * @param baseUrl the base URL string
     */
    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    /**
     * Gets the chat model name for text generation.
     * 
     * @return the model name string
     */
    public String getModel() {
        return model;
    }

    /**
     * Sets the chat model name for text generation.
     * 
     * @param model the model name string
     */
    public void setModel(String model) {
        this.model = model;
    }

    /**
     * Gets the embedding model name for vector generation.
     * 
     * @return the embedding model name string
     */
    public String getEmbeddingModel() {
        return embeddingModel;
    }

    /**
     * Sets the embedding model name for vector generation.
     * 
     * @param embeddingModel the embedding model name string
     */
    public void setEmbeddingModel(String embeddingModel) {
        this.embeddingModel = embeddingModel;
    }

    /**
     * Gets the maximum number of tokens for chat responses.
     * 
     * @return the maximum token count
     */
    public int getMaxTokens() {
        return maxTokens;
    }

    /**
     * Sets the maximum number of tokens for chat responses.
     * 
     * @param maxTokens the maximum token count
     */
    public void setMaxTokens(int maxTokens) {
        this.maxTokens = maxTokens;
    }

    /**
     * Gets the temperature parameter for response generation.
     * 
     * @return the temperature value (0.0 to 1.0)
     */
    public double getTemperature() {
        return temperature;
    }

    /**
     * Sets the temperature parameter for response generation.
     * 
     * @param temperature the temperature value (0.0 to 1.0)
     */
    public void setTemperature(double temperature) {
        this.temperature = temperature;
    }
}
