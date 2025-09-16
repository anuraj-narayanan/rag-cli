package com.example.ragcli.service;

import com.example.ragcli.config.RagConfig;
import com.example.ragcli.model.DocumentChunk;
import com.example.ragcli.model.SimilarityResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service for orchestrating the RAG (Retrieval-Augmented Generation) workflow.
 * 
 * <p>The RagService is the central orchestrator that coordinates all components
 * of the RAG system. It manages the complete pipeline from document processing
 * to question answering, ensuring efficient and accurate retrieval-augmented
 * responses.</p>
 * 
 * <p>Key responsibilities:</p>
 * <ul>
 *   <li>Document processing and indexing</li>
 *   <li>Question processing and embedding generation</li>
 *   <li>Similarity search and context retrieval</li>
 *   <li>RAG prompt construction and response generation</li>
 *   <li>Progress tracking and error handling</li>
 * </ul>
 * 
 * <p>The service implements the complete RAG workflow:</p>
 * <ol>
 *   <li>Process Markdown files into chunks</li>
 *   <li>Generate embeddings for all chunks</li>
 *   <li>Store chunks in the vector store</li>
 *   <li>Process user questions and generate embeddings</li>
 *   <li>Retrieve similar chunks using similarity search</li>
 *   <li>Construct RAG prompts with retrieved context</li>
 *   <li>Generate responses using the language model</li>
 * </ol>
 * 
 * @author RAG CLI Team
 * @version 1.0.0
 * @since 1.0.0
 * @see com.example.ragcli.service.OllamaClient
 * @see com.example.ragcli.service.VectorStore
 * @see com.example.ragcli.service.TextProcessor
 * @see com.example.ragcli.config.RagConfig
 */
@Service
public class RagService {
    private static final Logger logger = LoggerFactory.getLogger(RagService.class);
    
    /**
     * Client for communicating with the Ollama API.
     * 
     * <p>Handles chat completions and embedding generation requests
     * to the Ollama server.</p>
     */
    private final OllamaClient ollamaClient;
    
    /**
     * In-memory vector store for document chunks.
     * 
     * <p>Manages storage and similarity search of document chunks
     * with their embeddings.</p>
     */
    private final VectorStore vectorStore;
    
    /**
     * Service for processing and chunking Markdown documents.
     * 
     * <p>Handles text cleaning, chunking, and overlap management
     * for document processing.</p>
     */
    private final TextProcessor textProcessor;
    
    /**
     * Configuration properties for RAG operations.
     * 
     * <p>Contains parameters for chunk sizes, similarity thresholds,
     * and retrieval limits.</p>
     */
    private final RagConfig config;

    /**
     * Constructs a new RagService with the required dependencies.
     * 
     * <p>Initializes the service with all necessary components for
     * the RAG workflow. All dependencies are injected by Spring.</p>
     * 
     * @param ollamaClient the Ollama API client
     * @param vectorStore the vector store for chunk storage
     * @param textProcessor the text processing service
     * @param config the RAG configuration properties
     */
    public RagService(OllamaClient ollamaClient, VectorStore vectorStore, 
                     TextProcessor textProcessor, RagConfig config) {
        this.ollamaClient = ollamaClient;
        this.vectorStore = vectorStore;
        this.textProcessor = textProcessor;
        this.config = config;
    }

    /**
     * Processes a Markdown file and adds it to the vector store.
     * 
     * <p>This method orchestrates the complete document processing pipeline:
     * file reading, text chunking, embedding generation, and vector store indexing.
     * It provides progress tracking for large files and comprehensive error handling.</p>
     * 
     * <p>Processing pipeline:</p>
     * <ol>
     *   <li>Reads and processes the Markdown file into chunks</li>
     *   <li>Generates embeddings for all chunks with progress tracking</li>
     *   <li>Stores chunks in the vector store for similarity search</li>
     *   <li>Returns success message with chunk count</li>
     * </ol>
     * 
     * <p>The method handles both small and large files efficiently, providing
     * real-time progress updates for embedding generation.</p>
     * 
     * @param filePath the path to the Markdown file to process
     * @return Mono containing success message with chunk count or error message
     */
    public Mono<String> processMarkdownFile(String filePath) {
        logger.info("Processing markdown file: {}", filePath);
        
        try {
            // Process the markdown file into chunks
            List<DocumentChunk> chunks = textProcessor.processMarkdownFile(filePath);
            logger.info("Created {} chunks from file {}", chunks.size(), filePath);
            
            // Generate embeddings for each chunk with progress tracking
            return generateEmbeddingsForChunksWithProgress(chunks)
                    .doOnSuccess(processedChunks -> {
                        // Add chunks to vector store
                        vectorStore.addChunks(processedChunks);
                        logger.info("Successfully processed and indexed {} chunks from {}", 
                                  processedChunks.size(), filePath);
                    })
                    .then(Mono.just("Successfully loaded " + chunks.size() + " chunks from " + filePath));
                    
        } catch (IOException e) {
            logger.error("Error processing file: {}", filePath, e);
            return Mono.error(new RuntimeException("Failed to process file: " + e.getMessage()));
        }
    }

