# RAG CLI - Spring Shell Application with Ollama Integration

A Spring Shell CLI application that implements Retrieval-Augmented Generation (RAG) using Ollama for local AI model inference.

## Features

- **Spring Shell CLI** with interactive commands
- **Ollama Integration** for local AI model inference (Mistral, LLaVA, etc.)
- **RAG Implementation** with in-memory vector store
- **Markdown Processing** with intelligent text chunking
- **Cosine Similarity Search** for document retrieval
- **Configurable** model and RAG parameters

## Prerequisites

1. **Java 21** or higher
2. **Ollama** installed and running
3. **Maven** for building the project

### Setting up Ollama

1. Install Ollama from [https://ollama.ai](https://ollama.ai)
2. Start Ollama service:
   ```bash
   ollama serve
   ```
3. Pull the required models:
   ```bash
   # For chat functionality
   ollama pull mistral
   
   # For embeddings (required for RAG)
   ollama pull nomic-embed-text
   ```

## Building and Running

1. **Build the project:**
   ```bash
   mvn clean compile
   ```

2. **Run the application:**
   ```bash
   mvn spring-boot:run
   ```

3. **Or build and run the JAR:**
   ```bash
   mvn clean package
   java -jar target/rag-cli-1.0.0.jar
   ```

## Usage

Once the application starts, you'll see the Spring Shell prompt. Here are the available commands:

### File Management
- `load-md <path>` - Load a Markdown file and build vector index
- `list-files` - Show all loaded files and chunk counts
- `clear-file <name>` - Remove a specific file from the vector store
- `clear-all` - Remove all files from the vector store

### AI Interaction
- `ask <question>` - Ask a question using RAG
- `stats` - Show statistics about loaded content
- `help` - Show available commands

### Example Workflow

```bash
# Load a knowledge base
rag-cli:>load-md knowledge.md
Successfully loaded 15 chunks from knowledge.md

# Ask questions about the loaded content
rag-cli:>ask "What are the main topics covered?"
Based on the loaded content, the main topics covered include...

# List loaded files
rag-cli:>list-files
Loaded files (15 total chunks):
==================================================
📄 knowledge.md (15 chunks)

# Show statistics
rag-cli:>stats
RAG System Statistics
==============================
Total files loaded: 1
Total chunks: 15

Files:
  - knowledge.md: 15 chunks
```

## Configuration

The application can be configured via `application.yml`:

```yaml
# Ollama Configuration
ollama:
  base-url: http://localhost:11434
  model: mistral
  embedding-model: nomic-embed-text
  max-tokens: 1000
  temperature: 0.7

# RAG Configuration
rag:
  chunk-size: 1000
  chunk-overlap: 150
  max-retrieved-chunks: 8
  similarity-threshold: 0.5
```

### Large File Configuration

For files with 3000+ lines, use the optimized configuration:

```bash
# Run with large file configuration
mvn spring-boot:run -Dspring-boot.run.profiles=large
```

Or use the provided script:
```bash
./run-large.sh
```

The large file configuration includes:
- Larger chunk sizes (1200 tokens)
- More retrieved chunks (10)
- Lower similarity threshold (0.4)
- Increased token limits (1500)

## Architecture

### Core Components

1. **OllamaClient** - Handles communication with Ollama API
2. **VectorStore** - In-memory vector storage with cosine similarity search
3. **TextProcessor** - Markdown parsing and intelligent text chunking
4. **RagService** - Orchestrates the RAG workflow
5. **CliCommands** - Spring Shell command implementations

### RAG Workflow

1. **Document Loading**: Markdown files are parsed and split into chunks
2. **Embedding Generation**: Each chunk is converted to a vector using Ollama
3. **Vector Storage**: Embeddings are stored in an in-memory vector store
4. **Query Processing**: User questions are converted to embeddings
5. **Retrieval**: Similar chunks are retrieved using cosine similarity
6. **Generation**: Retrieved context + question is sent to Ollama for response

## Extending the Application

### Adding New Models

To use different models, update the configuration:

```yaml
ollama:
  model: llava  # or any other Ollama model
  embedding-model: nomic-embed-text  # or other embedding model
```

### Adding Persistence

The current implementation uses in-memory storage. To add persistence:

1. Implement `VectorStore` interface with SQLite/Redis backend
2. Add database configuration
3. Update the service layer to use the persistent store

### Adding New File Types

To support other file types:

1. Extend `TextProcessor` with new parsing methods
2. Add new CLI commands for different file types
3. Update the RAG service to handle different content types

## Troubleshooting

### Common Issues

1. **Ollama Connection Error**
   - Ensure Ollama is running: `ollama serve`
   - Check if the model is available: `ollama list`

2. **Model Not Found**
   - Pull the required model: `ollama pull mistral`
   - Pull the embedding model: `ollama pull nomic-embed-text`

3. **Memory Issues**
   - Reduce `chunk-size` in configuration
   - Use `clear-all` to free memory
   - Consider implementing persistent storage for large datasets

4. **Poor RAG Results**
   - Adjust `similarity-threshold` (lower = more results)
   - Increase `max-retrieved-chunks`
   - Improve document chunking by adjusting `chunk-size` and `chunk-overlap`

## License

This project is open source and available under the MIT License.
