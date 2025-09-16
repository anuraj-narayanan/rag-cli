package com.example.ragcli.service;

import com.example.ragcli.config.RagConfig;
import com.example.ragcli.model.DocumentChunk;
import com.example.ragcli.model.SimilarityResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * In-memory vector store for document chunks with similarity search capabilities.
 * 
 * <p>The VectorStore is the core component responsible for storing and retrieving
 * document chunks based on semantic similarity. It maintains an in-memory index
 * of all chunks and provides efficient similarity search using cosine similarity.</p>
 * 
 * <p>Key features:</p>
 * <ul>
 *   <li>Thread-safe storage using ConcurrentHashMap</li>
 *   <li>Cosine similarity search for semantic matching</li>
 *   <li>File-based chunk organization and retrieval</li>
 *   <li>Configurable similarity thresholds and result limits</li>
 *   <li>Memory-efficient storage and retrieval</li>
 * </ul>
 * 
 * <p>The store maintains two main data structures:</p>
 * <ul>
 *   <li>chunks: Maps chunk ID to DocumentChunk for O(1) retrieval</li>
 *   <li>fileToChunks: Maps file names to chunk IDs for file-based operations</li>
 * </ul>
 * 
 * <p>Similarity search is performed using cosine similarity between query embeddings
 * and stored chunk embeddings. Results are ranked by similarity score and can be
 * filtered by configurable thresholds.</p>
 * 
 * @author RAG CLI Team
 * @version 1.0.0
 * @since 1.0.0
 * @see com.example.ragcli.model.DocumentChunk
 * @see com.example.ragcli.model.SimilarityResult
 * @see com.example.ragcli.config.RagConfig
 */
@Service
public class VectorStore {
    private static final Logger logger = LoggerFactory.getLogger(VectorStore.class);
    
    /**
     * Primary storage for document chunks.
     * 
     * <p>Maps chunk IDs to DocumentChunk objects for O(1) retrieval.
     * Uses ConcurrentHashMap for thread-safe access in multi-threaded environments.</p>
     */
    private final Map<String, DocumentChunk> chunks = new ConcurrentHashMap<>();
    
    /**
     * Index mapping file names to their associated chunk IDs.
     * 
     * <p>This enables efficient file-based operations such as retrieving all chunks
     * from a specific file or clearing all chunks from a file. The Set<String>
     * contains chunk IDs for each file.</p>
     */
    private final Map<String, Set<String>> fileToChunks = new ConcurrentHashMap<>();
    
    /**
     * Configuration properties for RAG operations.
     * 
     * <p>Contains similarity thresholds, result limits, and other parameters
     * that control the behavior of similarity search and retrieval operations.</p>
     */
    private final RagConfig config;

    /**
     * Constructs a new VectorStore with the given configuration.
     * 
     * <p>Initializes the vector store with the provided RAG configuration.
     * The configuration determines similarity thresholds and result limits
     * for search operations.</p>
     * 
     * @param config the RAG configuration properties
     */
    public VectorStore(RagConfig config) {
        this.config = config;
    }

    /**
     * Adds a single document chunk to the vector store.
     * 
     * <p>This method stores the chunk in both the primary chunks map and
     * updates the file-to-chunks index for efficient file-based operations.
     * The operation is thread-safe and atomic.</p>
     * 
     * @param chunk the document chunk to add
     */
    public void addChunk(DocumentChunk chunk) {
        chunks.put(chunk.getId(), chunk);
        fileToChunks.computeIfAbsent(chunk.getSourceFile(), k -> new HashSet<>())
                   .add(chunk.getId());
        logger.debug("Added chunk {} to vector store", chunk.getId());
    }

    /**
     * Adds multiple document chunks to the vector store.
     * 
     * <p>This is a convenience method that adds all chunks in the provided list.
     * It's more efficient than calling addChunk() multiple times as it logs
     * the total count once rather than for each individual chunk.</p>
     * 
     * @param chunks the list of document chunks to add
     */
    public void addChunks(List<DocumentChunk> chunks) {
        for (DocumentChunk chunk : chunks) {
            addChunk(chunk);
        }
        logger.info("Added {} chunks to vector store", chunks.size());
    }

    /**
     * Finds similar chunks using the default similarity threshold.
     * 
     * <p>This is a convenience method that uses the similarity threshold
     * from the configuration. It's the most commonly used method for
     * similarity search in the RAG system.</p>
     * 
     * @param queryEmbedding the embedding vector of the query
     * @param maxResults maximum number of results to return
     * @return list of similar chunks ranked by similarity score
     */
    public List<SimilarityResult> findSimilarChunks(List<Double> queryEmbedding, int maxResults) {
        return findSimilarChunks(queryEmbedding, maxResults, config.getSimilarityThreshold());
    }

