package com.example.ragcli.model;

/**
 * Represents the result of a similarity search operation.
 * 
 * <p>A SimilarityResult contains a DocumentChunk and its similarity score
 * relative to a query. This class is used to rank and filter search results
 * based on their relevance to the user's question.</p>
 * 
 * <p>Key characteristics:</p>
 * <ul>
 *   <li>Contains the matching document chunk</li>
 *   <li>Includes the similarity score (0.0 to 1.0)</li>
 *   <li>Used for ranking search results by relevance</li>
 *   <li>Enables filtering by similarity threshold</li>
 * </ul>
 * 
 * <p>Similarity scores are typically calculated using cosine similarity
 * between the query embedding and chunk embeddings. Higher scores indicate
 * greater semantic similarity.</p>
 * 
 * @author RAG CLI Team
 * @version 1.0.0
 * @since 1.0.0
 */
public class SimilarityResult {
    
    /**
     * The document chunk that matched the query.
     * 
     * <p>This contains the actual text content and metadata of the chunk
     * that was found to be similar to the user's query.</p>
     */
    private DocumentChunk chunk;
    
    /**
     * The similarity score between the query and this chunk.
     * 
     * <p>This is typically a value between 0.0 and 1.0, where:</p>
     * <ul>
     *   <li>1.0: Perfect similarity (identical meaning)</li>
     *   <li>0.8-0.9: Very high similarity</li>
     *   <li>0.6-0.8: High similarity</li>
     *   <li>0.4-0.6: Moderate similarity</li>
     *   <li>0.2-0.4: Low similarity</li>
     *   <li>0.0: No similarity</li>
     * </ul>
     * 
     * <p>Scores are calculated using cosine similarity between vector embeddings.</p>
     */
    private double similarity;

    /**
     * Default constructor for Spring and serialization frameworks.
     */
    public SimilarityResult() {}

    /**
     * Constructs a new SimilarityResult with the given chunk and similarity score.
     * 
     * @param chunk the document chunk that matched
     * @param similarity the similarity score (0.0 to 1.0)
     */
    public SimilarityResult(DocumentChunk chunk, double similarity) {
        this.chunk = chunk;
        this.similarity = similarity;
    }

    /**
     * Gets the document chunk that matched the query.
     * 
     * @return the matching document chunk
     */
    public DocumentChunk getChunk() {
        return chunk;
    }

    /**
     * Sets the document chunk that matched the query.
     * 
     * @param chunk the matching document chunk
     */
    public void setChunk(DocumentChunk chunk) {
        this.chunk = chunk;
    }

    /**
     * Gets the similarity score between the query and this chunk.
     * 
     * @return the similarity score (0.0 to 1.0)
     */
    public double getSimilarity() {
        return similarity;
    }

    /**
     * Sets the similarity score between the query and this chunk.
     * 
     * @param similarity the similarity score (0.0 to 1.0)
     */
    public void setSimilarity(double similarity) {
        this.similarity = similarity;
    }

    /**
     * Returns a string representation of this similarity result.
     * 
     * <p>The string includes the chunk information and the similarity score
     * formatted to 4 decimal places for readability.</p>
     * 
     * @return a string representation of this similarity result
     */
    @Override
    public String toString() {
        return "SimilarityResult{" +
                "chunk=" + chunk +
                ", similarity=" + String.format("%.4f", similarity) +
                '}';
    }
}
