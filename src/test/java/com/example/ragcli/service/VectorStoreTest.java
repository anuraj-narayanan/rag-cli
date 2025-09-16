package com.example.ragcli.service;

import com.example.ragcli.config.RagConfig;
import com.example.ragcli.model.DocumentChunk;
import com.example.ragcli.model.SimilarityResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class VectorStoreTest {

    private VectorStore vectorStore;
    private RagConfig config;

    @BeforeEach
    void setUp() {
        config = new RagConfig();
        vectorStore = new VectorStore(config);
    }

    @Test
    void testAddAndRetrieveChunk() {
        // Create test chunk
        DocumentChunk chunk = new DocumentChunk(
            "test-1",
            "This is a test document about artificial intelligence and machine learning.",
            Arrays.asList(0.1, 0.2, 0.3, 0.4, 0.5),
            "test.md",
            0,
            0,
            100
        );

        // Add chunk
        vectorStore.addChunk(chunk);

        // Verify chunk was added
        assertEquals(1, vectorStore.getTotalChunks());
        assertTrue(vectorStore.getLoadedFiles().contains("test.md"));
        assertEquals(1, vectorStore.getChunksForFile("test.md"));
    }

    @Test
    void testSimilaritySearch() {
        // Add test chunks with different embeddings
        DocumentChunk chunk1 = new DocumentChunk(
            "test-1",
            "Document about AI and machine learning",
            Arrays.asList(1.0, 0.0, 0.0, 0.0, 0.0),
            "test1.md",
            0, 0, 100
        );

        DocumentChunk chunk2 = new DocumentChunk(
            "test-2",
            "Document about cooking and recipes",
            Arrays.asList(0.0, 1.0, 0.0, 0.0, 0.0),
            "test2.md",
            0, 0, 100
        );

        vectorStore.addChunk(chunk1);
        vectorStore.addChunk(chunk2);

        // Search with query similar to chunk1
        List<Double> queryEmbedding = Arrays.asList(0.9, 0.1, 0.0, 0.0, 0.0);
        List<SimilarityResult> results = vectorStore.findSimilarChunks(queryEmbedding, 2);

        // Should find both chunks, but chunk1 should be more similar
        assertEquals(2, results.size());
        assertTrue(results.get(0).getSimilarity() > results.get(1).getSimilarity());
        assertEquals("test-1", results.get(0).getChunk().getId());
    }

    @Test
    void testClearFile() {
        // Add chunks from different files
        DocumentChunk chunk1 = new DocumentChunk("test-1", "Content 1", Arrays.asList(0.1, 0.2), "file1.md", 0, 0, 100);
        DocumentChunk chunk2 = new DocumentChunk("test-2", "Content 2", Arrays.asList(0.3, 0.4), "file2.md", 0, 0, 100);

        vectorStore.addChunk(chunk1);
        vectorStore.addChunk(chunk2);

        assertEquals(2, vectorStore.getTotalChunks());
        assertEquals(2, vectorStore.getLoadedFiles().size());

        // Clear one file
        vectorStore.clearFile("file1.md");

        assertEquals(1, vectorStore.getTotalChunks());
        assertEquals(1, vectorStore.getLoadedFiles().size());
        assertTrue(vectorStore.getLoadedFiles().contains("file2.md"));
        assertFalse(vectorStore.getLoadedFiles().contains("file1.md"));
    }
}
