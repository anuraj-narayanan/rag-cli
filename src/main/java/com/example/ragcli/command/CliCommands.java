package com.example.ragcli.command;

import com.example.ragcli.service.RagService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.shell.standard.ShellComponent;
import org.springframework.shell.standard.ShellMethod;
import org.springframework.shell.standard.ShellOption;

import java.util.List;

/**
 * Spring Shell commands for the RAG CLI application.
 * 
 * <p>The CliCommands class provides the command-line interface for interacting
 * with the RAG system. It exposes all major functionality through Spring Shell
 * commands, making the application easy to use from the command line.</p>
 * 
 * <p>Available commands:</p>
 * <ul>
 *   <li>ask - Ask questions using RAG</li>
 *   <li>load-md - Load Markdown files for processing</li>
 *   <li>list-files - List loaded files</li>
 *   <li>memory - Show memory usage and system information</li>
 *   <li>help - Display help information</li>
 * </ul>
 * 
 * <p>Key features:</p>
 * <ul>
 *   <li>Interactive command-line interface</li>
 *   <li>File size validation and warnings</li>
 *   <li>Memory usage monitoring</li>
 *   <li>Comprehensive error handling</li>
 *   <li>Progress feedback for long operations</li>
 * </ul>
 * 
 * <p>The commands are designed to be user-friendly with clear help text,
 * validation, and informative error messages.</p>
 * 
 * @author RAG CLI Team
 * @version 1.0.0
 * @since 1.0.0
 * @see com.example.ragcli.service.RagService
 * @see org.springframework.shell.standard.ShellComponent
 */
@ShellComponent
public class CliCommands {
    private static final Logger logger = LoggerFactory.getLogger(CliCommands.class);
    
    /**
     * Service for orchestrating RAG operations.
     * 
     * <p>Handles document processing, question answering, and vector store
     * management for the CLI commands.</p>
     */
    private final RagService ragService;

    /**
     * Constructs a new CliCommands instance with the required RAG service.
     * 
     * <p>Initializes the CLI commands with the RAG service dependency.
     * The service is injected by Spring's dependency injection framework.</p>
     * 
     * @param ragService the RAG service for handling operations
     */
    public CliCommands(RagService ragService) {
        this.ragService = ragService;
    }

    /**
     * Asks a question to the AI model using RAG (Retrieval-Augmented Generation).
     * 
     * <p>This command processes user questions through the RAG workflow, which
     * retrieves relevant context from loaded documents and uses it to generate
     * informed responses. The command validates input and provides clear error
     * messages for better user experience.</p>
     * 
     * <p>RAG process:</p>
     * <ol>
     *   <li>Generates embedding for the question</li>
     *   <li>Searches for similar chunks in loaded documents</li>
     *   <li>Builds context from retrieved chunks</li>
     *   <li>Generates response using the language model</li>
     * </ol>
     * 
     * <p>If no relevant context is found, the AI will attempt to answer
     * using its general knowledge.</p>
     * 
     * @param question the question to ask the AI model
     * @return the AI's response or an error message
     */
    @ShellMethod(value = "Ask a question to the AI model using RAG", key = "ask")
    public String ask(@ShellOption(help = "The question to ask") String question) {
        if (question == null || question.trim().isEmpty()) {
            return "Please provide a question to ask.";
        }

        try {
            logger.info("User asked: {}", question);
            String response = ragService.askQuestion(question).block();
            return response != null ? response : "No response received from the AI model.";
        } catch (Exception e) {
            logger.error("Error processing question", e);
            return "Error processing your question: " + e.getMessage();
        }
    }

    /**
     * Loads a Markdown file and builds a vector index for RAG operations.
     * 
     * <p>This command processes Markdown files by chunking them into smaller
     * pieces, generating embeddings, and storing them in the vector store.
     * It includes file validation, size warnings, and progress tracking.</p>
     * 
     * <p>Processing steps:</p>
     * <ol>
     *   <li>Validates file path and existence</li>
     *   <li>Checks file size and warns for large files (>50MB)</li>
     *   <li>Processes file into chunks with intelligent splitting</li>
     *   <li>Generates embeddings for all chunks</li>
     *   <li>Stores chunks in the vector store for similarity search</li>
     * </ol>
     * 
     * <p>The command provides real-time progress updates for large files
     * and includes memory usage warnings for very large documents.</p>
     * 
     * @param path the path to the Markdown file to load
     * @return success message with chunk count or error message
     */
    @ShellMethod(value = "Load a Markdown file and build vector index", key = "load-md")
    public String loadMarkdown(@ShellOption(help = "Path to the Markdown file") String path) {
        if (path == null || path.trim().isEmpty()) {
            return "Please provide a file path.";
        }

        try {
            // Check file size before processing
            java.nio.file.Path filePath = java.nio.file.Paths.get(path);
            if (!java.nio.file.Files.exists(filePath)) {
                return "File not found: " + path;
            }
            
            long fileSizeBytes = java.nio.file.Files.size(filePath);
            long fileSizeMB = fileSizeBytes / (1024 * 1024);
            
            if (fileSizeMB > 50) { // Warn for files larger than 50MB
                return String.format("⚠️  File is very large (%d MB). This may take a long time and use significant memory. Consider splitting the file.", fileSizeMB);
            }
            
            logger.info("Loading markdown file: {} ({} MB)", path, fileSizeMB);
            String result = ragService.processMarkdownFile(path).block();
            return result != null ? result : "Failed to load the file.";
        } catch (Exception e) {
            logger.error("Error loading markdown file", e);
            return "Error loading file: " + e.getMessage();
        }
    }

