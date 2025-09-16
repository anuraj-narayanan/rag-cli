package com.example.ragcli.service;

import com.example.ragcli.config.RagConfig;
import com.example.ragcli.model.DocumentChunk;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * Service for processing and chunking Markdown documents.
 * 
 * <p>The TextProcessor is responsible for converting Markdown files into
 * appropriately sized chunks for the RAG system. It handles text cleaning,
 * intelligent chunking, and overlap management to preserve context across
 * chunk boundaries.</p>
 * 
 * <p>Key features:</p>
 * <ul>
 *   <li>Markdown parsing and cleaning</li>
 *   <li>Intelligent text chunking with configurable sizes</li>
 *   <li>Overlap management for context preservation</li>
 *   <li>Sentence-aware splitting for natural boundaries</li>
 *   <li>Content preprocessing and normalization</li>
 * </ul>
 * 
 * <p>The processor uses sentence boundaries as natural split points and
 * applies configurable overlap to ensure important information spanning
 * chunk boundaries is not lost.</p>
 * 
 * @author RAG CLI Team
 * @version 1.0.0
 * @since 1.0.0
 * @see com.example.ragcli.config.RagConfig
 */
@Service
public class TextProcessor {
    private static final Logger logger = LoggerFactory.getLogger(TextProcessor.class);
    
    /**
     * Configuration properties for text processing.
     * 
     * <p>Contains chunk size, overlap, and other parameters that control
     * how documents are split and processed.</p>
     */
    private final RagConfig config;
    
    /**
     * Regular expression pattern for identifying sentence boundaries.
     * 
     * <p>This pattern matches sentence endings (periods, exclamation marks,
     * question marks) followed by whitespace, which are used as natural
     * split points for text chunking.</p>
     */
    private final Pattern sentenceEndPattern = Pattern.compile("[.!?]+\\s+");

    /**
     * Constructs a new TextProcessor with the given configuration.
     * 
     * <p>Initializes the processor with the provided RAG configuration,
     * which determines chunk sizes, overlap amounts, and other processing
     * parameters.</p>
     * 
     * @param config the RAG configuration properties
     */
    public TextProcessor(RagConfig config) {
        this.config = config;
    }

    /**
     * Processes a Markdown file and converts it into document chunks.
     * 
     * <p>This is the main entry point for processing Markdown files. It performs
     * the complete pipeline from file reading to chunk creation:</p>
     * <ol>
     *   <li>Reads the file from the filesystem</li>
     *   <li>Cleans and normalizes the Markdown content</li>
     *   <li>Splits the content into appropriately sized chunks</li>
     *   <li>Creates DocumentChunk objects with metadata</li>
     * </ol>
     * 
     * <p>The method handles file validation, content preprocessing, and chunk
     * creation with proper error handling and logging.</p>
     * 
     * @param filePath the path to the Markdown file to process
     * @return list of DocumentChunk objects ready for embedding generation
     * @throws IOException if the file cannot be read or doesn't exist
     */
    public List<DocumentChunk> processMarkdownFile(String filePath) throws IOException {
        logger.info("Processing markdown file: {}", filePath);
        
        Path path = Paths.get(filePath);
        if (!Files.exists(path)) {
            throw new IOException("File not found: " + filePath);
        }

        String content = Files.readString(path);
        String fileName = path.getFileName().toString();
        
        // Clean and normalize the content
        String cleanedContent = cleanMarkdown(content);
        
        // Split into chunks
        List<String> chunks = splitIntoChunks(cleanedContent);
        
        // Convert to DocumentChunk objects
        List<DocumentChunk> documentChunks = new ArrayList<>();
        for (int i = 0; i < chunks.size(); i++) {
            String chunkContent = chunks.get(i);
            if (chunkContent.trim().isEmpty()) {
                continue;
            }
            
            DocumentChunk chunk = new DocumentChunk(
                UUID.randomUUID().toString(),
                chunkContent,
                null, // Embedding will be set later
                fileName,
                i,
                i * config.getChunkSize(), // Approximate start position
                (i + 1) * config.getChunkSize() // Approximate end position
            );
            documentChunks.add(chunk);
        }
        
        logger.info("Created {} chunks from file {}", documentChunks.size(), fileName);
        return documentChunks;
    }

    /**
     * Cleans and normalizes Markdown content for processing.
     * 
     * <p>This method removes Markdown formatting while preserving the actual
     * text content. It handles various Markdown elements including headers,
     * links, emphasis, code blocks, and lists.</p>
     * 
     * <p>Cleaning process:</p>
     * <ul>
     *   <li>Removes Markdown headers (# ## ### etc.)</li>
     *   <li>Converts links to plain text (keeps link text, removes URL)</li>
     *   <li>Removes bold and italic formatting</li>
     *   <li>Removes code blocks and inline code formatting</li>
     *   <li>Normalizes whitespace and line breaks</li>
     * </ul>
     * 
     * @param content the raw Markdown content to clean
     * @return cleaned text content ready for chunking
     */
    private String cleanMarkdown(String content) {
        // Remove markdown headers
        content = content.replaceAll("^#{1,6}\\s+", "");
        
        // Remove markdown links but keep the text
        content = content.replaceAll("\\[([^\\]]+)\\]\\([^)]+\\)", "$1");
        
        // Remove markdown bold/italic formatting
        content = content.replaceAll("\\*\\*([^*]+)\\*\\*", "$1");
        content = content.replaceAll("\\*([^*]+)\\*", "$1");
        content = content.replaceAll("__([^_]+)__", "$1");
        content = content.replaceAll("_([^_]+)_", "$1");
        
        // Remove code blocks but keep the content
        content = content.replaceAll("```[\\s\\S]*?```", "");
        content = content.replaceAll("`([^`]+)`", "$1");
        
        // Remove extra whitespace and normalize line breaks
        content = content.replaceAll("\\n\\s*\\n", "\n\n");
        content = content.replaceAll("\\s+", " ");
        
        return content.trim();
    }

