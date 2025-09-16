package com.example.ragcli.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration properties for RAG (Retrieval-Augmented Generation) parameters.
 * 
 * <p>This class holds all configuration parameters that control the RAG workflow,
 * including text chunking, similarity search, and retrieval behavior. These parameters
 * significantly impact the quality and performance of the RAG system.</p>
 * 
 * <p>Configuration properties are prefixed with 'rag' in the YAML file:</p>
 * <pre>
 * rag:
 *   chunk-size: 1000
 *   chunk-overlap: 150
 *   max-retrieved-chunks: 8
 *   similarity-threshold: 0.5
 * </pre>
 * 
 * <p>These parameters can be tuned based on the type and size of documents being processed:</p>
 * <ul>
 *   <li>Small documents: Smaller chunks, higher threshold</li>
 *   <li>Large documents: Larger chunks, lower threshold</li>
 *   <li>Technical content: More overlap, more retrieved chunks</li>
 * </ul>
 * 
 * @author RAG CLI Team
 * @version 1.0.0
 * @since 1.0.0
 * @see org.springframework.boot.context.properties.ConfigurationProperties
 */
@Configuration
@ConfigurationProperties(prefix = "rag")
public class RagConfig {
    
    /**
     * Maximum size of text chunks in characters.
     * 
     * <p>This parameter controls how large each document chunk will be when splitting
     * markdown files. Larger chunks preserve more context but may be less precise
     * in similarity matching. Smaller chunks are more precise but may lose context.</p>
     * 
     * <p>Recommended values based on content type:</p>
     * <ul>
     *   <li>500-800: Short documents, technical specs</li>
     *   <li>800-1200: General documents, articles</li>
     *   <li>1200-2000: Large documents, books</li>
     * </ul>
     * 
     * <p>Note: This is measured in characters, not tokens. A rough estimate is
     * 4 characters per token for English text.</p>
     */
    private int chunkSize = 1000;
    
    /**
     * Number of characters to overlap between consecutive chunks.
     * 
     * <p>Overlap ensures that important information spanning chunk boundaries
     * is not lost. This is particularly important for maintaining context
     * across sentence and paragraph boundaries.</p>
     * 
     * <p>Typical overlap values:</p>
     * <ul>
     *   <li>50-100: Minimal overlap, faster processing</li>
     *   <li>100-200: Balanced overlap, good context preservation</li>
     *   <li>200-300: High overlap, maximum context preservation</li>
     * </ul>
     * 
     * <p>Higher overlap increases processing time and memory usage but improves
     * the quality of retrieved context.</p>
     */
    private int chunkOverlap = 150;
    
    /**
     * Maximum number of chunks to retrieve for each query.
     * 
     * <p>This parameter controls how many similar chunks are retrieved from the
     * vector store when answering a question. More chunks provide more context
     * but may include irrelevant information and increase response time.</p>
     * 
     * <p>Recommended values:</p>
     * <ul>
     *   <li>3-5: Simple questions, focused answers</li>
     *   <li>5-8: General questions, balanced context</li>
     *   <li>8-15: Complex questions, comprehensive answers</li>
     * </ul>
     * 
     * <p>Higher values increase the context window but may exceed the model's
     * maximum input length.</p>
     */
    private int maxRetrievedChunks = 8;
    
    /**
     * Minimum similarity score threshold for chunk retrieval.
     * 
     * <p>This parameter controls the quality threshold for retrieved chunks.
     * Only chunks with similarity scores above this threshold will be included
     * in the context. Lower thresholds retrieve more chunks but may include
     * less relevant content.</p>
     * 
     * <p>Similarity score ranges (cosine similarity):</p>
     * <ul>
     *   <li>0.8-1.0: Very high similarity, very relevant</li>
     *   <li>0.6-0.8: High similarity, relevant</li>
     *   <li>0.4-0.6: Moderate similarity, somewhat relevant</li>
     *   <li>0.2-0.4: Low similarity, potentially irrelevant</li>
     * </ul>
     * 
     * <p>Lower thresholds improve recall but may reduce precision.</p>
     */
    private double similarityThreshold = 0.5;

    /**
     * Gets the maximum chunk size in characters.
     * 
     * @return the chunk size in characters
     */
    public int getChunkSize() {
        return chunkSize;
    }

    /**
     * Sets the maximum chunk size in characters.
     * 
     * @param chunkSize the chunk size in characters
     */
    public void setChunkSize(int chunkSize) {
        this.chunkSize = chunkSize;
    }

    /**
     * Gets the chunk overlap in characters.
     * 
     * @return the chunk overlap in characters
     */
    public int getChunkOverlap() {
        return chunkOverlap;
    }

    /**
     * Sets the chunk overlap in characters.
     * 
     * @param chunkOverlap the chunk overlap in characters
     */
    public void setChunkOverlap(int chunkOverlap) {
        this.chunkOverlap = chunkOverlap;
    }

    /**
     * Gets the maximum number of chunks to retrieve.
     * 
     * @return the maximum number of retrieved chunks
     */
    public int getMaxRetrievedChunks() {
        return maxRetrievedChunks;
    }

    /**
     * Sets the maximum number of chunks to retrieve.
     * 
     * @param maxRetrievedChunks the maximum number of retrieved chunks
     */
    public void setMaxRetrievedChunks(int maxRetrievedChunks) {
        this.maxRetrievedChunks = maxRetrievedChunks;
    }

    /**
     * Gets the similarity threshold for chunk retrieval.
     * 
     * @return the similarity threshold (0.0 to 1.0)
     */
    public double getSimilarityThreshold() {
        return similarityThreshold;
    }

    /**
     * Sets the similarity threshold for chunk retrieval.
     * 
     * @param similarityThreshold the similarity threshold (0.0 to 1.0)
     */
    public void setSimilarityThreshold(double similarityThreshold) {
        this.similarityThreshold = similarityThreshold;
    }
}