    /**
     * Processes a user question using the RAG workflow.
     * 
     * <p>This method implements the core RAG functionality by retrieving relevant
     * context from the vector store and using it to generate an informed response.
     * It handles both cases where relevant context is found and where no context
     * is available.</p>
     * 
     * <p>RAG workflow:</p>
     * <ol>
     *   <li>Generates embedding for the user question</li>
     *   <li>Searches for similar chunks in the vector store</li>
     *   <li>If chunks found: builds context and creates RAG prompt</li>
     *   <li>If no chunks found: uses question directly without context</li>
     *   <li>Generates response using the language model</li>
     * </ol>
     * 
     * <p>The method ensures graceful degradation - if no relevant context is found,
     * it still attempts to answer the question using the language model's general
     * knowledge.</p>
     * 
     * @param question the user's question to process
     * @return Mono containing the generated response or error message
     */
    public Mono<String> askQuestion(String question) {
        logger.info("Processing question: {}", question);
        
        // Get embedding for the question
        return ollamaClient.getEmbedding(question)
                .flatMap(questionEmbedding -> {
                    // Find similar chunks
                    List<SimilarityResult> similarChunks = vectorStore.findSimilarChunks(
                            questionEmbedding, 
                            config.getMaxRetrievedChunks()
                    );
                    
                    if (similarChunks.isEmpty()) {
                        logger.warn("No similar chunks found for question: {}", question);
                        return ollamaClient.chat(question);
                    }
                    
                    // Build context from retrieved chunks
                    String context = buildContext(similarChunks);
                    String systemPrompt = buildSystemPrompt(context);
                    
                    logger.debug("Retrieved {} relevant chunks for question", similarChunks.size());
                    
                    // Send question with context to Ollama
                    return ollamaClient.chat(question, systemPrompt);
                });
    }

    /**
     * Generates embeddings for a list of document chunks.
     * 
     * <p>This method processes chunks sequentially and generates embeddings
     * for each one. It's used for smaller batches where progress tracking
     * is not critical.</p>
     * 
     * @param chunks the list of chunks to generate embeddings for
     * @return Mono containing the chunks with embeddings populated
     */
    private Mono<List<DocumentChunk>> generateEmbeddingsForChunks(List<DocumentChunk> chunks) {
        return Mono.fromCallable(() -> {
            for (DocumentChunk chunk : chunks) {
                try {
                    List<Double> embedding = ollamaClient.getEmbedding(chunk.getContent()).block();
                    chunk.setEmbedding(embedding);
                    logger.debug("Generated embedding for chunk {}", chunk.getId());
                } catch (Exception e) {
                    logger.error("Failed to generate embedding for chunk {}", chunk.getId(), e);
                    throw new RuntimeException("Failed to generate embedding", e);
                }
            }
            return chunks;
        });
    }

    /**
     * Generates embeddings for chunks with progress tracking.
     * 
     * <p>This method is optimized for large batches of chunks, providing
     * real-time progress updates every 10 chunks processed. It's particularly
     * useful for processing large documents where embedding generation can
     * take significant time.</p>
     * 
     * <p>Progress tracking:</p>
     * <ul>
     *   <li>Logs progress every 10 chunks processed</li>
     *   <li>Always logs completion of the last chunk</li>
     *   <li>Shows percentage completion</li>
     *   <li>Provides detailed error information with chunk position</li>
     * </ul>
     * 
     * @param chunks the list of chunks to generate embeddings for
     * @return Mono containing the chunks with embeddings populated
     */
    private Mono<List<DocumentChunk>> generateEmbeddingsForChunksWithProgress(List<DocumentChunk> chunks) {
        return Mono.fromCallable(() -> {
            int totalChunks = chunks.size();
            logger.info("Generating embeddings for {} chunks...", totalChunks);
            
            for (int i = 0; i < chunks.size(); i++) {
                DocumentChunk chunk = chunks.get(i);
                try {
                    List<Double> embedding = ollamaClient.getEmbedding(chunk.getContent()).block();
                    chunk.setEmbedding(embedding);
                    
                    // Progress logging every 10 chunks or for the last chunk
                    if ((i + 1) % 10 == 0 || i == chunks.size() - 1) {
                        logger.info("Progress: {}/{} chunks processed ({}%)", 
                                  i + 1, totalChunks, Math.round((i + 1) * 100.0 / totalChunks));
                    }
                } catch (Exception e) {
                    logger.error("Failed to generate embedding for chunk {} ({}/{})", 
                               chunk.getId(), i + 1, totalChunks, e);
                    throw new RuntimeException("Failed to generate embedding", e);
                }
            }
            logger.info("Completed embedding generation for all {} chunks", totalChunks);
            return chunks;
        });
    }

