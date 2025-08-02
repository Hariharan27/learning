package com.inventory.userservice.event.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.*;
import org.springframework.kafka.support.serializer.JsonDeserializer;
import org.springframework.kafka.support.serializer.JsonSerializer;

import java.util.HashMap;
import java.util.Map;

/**
 * Kafka Configuration for User Service.
 * Configures Kafka producers, consumers, and topics for event-driven communication.
 */
@Configuration
@EnableKafka
public class KafkaConfig {

    @Value("${spring.kafka.bootstrap-servers:localhost:9092}")
    private String bootstrapServers;

    @Value("${spring.kafka.consumer.group-id:user-service-group}")
    private String consumerGroupId;

    @Value("${spring.kafka.consumer.auto-offset-reset:earliest}")
    private String autoOffsetReset;

    @Value("${spring.kafka.producer.acks:all}")
    private String acks;

    @Value("${spring.kafka.producer.retries:3}")
    private int retries;

    @Value("${spring.kafka.producer.batch-size:16384}")
    private int batchSize;

    @Value("${spring.kafka.producer.buffer-memory:33554432}")
    private int bufferMemory;

    @Value("${spring.kafka.consumer.max-poll-records:500}")
    private int maxPollRecords;

    @Value("${spring.kafka.consumer.session-timeout:30000}")
    private int sessionTimeout;

    @Value("${spring.kafka.consumer.heartbeat-interval:10000}")
    private int heartbeatInterval;

    // Topic names
    public static final String USER_CREATED_TOPIC = "user.created";
    public static final String USER_UPDATED_TOPIC = "user.updated";
    public static final String USER_DELETED_TOPIC = "user.deleted";
    public static final String USER_ACTIVATED_TOPIC = "user.activated";
    public static final String USER_DEACTIVATED_TOPIC = "user.deactivated";
    public static final String USER_LOGIN_TOPIC = "user.login";
    public static final String USER_LOGOUT_TOPIC = "user.logout";
    public static final String USER_PASSWORD_CHANGED_TOPIC = "user.password.changed";
    public static final String USER_ROLE_CHANGED_TOPIC = "user.role.changed";
    public static final String USER_SESSION_EXPIRED_TOPIC = "user.session.expired";

    // Consumer topics for listening to other services
    public static final String PRODUCT_CREATED_TOPIC = "product.created";
    public static final String PRODUCT_UPDATED_TOPIC = "product.updated";
    public static final String INVENTORY_UPDATED_TOPIC = "inventory.updated";
    public static final String ORDER_CREATED_TOPIC = "order.created";
    public static final String ORDER_UPDATED_TOPIC = "order.updated";
    public static final String NOTIFICATION_SENT_TOPIC = "notification.sent";

    /**
     * Configure Kafka producer factory
     */
    @Bean
    public ProducerFactory<String, Object> producerFactory() {
        Map<String, Object> configProps = new HashMap<>();
        configProps.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        configProps.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        configProps.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JsonSerializer.class);
        configProps.put(ProducerConfig.ACKS_CONFIG, acks);
        configProps.put(ProducerConfig.RETRIES_CONFIG, retries);
        configProps.put(ProducerConfig.BATCH_SIZE_CONFIG, batchSize);
        configProps.put(ProducerConfig.BUFFER_MEMORY_CONFIG, bufferMemory);
        configProps.put(ProducerConfig.ENABLE_IDEMPOTENCE_CONFIG, true);
        configProps.put(ProducerConfig.MAX_IN_FLIGHT_REQUESTS_PER_CONNECTION, 5);
        configProps.put(ProducerConfig.COMPRESSION_TYPE_CONFIG, "snappy");
        configProps.put(ProducerConfig.LINGER_MS_CONFIG, 10);
        configProps.put(ProducerConfig.REQUEST_TIMEOUT_MS_CONFIG, 30000);
        configProps.put(ProducerConfig.DELIVERY_TIMEOUT_MS_CONFIG, 120000);
        