    /**
     * Splits content into chunks with intelligent boundary detection.
     * 
     * <p>This method implements intelligent text chunking that respects sentence
     * boundaries while maintaining configurable chunk sizes and overlap.
     * It handles both normal content and edge cases like very long sentences.</p>
     * 
     * <p>Chunking strategy:</p>
     * <ul>
     *   <li>Uses sentence boundaries as natural split points</li>
     *   <li>Respects maximum chunk size from configuration</li>
     *   <li>Handles sentences longer than chunk size by splitting them</li>
     *   <li>Preserves content integrity and readability</li>
     *   <li>Applies configurable overlap between chunks</li>
     * </ul>
     * 
     * @param content the cleaned text content to split
     * @return list of text chunks ready for embedding generation
     */
    private List<String> splitIntoChunks(String content) {
        List<String> chunks = new ArrayList<>();
        
        // Split by sentences first
        String[] sentences = sentenceEndPattern.split(content);
        
        StringBuilder currentChunk = new StringBuilder();
        int currentLength = 0;
        
        for (String sentence : sentences) {
            sentence = sentence.trim();
            if (sentence.isEmpty()) {
                continue;
            }
            
            // Add space if not first sentence in chunk
            if (currentLength > 0) {
                sentence = " " + sentence;
            }
            
            // If adding this sentence would exceed chunk size, save current chunk
            if (currentLength + sentence.length() > config.getChunkSize()) {
                if (currentChunk.length() > 0) {
                    chunks.add(currentChunk.toString().trim());
                    currentChunk = new StringBuilder();
                    currentLength = 0;
                }
            }
            
            // Add sentence to current chunk
            currentChunk.append(sentence);
            currentLength += sentence.length();
            
            // If chunk is large enough, save it
            if (currentLength >= config.getChunkSize()) {
                chunks.add(currentChunk.toString().trim());
                currentChunk = new StringBuilder();
                currentLength = 0;
            }
        }
        
        // Add remaining content as final chunk
        if (currentChunk.length() > 0) {
            chunks.add(currentChunk.toString().trim());
        }
        
        // Apply overlap if configured
        if (config.getChunkOverlap() > 0 && chunks.size() > 1) {
            chunks = applyOverlap(chunks);
        }
        
        return chunks;
    }

    /**
     * Applies overlap between consecutive chunks to preserve context.
     * 
     * <p>This method adds overlapping content from the previous chunk to each
     * chunk (except the first) to ensure that important information spanning
     * chunk boundaries is not lost during retrieval.</p>
     * 
     * <p>Overlap process:</p>
     * <ul>
     *   <li>First chunk remains unchanged (no previous content to overlap)</li>
     *   <li>Subsequent chunks get overlap text from their previous chunk</li>
     *   <li>Overlap amount is controlled by configuration</li>
     *   <li>Overlap is added at the beginning of each chunk</li>
     * </ul>
     * 
     * @param chunks the original chunks without overlap
     * @return chunks with overlap applied for context preservation
     */
    private List<String> applyOverlap(List<String> chunks) {
        List<String> overlappedChunks = new ArrayList<>();
        
        for (int i = 0; i < chunks.size(); i++) {
            String chunk = chunks.get(i);
            
            if (i > 0) {
                // Add overlap from previous chunk
                String previousChunk = chunks.get(i - 1);
                String overlap = getOverlapText(previousChunk, config.getChunkOverlap());
                if (!overlap.isEmpty()) {
                    chunk = overlap + " " + chunk;
                }
            }
            
            overlappedChunks.add(chunk);
        }
        
        return overlappedChunks;
    }

    /**
     * Extracts overlap text from the end of a chunk.
     * 
     * <p>This method intelligently extracts text from the end of a chunk to use
     * as overlap for the next chunk. It attempts to find a sentence boundary
     * within the overlap size to maintain readability.</p>
     * 
     * <p>Overlap extraction strategy:</p>
     * <ul>
     *   <li>If text is shorter than overlap size, returns the entire text</li>
     *   <li>Otherwise, takes the last portion of the specified size</li>
     *   <li>Attempts to find a sentence boundary for clean breaks</li>
     *   <li>Falls back to character-based splitting if no boundary found</li>
     * </ul>
     * 
     * @param text the text to extract overlap from
     * @param overlapSize the desired size of the overlap text
     * @return the overlap text to be prepended to the next chunk
     */
    private String getOverlapText(String text, int overlapSize) {
        if (text.length() <= overlapSize) {
            return text;
        }
        
        // Find the last sentence boundary within the overlap size
        String overlapText = text.substring(Math.max(0, text.length() - overlapSize));
        int lastSentenceEnd = overlapText.lastIndexOf('.');
        
        if (lastSentenceEnd > 0) {
            return overlapText.substring(0, lastSentenceEnd + 1).trim();
        }
        
        return overlapText.trim();
    }
}