    /**
     * Finds similar chunks using a custom similarity threshold.
     * 
     * <p>This method performs a similarity search by comparing the query embedding
     * with all stored chunk embeddings using cosine similarity. Results are
     * filtered by the threshold and ranked by similarity score.</p>
     * 
     * <p>The search process:</p>
     * <ul>
     *   <li>Calculates cosine similarity for each chunk</li>
     *   <li>Filters results above the threshold</li>
     *   <li>Sorts by similarity score (descending)</li>
     *   <li>Limits results to maxResults</li>
     * </ul>
     * 
     * @param queryEmbedding the embedding vector of the query
     * @param maxResults maximum number of results to return
     * @param threshold minimum similarity score (0.0 to 1.0)
     * @return list of similar chunks ranked by similarity score
     */
    public List<SimilarityResult> findSimilarChunks(List<Double> queryEmbedding, int maxResults, double threshold) {
        logger.debug("Searching for similar chunks with threshold: {}", threshold);
        
        List<SimilarityResult> results = chunks.values().stream()
                .map(chunk -> new SimilarityResult(chunk, cosineSimilarity(queryEmbedding, chunk.getEmbedding())))
                .filter(result -> result.getSimilarity() >= threshold)
                .sorted((a, b) -> Double.compare(b.getSimilarity(), a.getSimilarity()))
                .limit(maxResults)
                .collect(Collectors.toList());

        logger.debug("Found {} similar chunks above threshold {}", results.size(), threshold);
        return results;
    }

    /**
     * Retrieves all chunks from a specific file.
     * 
     * <p>This method returns all chunks that originated from the specified file,
     * sorted by their chunk index to maintain document order. It's useful for
     * file-based operations and debugging.</p>
     * 
     * @param fileName the name of the source file
     * @return list of chunks from the file, sorted by chunk index
     */
    public List<DocumentChunk> getChunksByFile(String fileName) {
        Set<String> chunkIds = fileToChunks.get(fileName);
        if (chunkIds == null) {
            return Collections.emptyList();
        }
        return chunkIds.stream()
                .map(chunks::get)
                .filter(Objects::nonNull)
                .sorted(Comparator.comparingInt(DocumentChunk::getChunkIndex))
                .collect(Collectors.toList());
    }

    /**
     * Gets the list of all loaded files.
     * 
     * <p>Returns the names of all files that have chunks stored in the vector store.
     * This is useful for displaying loaded files to the user and for file management.</p>
     * 
     * @return list of file names that have chunks in the store
     */
    public List<String> getLoadedFiles() {
        return new ArrayList<>(fileToChunks.keySet());
    }

    /**
     * Gets the total number of chunks in the store.
     * 
     * <p>Returns the total count of all chunks across all files. This is useful
     * for statistics and monitoring memory usage.</p>
     * 
     * @return total number of chunks in the store
     */
    public int getTotalChunks() {
        return chunks.size();
    }

    /**
     * Gets the number of chunks for a specific file.
     * 
     * <p>Returns the count of chunks that originated from the specified file.
     * This is useful for file-specific statistics and monitoring.</p>
     * 
     * @param fileName the name of the source file
     * @return number of chunks from the file, or 0 if file not found
     */
    public int getChunksForFile(String fileName) {
        Set<String> chunkIds = fileToChunks.get(fileName);
        return chunkIds != null ? chunkIds.size() : 0;
    }

    /**
     * Removes all chunks from a specific file.
     * 
     * <p>This method removes all chunks that originated from the specified file
     * from both the primary chunks map and the file-to-chunks index. It's useful
     * for file management and memory cleanup.</p>
     * 
     * @param fileName the name of the file to clear
     */
    public void clearFile(String fileName) {
        Set<String> chunkIds = fileToChunks.remove(fileName);
        if (chunkIds != null) {
            chunkIds.forEach(chunks::remove);
            logger.info("Cleared {} chunks for file {}", chunkIds.size(), fileName);
        }
    }

    /**
     * Removes all chunks from the vector store.
     * 
     * <p>This method clears both the primary chunks map and the file-to-chunks index,
     * effectively removing all stored data. It's useful for resetting the system
     * or freeing memory.</p>
     */
    public void clearAll() {
        chunks.clear();
        fileToChunks.clear();
        logger.info("Cleared all chunks from vector store");
    }

    /**
     * Calculates cosine similarity between two vectors.
     * 
     * <p>This method computes the cosine similarity between two embedding vectors,
     * which measures the cosine of the angle between them. The result ranges from
     * -1 to 1, where 1 indicates identical vectors, 0 indicates orthogonal vectors,
     * and -1 indicates opposite vectors.</p>
     * 
     * <p>The formula used is:</p>
     * <pre>
     * similarity = (A · B) / (||A|| × ||B||)
     * </pre>
     * 
     * <p>Where A · B is the dot product and ||A|| is the magnitude of vector A.</p>
     * 
     * @param vectorA the first vector
     * @param vectorB the second vector
     * @return cosine similarity value (-1.0 to 1.0), or 0.0 if invalid input
     */
    private double cosineSimilarity(List<Double> vectorA, List<Double> vectorB) {
        if (vectorA == null || vectorB == null || vectorA.size() != vectorB.size()) {
            return 0.0;
        }

        double dotProduct = 0.0;
        double normA = 0.0;
        double normB = 0.0;

        for (int i = 0; i < vectorA.size(); i++) {
            double a = vectorA.get(i);
            double b = vectorB.get(i);
            dotProduct += a * b;
            normA += a * a;
            normB += b * b;
        }

        if (normA == 0.0 || normB == 0.0) {
            return 0.0;
        }

        return dotProduct / (Math.sqrt(normA) * Math.sqrt(normB));
    }
}