    /**
     * Lists all loaded files and their chunk counts.
     * 
     * <p>This command displays a formatted list of all files that have been
     * processed and indexed in the vector store. It shows both individual
     * file chunk counts and the total number of chunks across all files.</p>
     * 
     * <p>Display format:</p>
     * <ul>
     *   <li>Shows total chunk count across all files</li>
     *   <li>Lists each file with its individual chunk count</li>
     *   <li>Uses emojis and formatting for better readability</li>
     *   <li>Provides helpful message when no files are loaded</li>
     * </ul>
     * 
     * @return formatted list of loaded files with chunk counts
     */
    @ShellMethod(value = "List all loaded files and their chunk counts", key = "list-files")
    public String listFiles() {
        try {
            List<String> files = ragService.getLoadedFiles();
            int totalChunks = ragService.getTotalChunks();
            
            if (files.isEmpty()) {
                return "No files loaded. Use 'load-md <path>' to load a Markdown file.";
            }
            
            StringBuilder result = new StringBuilder();
            result.append("Loaded files (").append(totalChunks).append(" total chunks):\n");
            result.append("=" .repeat(50)).append("\n");
            
            for (String file : files) {
                int chunkCount = ragService.getChunksForFile(file);
                result.append(String.format("📄 %s (%d chunks)\n", file, chunkCount));
            }
            
            return result.toString();
        } catch (Exception e) {
            logger.error("Error listing files", e);
            return "Error listing files: " + e.getMessage();
        }
    }

    /**
     * Clears a specific file from the vector store.
     * 
     * <p>This command removes all chunks associated with the specified file
     * from the vector store, freeing up memory and allowing the file to be
     * reloaded if needed. It's useful for file management and memory cleanup.</p>
     * 
     * <p>Operation details:</p>
     * <ul>
     *   <li>Removes all chunks from the specified file</li>
     *   <li>Frees memory used by those chunks</li>
     *   <li>Updates file index to remove the file</li>
     *   <li>Provides confirmation of successful removal</li>
     * </ul>
     * 
     * @param fileName the name of the file to clear from the vector store
     * @return confirmation message or error message
     */
    @ShellMethod(value = "Clear a specific file from the vector store", key = "clear-file")
    public String clearFile(@ShellOption(help = "Name of the file to clear") String fileName) {
        if (fileName == null || fileName.trim().isEmpty()) {
            return "Please provide a file name to clear.";
        }

        try {
            ragService.clearFile(fileName);
            return "Cleared file: " + fileName;
        } catch (Exception e) {
            logger.error("Error clearing file", e);
            return "Error clearing file: " + e.getMessage();
        }
    }

    /**
     * Clears all files from the vector store.
     * 
     * <p>This command removes all chunks from all files in the vector store,
     * effectively resetting the system to its initial state. It's useful
     * for system reset or when freeing all memory used by the RAG system.</p>
     * 
     * <p>Operation details:</p>
     * <ul>
     *   <li>Removes all chunks from all files</li>
     *   <li>Frees all memory used by the vector store</li>
     *   <li>Resets the system to initial state</li>
     *   <li>Provides confirmation of successful clearing</li>
     * </ul>
     * 
     * @return confirmation message or error message
     */
    @ShellMethod(value = "Clear all files from the vector store", key = "clear-all")
    public String clearAll() {
        try {
            ragService.clearAll();
            return "Cleared all files from the vector store.";
        } catch (Exception e) {
            logger.error("Error clearing all files", e);
            return "Error clearing all files: " + e.getMessage();
        }
    }

