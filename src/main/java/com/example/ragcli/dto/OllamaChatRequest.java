package com.example.ragcli.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/**
 * Data Transfer Object for Ollama chat completion requests.
 * 
 * <p>This class represents the request payload sent to the Ollama API for
 * chat completion operations. It includes the model name, conversation
 * messages, streaming configuration, and generation options.</p>
 * 
 * <p>Key components:</p>
 * <ul>
 *   <li>Model specification for the AI model to use</li>
 *   <li>Message list containing the conversation history</li>
 *   <li>Streaming configuration for real-time responses</li>
 *   <li>Generation options for controlling output behavior</li>
 * </ul>
 * 
 * <p>The class uses Jackson annotations for JSON serialization and
 * includes nested classes for Message and Options structures.</p>
 * 
 * @author RAG CLI Team
 * @version 1.0.0
 * @since 1.0.0
 * @see com.fasterxml.jackson.annotation.JsonProperty
 */
public class OllamaChatRequest {
    /**
     * The name of the AI model to use for chat completion.
     * 
     * <p>This specifies which Ollama model should be used for generating
     * the response. Common models include 'mistral', 'llama2', 'codellama', etc.</p>
     */
    private String model;
    
    /**
     * List of conversation messages for the chat completion.
     * 
     * <p>This contains the conversation history including user messages,
     * system prompts, and assistant responses. The order matters as it
     * represents the chronological flow of the conversation.</p>
     */
    private List<Message> messages;
    
    /**
     * Whether to stream the response in real-time.
     * 
     * <p>When true, the response will be streamed token by token as it's
     * generated. When false, the complete response will be returned at once.</p>
     */
    private boolean stream = false;
    
    /**
     * Generation options for controlling output behavior.
     * 
     * <p>Contains parameters like maximum tokens, temperature, and other
     * generation settings that control how the model generates responses.</p>
     */
    private Options options;

    /**
     * Default constructor for Jackson deserialization.
     */
    public OllamaChatRequest() {}

    /**
     * Constructs a new OllamaChatRequest with the specified model and messages.
     * 
     * @param model the AI model to use for chat completion
     * @param messages the conversation messages
     */
    public OllamaChatRequest(String model, List<Message> messages) {
        this.model = model;
        this.messages = messages;
    }

    /**
     * Gets the AI model name.
     * 
     * @return the model name
     */
    public String getModel() {
        return model;
    }

    /**
     * Sets the AI model name.
     * 
     * @param model the model name to set
     */
    public void setModel(String model) {
        this.model = model;
    }

    /**
     * Gets the list of conversation messages.
     * 
     * @return the messages list
     */
    public List<Message> getMessages() {
        return messages;
    }

    /**
     * Sets the list of conversation messages.
     * 
     * @param messages the messages list to set
     */
    public void setMessages(List<Message> messages) {
        this.messages = messages;
    }

    /**
     * Gets the streaming configuration.
     * 
     * @return true if streaming is enabled, false otherwise
     */
    public boolean isStream() {
        return stream;
    }

    /**
     * Sets the streaming configuration.
     * 
     * @param stream true to enable streaming, false to disable
     */
    public void setStream(boolean stream) {
        this.stream = stream;
    }

    /**
     * Gets the generation options.
     * 
     * @return the options object
     */
    public Options getOptions() {
        return options;
    }

    /**
     * Sets the generation options.
     * 
     * @param options the options object to set
     */
    public void setOptions(Options options) {
        this.options = options;
    }

    /**
     * Represents a single message in the conversation.
     * 
     * <p>Each message has a role (system, user, assistant) and content.
     * The role determines how the message is interpreted by the AI model.</p>
     * 
     * <p>Common roles:</p>
     * <ul>
     *   <li>system - System instructions and context</li>
     *   <li>user - User input and questions</li>
     *   <li>assistant - AI model responses</li>
     * </ul>
     */
    public static class Message {
        /**
         * The role of the message sender.
         * 
         * <p>Determines how the message is interpreted by the AI model.
         * Common values are 'system', 'user', and 'assistant'.</p>
         */
        private String role;
        
        /**
         * The content of the message.
         * 
         * <p>Contains the actual text content of the message that will
         * be processed by the AI model.</p>
         */
        private String content;

        /**
         * Default constructor for Jackson deserialization.
         */
        public Message() {}

        /**
         * Constructs a new Message with the specified role and content.
         * 
         * @param role the role of the message sender
         * @param content the message content
         */
        public Message(String role, String content) {
            this.role = role;
            this.content = content;
        }

        /**
         * Gets the message role.
         * 
         * @return the role of the message sender
         */
        public String getRole() {
            return role;
        }

        /**
         * Sets the message role.
         * 
         * @param role the role to set
         */
        public void setRole(String role) {
            this.role = role;
        }

        /**
         * Gets the message content.
         * 
         * @return the message content
         */
        public String getContent() {
            return content;
        }

        /**
         * Sets the message content.
         * 
         * @param content the content to set
         */
        public void setContent(String content) {
            this.content = content;
        }
    }

    /**
     * Represents generation options for controlling AI model output.
     * 
     * <p>This class contains parameters that control how the AI model
     * generates responses, including token limits and creativity settings.</p>
     * 
     * <p>Key parameters:</p>
     * <ul>
     *   <li>num_predict - Maximum number of tokens to generate</li>
     *   <li>temperature - Controls randomness and creativity (0.0 to 1.0)</li>
     * </ul>
     * 
     * <p>Higher temperature values result in more creative but potentially
     * less coherent responses, while lower values produce more focused
     * and deterministic outputs.</p>
     */
    public static class Options {
        /**
         * Maximum number of tokens to generate in the response.
         * 
         * <p>This limits the length of the generated response. Setting it
         * too low may result in incomplete responses, while setting it too
         * high may lead to unnecessarily long outputs.</p>
         */
        private int num_predict;
        
        /**
         * Temperature setting for controlling response creativity.
         * 
         * <p>Controls the randomness of the generated response. Values range
         * from 0.0 (deterministic) to 1.0 (highly creative). Typical values
         * are between 0.1 and 0.9.</p>
         */
        private double temperature;

        /**
         * Default constructor for Jackson deserialization.
         */
        public Options() {}

        /**
         * Constructs a new Options object with the specified parameters.
         * 
         * @param num_predict maximum number of tokens to generate
         * @param temperature creativity setting (0.0 to 1.0)
         */
        public Options(int num_predict, double temperature) {
            this.num_predict = num_predict;
            this.temperature = temperature;
        }

        /**
         * Gets the maximum number of tokens to generate.
         * 
         * @return the maximum token count
         */
        @JsonProperty("num_predict")
        public int getNum_predict() {
            return num_predict;
        }

        /**
         * Sets the maximum number of tokens to generate.
         * 
         * @param num_predict the maximum token count to set
         */
        public void setNum_predict(int num_predict) {
            this.num_predict = num_predict;
        }

        /**
         * Gets the temperature setting for creativity control.
         * 
         * @return the temperature value (0.0 to 1.0)
         */
        public double getTemperature() {
            return temperature;
        }

        /**
         * Sets the temperature setting for creativity control.
         * 
         * @param temperature the temperature value to set (0.0 to 1.0)
         */
        public void setTemperature(double temperature) {
            this.temperature = temperature;
        }
    }
}