        return new DefaultKafkaProducerFactory<>(configProps);
    }

    /**
     * Configure Kafka consumer factory
     */
    @Bean
    public ConsumerFactory<String, Object> consumerFactory() {
        Map<String, Object> configProps = new HashMap<>();
        configProps.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        configProps.put(ConsumerConfig.GROUP_ID_CONFIG, consumerGroupId);
        configProps.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, autoOffsetReset);
        configProps.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        configProps.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, JsonDeserializer.class);
        configProps.put(ConsumerConfig.MAX_POLL_RECORDS_CONFIG, maxPollRecords);
        configProps.put(ConsumerConfig.SESSION_TIMEOUT_MS_CONFIG, sessionTimeout);
        configProps.put(ConsumerConfig.HEARTBEAT_INTERVAL_MS_CONFIG, heartbeatInterval);
        configProps.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, false);
        configProps.put(ConsumerConfig.AUTO_COMMIT_INTERVAL_MS_CONFIG, 1000);
        configProps.put(ConsumerConfig.FETCH_MIN_BYTES_CONFIG, 1);
        configProps.put(ConsumerConfig.FETCH_MAX_WAIT_MS_CONFIG, 500);
        configProps.put(ConsumerConfig.MAX_POLL_INTERVAL_MS_CONFIG, 300000);
        configProps.put(JsonDeserializer.TRUSTED_PACKAGES, "*");
        configProps.put(JsonDeserializer.USE_TYPE_INFO_HEADERS, false);
        configProps.put(JsonDeserializer.VALUE_DEFAULT_TYPE, "java.lang.Object");
        
        return new DefaultKafkaConsumerFactory<>(configProps);
    }

    /**
     * Configure Kafka template
     */
    @Bean
    public KafkaTemplate<String, Object> kafkaTemplate() {
        return new KafkaTemplate<>(producerFactory());
    }

    /**
     * Configure Kafka listener container factory
     */
    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, Object> kafkaListenerContainerFactory() {
        ConcurrentKafkaListenerContainerFactory<String, Object> factory = 
            new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(consumerFactory());
        factory.setConcurrency(3); // Number of concurrent consumers
        factory.getContainerProperties().setPollTimeout(3000);
        factory.getContainerProperties().setAckMode(
            org.springframework.kafka.listener.ContainerProperties.AckMode.MANUAL_IMMEDIATE
        );
        return factory;
    }

    /**
     * Configure Kafka admin
     */
    @Bean
    public KafkaAdmin kafkaAdmin() {
        Map<String, Object> configs = new HashMap<>();
        configs.put(org.apache.kafka.clients.admin.AdminClientConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        return new KafkaAdmin(configs);
    }

    /**
     * Create Kafka topics
     */
    @Bean
    public NewTopic userCreatedTopic() {
        return new NewTopic(USER_CREATED_TOPIC, 3, (short) 1);
    }

    @Bean
    public NewTopic userUpdatedTopic() {
        return new NewTopic(USER_UPDATED_TOPIC, 3, (short) 1);
    }

    @Bean
    public NewTopic userDeletedTopic() {
        return new NewTopic(USER_DELETED_TOPIC, 3, (short) 1);
    }

    @Bean
    public NewTopic userActivatedTopic() {
        return new NewTopic(USER_ACTIVATED_TOPIC, 3, (short) 1);
    }

    @Bean
    public NewTopic userDeactivatedTopic() {
        return new NewTopic(USER_DEACTIVATED_TOPIC, 3, (short) 1);
    }

    @Bean
    public NewTopic userLoginTopic() {
        return new NewTopic(USER_LOGIN_TOPIC, 3, (short) 1);
    }

    @Bean
    public NewTopic userLogoutTopic() {
        return new NewTopic(USER_LOGOUT_TOPIC, 3, (short) 1);
    }

    @Bean
    public NewTopic userPasswordChangedTopic() {
        return new NewTopic(USER_PASSWORD_CHANGED_TOPIC, 3, (short) 1);
    }

    @Bean
    public NewTopic userRoleChangedTopic() {
        return new NewTopic(USER_ROLE_CHANGED_TOPIC, 3, (short) 1);
    }

    @Bean
    public NewTopic userSessionExpiredTopic() {
        return new NewTopic(USER_SESSION_EXPIRED_TOPIC, 3, (short) 1);
    }

    /**
     * Configure retry template for failed messages
     */
    @Bean
    public org.springframework.retry.support.RetryTemplate retryTemplate() {
        org.springframework.retry.support.RetryTemplate retryTemplate = new org.springframework.retry.support.RetryTemplate();
        
        org.springframework.retry.policy.SimpleRetryPolicy retryPolicy = new org.springframework.retry.policy.SimpleRetryPolicy();
        retryPolicy.setMaxAttempts(3);
        retryTemplate.setRetryPolicy(retryPolicy);
        
        org.springframework.retry.backoff.ExponentialBackOffPolicy backOffPolicy = new org.springframework.retry.backoff.ExponentialBackOffPolicy();
        backOffPolicy.setInitialInterval(1000);
        backOffPolicy.setMultiplier(2.0);
        backOffPolicy.setMaxInterval(10000);
        retryTemplate.setBackOffPolicy(backOffPolicy);
        
        return retryTemplate;
    }

    /**
     * Configure dead letter queue template
     */
    @Bean
    public KafkaTemplate<String, Object> deadLetterKafkaTemplate() {
        Map<String, Object> configProps = new HashMap<>();
        configProps.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        configProps.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        configProps.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JsonSerializer.class);
        configProps.put(ProducerConfig.ACKS_CONFIG, "all");
        configProps.put(ProducerConfig.RETRIES_CONFIG, 3);
        
        ProducerFactory<String, Object> deadLetterProducerFactory = new DefaultKafkaProducerFactory<>(configProps);
        return new KafkaTemplate<>(deadLetterProducerFactory);
    }

    /**
     * Get Kafka configuration properties
     */
    public Map<String, Object> getKafkaConfigProperties() {
        Map<String, Object> config = new HashMap<>();
        config.put("bootstrapServers", bootstrapServers);
        config.put("consumerGroupId", consumerGroupId);
        config.put("autoOffsetReset", autoOffsetReset);
        config.put("acks", acks);
        config.put("retries", retries);
        config.put("batchSize", batchSize);
        config.put("bufferMemory", bufferMemory);
        config.put("maxPollRecords", maxPollRecords);
        config.put("sessionTimeout", sessionTimeout);
        config.put("heartbeatInterval", heartbeatInterval);
        return config;
    }
} 