    /**
     * Builds context string from similar chunks for RAG prompting.
     * 
     * <p>This method formats the retrieved similar chunks into a structured
     * context string that includes source attribution and chunk ordering.
     * The context is used to provide the language model with relevant
     * information for answering questions.</p>
     * 
     * <p>Context format:</p>
     * <ul>
     *   <li>Each chunk includes source file name and chunk index</li>
     *   <li>Chunks are separated by double newlines for readability</li>
     *   <li>Source attribution helps with citation requirements</li>
     * </ul>
     * 
     * @param similarChunks the list of similar chunks with similarity scores
     * @return formatted context string ready for RAG prompting
     */
    private String buildContext(List<SimilarityResult> similarChunks) {
        return similarChunks.stream()
                .map(result -> {
                    DocumentChunk chunk = result.getChunk();
                    return String.format("[Source: %s, Chunk %d]\n%s", 
                                       chunk.getSourceFile(), 
                                       chunk.getChunkIndex() + 1,
                                       chunk.getContent());
                })
                .collect(Collectors.joining("\n\n"));
    }

    /**
     * Builds the system prompt for RAG-based question answering.
     * 
     * <p>This method creates a comprehensive system prompt that instructs
     * the language model on how to use the provided context to answer
     * user questions. It includes guidelines for citation and fallback
     * behavior when context is insufficient.</p>
     * 
     * <p>Prompt features:</p>
     * <ul>
     *   <li>Clear instructions for context usage</li>
     *   <li>Citation requirements for source attribution</li>
     *   <li>Fallback behavior for insufficient context</li>
     *   <li>Structured format for consistent responses</li>
     * </ul>
     * 
     * @param context the formatted context from retrieved chunks
     * @return complete system prompt for RAG question answering
     */
    private String buildSystemPrompt(String context) {
        return String.format(
            "You are a helpful assistant. Use the following context to answer the user's question. " +
            "If the context doesn't contain relevant information, say so and provide a general answer. " +
            "Always cite the source when using information from the context.\n\n" +
            "Context:\n%s\n\n" +
            "Please answer the user's question based on the above context:",
            context
        );
    }

    /**
     * Gets the list of all loaded files in the vector store.
     * 
     * <p>This method provides access to the list of files that have been
     * processed and indexed in the vector store. It's useful for displaying
     * loaded files to users and for file management operations.</p>
     * 
     * @return list of file names that have chunks in the vector store
     */
    public List<String> getLoadedFiles() {
        return vectorStore.getLoadedFiles();
    }

    /**
     * Gets the total number of chunks across all files.
     * 
     * <p>This method returns the total count of all chunks stored in the
     * vector store, regardless of which file they originated from. It's
     * useful for statistics and monitoring memory usage.</p>
     * 
     * @return total number of chunks in the vector store
     */
    public int getTotalChunks() {
        return vectorStore.getTotalChunks();
    }

    /**
     * Gets the number of chunks for a specific file.
     * 
     * <p>This method returns the count of chunks that originated from the
     * specified file. It's useful for file-specific statistics and
     * monitoring.</p>
     * 
     * @param fileName the name of the file to get chunk count for
     * @return number of chunks from the specified file
     */
    public int getChunksForFile(String fileName) {
        return vectorStore.getChunksForFile(fileName);
    }

    /**
     * Removes all chunks from a specific file.
     * 
     * <p>This method removes all chunks that originated from the specified
     * file from the vector store. It's useful for file management and
     * memory cleanup when files are no longer needed.</p>
     * 
     * @param fileName the name of the file to clear from the vector store
     */
    public void clearFile(String fileName) {
        vectorStore.clearFile(fileName);
        logger.info("Cleared file from vector store: {}", fileName);
    }

    /**
     * Removes all chunks from the vector store.
     * 
     * <p>This method clears all chunks from the vector store, effectively
     * resetting the system to its initial state. It's useful for system
     * reset or when freeing all memory used by the RAG system.</p>
     */
    public void clearAll() {
        vectorStore.clearAll();
        logger.info("Cleared all files from vector store");
    }
}
