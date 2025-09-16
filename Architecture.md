# RAG CLI Application Architecture

This document provides a comprehensive overview of the RAG CLI application architecture, including system design, component relationships, data flow, and class hierarchies.

## Table of Contents

1. [High-Level System Architecture](#high-level-system-architecture)
2. [Detailed Component Architecture](#detailed-component-architecture)
3. [Class Flow Diagrams](#class-flow-diagrams)
4. [Data Flow Diagram](#data-flow-diagram)
5. [Class Hierarchy and Dependencies](#class-hierarchy-and-dependencies)
6. [Configuration Flow](#configuration-flow)
7. [Design Patterns](#design-patterns)
8. [Performance Characteristics](#performance-characteristics)

## High-Level System Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│                        RAG CLI Application                      │
├─────────────────────────────────────────────────────────────────┤
│  ┌─────────────────┐    ┌─────────────────┐    ┌──────────────┐ │
│  │   Spring Shell  │    │   Spring Boot   │    │   Ollama     │ │
│  │   CLI Interface │◄──►│   Application   │◄──►│   API        │ │
│  │                 │    │                 │    │   (Local)    │ │
│  └─────────────────┘    └─────────────────┘    └──────────────┘ │
│           │                       │                             │
│           ▼                       ▼                             │
│  ┌─────────────────┐    ┌─────────────────┐                    │
│  │   CliCommands   │    │   RagService    │                    │
│  │   (Commands)    │    │   (Orchestrator)│                    │
│  └─────────────────┘    └─────────────────┘                    │
│           │                       │                             │
│           ▼                       ▼                             │
│  ┌─────────────────┐    ┌─────────────────┐    ┌──────────────┐ │
│  │   TextProcessor │    │   VectorStore   │    │ OllamaClient │ │
│  │   (Chunking)    │    │   (In-Memory)   │    │   (HTTP)     │ │
│  └─────────────────┘    └─────────────────┘    └──────────────┘ │
└─────────────────────────────────────────────────────────────────┘
```

## Detailed Component Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│                        RAG CLI Components                       │
├─────────────────────────────────────────────────────────────────┤
│                                                                 │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │                Spring Shell Layer                       │   │
│  │  ┌─────────────────────────────────────────────────┐   │   │
│  │  │              CliCommands                        │   │   │
│  │  │  • ask <question>                               │   │   │
│  │  │  • load-md <path>                               │   │   │
│  │  │  • list-files                                   │   │   │
│  │  │  • clear-file <name>                            │   │   │
│  │  │  • clear-all                                    │   │   │
│  │  │  • stats                                        │   │   │
│  │  │  • help                                         │   │   │
│  │  └─────────────────────────────────────────────────┘   │   │
│  └─────────────────────────────────────────────────────────┘   │
│                                │                               │
│                                ▼                               │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │                Service Layer                           │   │
│  │  ┌─────────────────┐    ┌─────────────────┐            │   │
│  │  │   RagService    │    │  OllamaClient   │            │   │
│  │  │  (Orchestrator) │    │   (HTTP Client) │            │   │
│  │  │                 │    │                 │            │   │
│  │  │  • processMd()  │◄──►│  • chat()       │            │   │
│  │  │  • askQuestion()│    │  • getEmbedding()│           │   │
│  │  │  • buildContext()│   │  • isModelAvail()│           │   │
│  │  └─────────────────┘    └─────────────────┘            │   │
│  │           │                       │                    │   │
│  │           ▼                       ▼                    │   │
│  │  ┌─────────────────┐    ┌─────────────────┐            │   │
│  │  │  TextProcessor  │    │   VectorStore   │            │   │
│  │  │  (Text Chunking)│    │  (In-Memory DB) │            │   │
│  │  │                 │    │                 │            │   │
│  │  │  • processMd()  │    │  • addChunk()   │            │   │
│  │  │  • cleanMd()    │    │  • findSimilar()│            │   │
│  │  │  • splitChunks()│    │  • cosineSim()  │            │   │
│  │  │  • applyOverlap()│   │  • getChunks()  │            │   │
│  │  └─────────────────┘    └─────────────────┘            │   │
│  └─────────────────────────────────────────────────────────┘   │
│                                │                               │
│                                ▼                               │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │                Data Layer                              │   │
│  │  ┌─────────────────┐    ┌─────────────────┐            │   │
│  │  │  DocumentChunk  │    │ SimilarityResult│            │   │
│  │  │  (Data Model)   │    │  (Search Result)│            │   │
│  │  │                 │    │                 │            │   │
│  │  │  • id           │    │  • chunk        │            │   │
│  │  │  • content      │    │  • similarity   │            │   │
│  │  │  • embedding    │    │                 │            │   │
│  │  │  • sourceFile   │    │                 │            │   │
│  │  │  • chunkIndex   │    │                 │            │   │
│  │  └─────────────────┘    └─────────────────┘            │   │
│  └─────────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────────┘
```

## Class Flow Diagrams

### 1. Application Startup Flow

```
Application.main()
    │
    ▼
SpringApplication.run()
    │
    ▼
@Bean CommandLineRunner
    │
    ▼
OllamaClient.isModelAvailable()
    │
    ▼
Spring Shell Interface Ready
    │
    └─── User can enter commands
```

### 2. Document Loading Flow (load-md command)

```
CliCommands.loadMarkdown()
    │
    ▼
RagService.processMarkdownFile()
    │
    ├─── TextProcessor.processMarkdownFile()
    │     │
    │     ├─── cleanMarkdown()
    │     ├─── splitIntoChunks()
    │     └─── applyOverlap()
    │
    ▼
RagService.generateEmbeddingsForChunks()
    │
    ├─── For each chunk:
    │     │
    │     └─── OllamaClient.getEmbedding()
    │           │
    │           └─── HTTP POST /api/embeddings
    │
    ▼
VectorStore.addChunks()
    │
    ├─── addChunk() for each chunk
    └─── Store in ConcurrentHashMap
```

### 3. Question Answering Flow (ask command)

```
CliCommands.ask()
    │
    ▼
RagService.askQuestion()
    │
    ├─── OllamaClient.getEmbedding(question)
    │     │
    │     └─── HTTP POST /api/embeddings
    │
    ▼
VectorStore.findSimilarChunks()
    │
    ├─── cosineSimilarity() for each chunk
    ├─── Filter by threshold
    └─── Sort by similarity score
    │
    ▼
RagService.buildContext()
    │
    ├─── Combine retrieved chunks
    └─── Format as context string
    │
    ▼
RagService.buildSystemPrompt()
    │
    ├─── Add context to system prompt
    └─── Create RAG prompt
    │
    ▼
OllamaClient.chat(question, systemPrompt)
    │
    └─── HTTP POST /api/chat
```

## Data Flow Diagram

```
┌─────────────────────────────────────────────────────────────────┐
│                        RAG Data Flow                           │
├─────────────────────────────────────────────────────────────────┤
│                                                                 │
│  ┌─────────────┐    ┌─────────────┐    ┌─────────────┐         │
│  │   Markdown  │    │   Text      │    │  Document   │         │
│  │   File      │───►│ Processor   │───►│   Chunks    │         │
│  │             │    │             │    │             │         │
│  └─────────────┘    └─────────────┘    └─────────────┘         │
│                                │                │              │
│                                ▼                ▼              │
│  ┌─────────────┐    ┌─────────────┐    ┌─────────────┐         │
│  │   Ollama    │◄───│  Embeddings │◄───│   Vector    │         │
│  │   API       │    │  Generator  │    │   Store     │         │
│  │             │    │             │    │             │         │
│  └─────────────┘    └─────────────┘    └─────────────┘         │
│         │                   │                │                 │
│         ▼                   ▼                ▼                 │
│  ┌─────────────┐    ┌─────────────┐    ┌─────────────┐         │
│  │   User      │    │  Similarity │    │  Retrieved  │         │
│  │  Question   │───►│   Search    │───►│   Chunks    │         │
│  │             │    │             │    │             │         │
│  └─────────────┘    └─────────────┘    └─────────────┘         │
│         │                   │                │                 │
│         ▼                   ▼                ▼                 │
│  ┌─────────────┐    ┌─────────────┐    ┌─────────────┐         │
│  │   RAG       │    │   Context   │    │   Ollama    │         │
│  │  Response   │◄───│  Building   │◄───│   Chat API  │         │
│  │             │    │             │    │             │         │
│  └─────────────┘    └─────────────┘    └─────────────┘         │
└─────────────────────────────────────────────────────────────────┘
```

## Class Hierarchy and Dependencies

```
┌─────────────────────────────────────────────────────────────────┐
│                    Class Dependencies                           │
├─────────────────────────────────────────────────────────────────┤
│                                                                 │
│  Application (Spring Boot Entry Point)                         │
│  │                                                             │
│  ├─── @Bean CommandLineRunner                                  │
│  │    └─── OllamaClient                                        │
│  │                                                             │
│  └─── Spring Shell Auto-Configuration                         │
│       └─── CliCommands                                         │
│            └─── RagService                                     │
│                 │                                              │
│                 ├─── OllamaClient                              │
│                 │    ├─── OllamaConfig                         │
│                 │    ├─── WebClient                            │
│                 │    └─── DTOs (Request/Response)              │
│                 │                                              │
│                 ├─── VectorStore                               │
│                 │    ├─── RagConfig                            │
│                 │    ├─── DocumentChunk                        │
│                 │    └─── SimilarityResult                     │
│                 │                                              │
│                 └─── TextProcessor                             │
│                      └─── RagConfig                            │
│                                                                 │
└─────────────────────────────────────────────────────────────────┘
```

## Configuration Flow

```
application.yml
    │
    ├─── OllamaConfig
    │    ├─── base-url: http://localhost:11434
    │    ├─── model: mistral
    │    ├─── embedding-model: nomic-embed-text
    │    ├─── max-tokens: 1000
    │    └─── temperature: 0.7
    │
    └─── RagConfig
         ├─── chunk-size: 800
         ├─── chunk-overlap: 100
         ├─── max-retrieved-chunks: 5
         └─── similarity-threshold: 0.7
```

## Design Patterns

The RAG CLI application implements several key design patterns:

### 1. **Dependency Injection**
- Spring's IoC container manages all dependencies
- Promotes loose coupling and testability
- Configuration-driven dependency resolution

### 2. **Command Pattern**
- Spring Shell commands encapsulate operations
- Each command is a self-contained operation
- Easy to add new commands without affecting existing ones

### 3. **Service Layer Pattern**
- Business logic separated from presentation layer
- Clear separation of concerns
- RagService orchestrates complex operations

### 4. **Repository Pattern**
- VectorStore abstracts data access
- In-memory implementation can be swapped for persistent storage
- Clean interface for data operations

### 5. **Strategy Pattern**
- Configurable similarity search algorithms
- Pluggable text processing strategies
- Easy to extend with new processing methods

### 6. **Reactive Programming**
- WebClient for non-blocking HTTP calls
- Reactive streams for handling async operations
- Better resource utilization

### 7. **Builder Pattern**
- DTOs use builder-like construction
- Fluent API for complex object creation
- Immutable data structures

## Performance Characteristics

### Memory Usage
- **In-memory vector store**: Scales linearly with document size
- **ConcurrentHashMap**: Thread-safe storage with O(1) average access time
- **Embedding vectors**: 768 dimensions per chunk (nomic-embed-text model)

### CPU Performance
- **Cosine similarity**: O(n) per query where n = number of chunks
- **Text processing**: O(m) where m = document length
- **Embedding generation**: Offloaded to Ollama API

### Network Performance
- **Local Ollama API**: Low latency HTTP calls
- **Batch processing**: Sequential embedding generation
- **Connection pooling**: WebClient manages HTTP connections

### Storage Characteristics
- **No persistent storage**: Stateless between application runs
- **Memory-only**: All data lost on restart
- **Scalability**: Limited by available RAM

### Concurrency
- **Thread-safe**: ConcurrentHashMap for vector storage
- **Reactive**: Non-blocking HTTP operations
- **Single-threaded CLI**: Spring Shell handles user input sequentially

## Component Responsibilities

### **CliCommands**
- User interface layer
- Command validation and error handling
- User feedback and output formatting

### **RagService**
- Business logic orchestration
- RAG workflow coordination
- Context building and prompt construction

### **OllamaClient**
- External API communication
- HTTP request/response handling
- Error handling and retry logic

### **VectorStore**
- In-memory data storage
- Similarity search algorithms
- Data indexing and retrieval

### **TextProcessor**
- Document parsing and cleaning
- Text chunking strategies
- Content preprocessing

### **Configuration Classes**
- Externalized configuration
- Type-safe property binding
- Environment-specific settings

## Extension Points

The architecture is designed for easy extension:

1. **Storage Backend**: Replace VectorStore with SQLite/Redis implementation
2. **Embedding Models**: Add support for different embedding providers
3. **Document Types**: Extend TextProcessor for new file formats
4. **Similarity Algorithms**: Implement different similarity metrics
5. **API Providers**: Add support for OpenAI, Anthropic, etc.
6. **Persistence**: Add database integration for long-term storage

## Security Considerations

- **Local API**: Ollama runs locally, no external data transmission
- **No authentication**: CLI application for local use only
- **Memory safety**: Java's memory management prevents buffer overflows
- **Input validation**: Spring Shell provides built-in validation

## Monitoring and Observability

- **Structured logging**: SLF4J with configurable log levels
- **Performance metrics**: HTTP request timing and response codes
- **Error tracking**: Comprehensive exception handling and logging
- **Debug information**: Detailed logging for troubleshooting

This architecture provides a solid foundation for a RAG CLI application that is maintainable, extensible, and performant for local document processing and question-answering workflows.