    /**
     * Shows statistics about loaded content in the RAG system.
     * 
     * <p>This command displays comprehensive statistics about the current
     * state of the RAG system, including file counts, chunk counts, and
     * detailed breakdown by file. It's useful for monitoring system usage
     * and understanding the current data load.</p>
     * 
     * <p>Statistics displayed:</p>
     * <ul>
     *   <li>Total number of files loaded</li>
     *   <li>Total number of chunks across all files</li>
     *   <li>Individual file breakdown with chunk counts</li>
     *   <li>Formatted display for easy reading</li>
     * </ul>
     * 
     * @return formatted statistics report
     */
    @ShellMethod(value = "Show statistics about loaded content", key = "stats")
    public String showStats() {
        try {
            List<String> files = ragService.getLoadedFiles();
            int totalChunks = ragService.getTotalChunks();
            
            StringBuilder result = new StringBuilder();
            result.append("RAG System Statistics\n");
            result.append("=" .repeat(30)).append("\n");
            result.append("Total files loaded: ").append(files.size()).append("\n");
            result.append("Total chunks: ").append(totalChunks).append("\n");
            
            if (!files.isEmpty()) {
                result.append("\nFiles:\n");
                for (String file : files) {
                    int chunkCount = ragService.getChunksForFile(file);
                    result.append("  - ").append(file).append(": ").append(chunkCount).append(" chunks\n");
                }
            }
            
            return result.toString();
        } catch (Exception e) {
            logger.error("Error showing stats", e);
            return "Error showing statistics: " + e.getMessage();
        }
    }

    /**
     * Shows memory usage and system information.
     * 
     * <p>This command displays comprehensive memory usage information for both
     * the JVM and the RAG system. It's useful for monitoring memory consumption
     * and understanding the impact of loaded documents on system resources.</p>
     * 
     * <p>Information displayed:</p>
     * <ul>
     *   <li>JVM memory usage (used, free, total, max)</li>
     *   <li>RAG system memory usage (chunk count and estimated memory)</li>
     *   <li>Memory usage percentage</li>
     *   <li>Estimated memory per chunk calculation</li>
     * </ul>
     * 
     * <p>The memory estimation is based on 768-dimensional embeddings
     * (8 bytes per dimension) plus content overhead.</p>
     * 
     * @return formatted memory usage report
     */
    @ShellMethod(value = "Show memory usage and system information", key = "memory")
    public String showMemoryUsage() {
        try {
            Runtime runtime = Runtime.getRuntime();
            long totalMemory = runtime.totalMemory();
            long freeMemory = runtime.freeMemory();
            long usedMemory = totalMemory - freeMemory;
            long maxMemory = runtime.maxMemory();
            
            int totalChunks = ragService.getTotalChunks();
            long estimatedMemoryPerChunk = 768 * 8 + 1000; // 768 dimensions * 8 bytes + content overhead
            long estimatedChunkMemory = totalChunks * estimatedMemoryPerChunk;
            
            return String.format("""
                🧠 Memory Usage Information
                ==========================
                
                JVM Memory:
                  Used:  %,.2f MB
                  Free:  %,.2f MB
                  Total: %,.2f MB
                  Max:   %,.2f MB
                
                RAG System:
                  Total Chunks: %d
                  Est. Memory:  %,.2f MB
                
                Memory Usage: %.1f%%
                """,
                usedMemory / (1024.0 * 1024.0),
                freeMemory / (1024.0 * 1024.0),
                totalMemory / (1024.0 * 1024.0),
                maxMemory / (1024.0 * 1024.0),
                totalChunks,
                estimatedChunkMemory / (1024.0 * 1024.0),
                (usedMemory * 100.0) / maxMemory
            );
        } catch (Exception e) {
            logger.error("Error getting memory information", e);
            return "Error getting memory information: " + e.getMessage();
        }
    }

    /**
     * Shows help and available commands.
     * 
     * <p>This command displays a comprehensive help message with all available
     * commands, their descriptions, and usage examples. It's designed to be
     * user-friendly and provides clear guidance on how to use the RAG CLI.</p>
     * 
     * <p>Help content includes:</p>
     * <ul>
     *   <li>All available commands with descriptions</li>
     *   <li>Command categories (File Management, AI Interaction, System)</li>
     *   <li>Usage examples and workflow guidance</li>
     *   <li>Emojis and formatting for better readability</li>
     * </ul>
     * 
     * @return formatted help message with all available commands
     */
    @ShellMethod(value = "Show help and available commands", key = "help")
    public String showHelp() {
        return """
            🤖 RAG CLI - Available Commands
            ================================
            
            📚 File Management:
              load-md <path>     - Load a Markdown file and build vector index
              list-files         - Show all loaded files and chunk counts
              clear-file <name>  - Remove a specific file from the vector store
              clear-all          - Remove all files from the vector store
            
            💬 AI Interaction:
              ask <question>     - Ask a question using RAG (Retrieval-Augmented Generation)
            
            📊 System:
              stats              - Show statistics about loaded content
              memory             - Show memory usage and system information
              help               - Show this help message
              exit               - Exit the application
            
            Example workflow:
              1. load-md knowledge.md
              2. ask "What are the main topics covered?"
              3. ask "Can you explain the upgrade process?"
            """;
    }
}
