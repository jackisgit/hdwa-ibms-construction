package com.redxun.constructionJidian.kafka;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.kafka.KafkaProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.config.KafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.ConcurrentMessageListenerContainer;

/**
 * 第一个kafka配置
 */
@Configuration
public class IepcKafkaConfig {

    /**
     * 读取第一个kafka配置
     * Primary注解表示默认以这个为准
     *
     * @return 第一个kafka配置
     */
    @Primary
    @ConfigurationProperties(prefix = "spring.kafka.iepc")
    @Bean
    public KafkaProperties iepcKafkaProperties() {
        final KafkaProperties kafkaProperties = new KafkaProperties();
        return kafkaProperties;
    }

    /**
     * 构建第一个kafka的生产者发送template
     *
     * @param iepcKafkaProperties 第一个kafka配置
     * @return 第一个kafka的生产者发送template
     */
    @Primary
    @Bean
    public KafkaTemplate<String, String> iepcKafkaTemplate(
            @Autowired @Qualifier("iepcKafkaProperties") KafkaProperties iepcKafkaProperties) {
        final KafkaTemplate<String, String> kafkaTemplate = new KafkaTemplate<>(iepcProducerFactory(iepcKafkaProperties));
        return kafkaTemplate;
    }

    @Primary
    @Bean("XinkeKafkaTemplate")
    public KafkaTemplate<String, Object> xinkeKafkaTemplate(
            @Autowired @Qualifier("iepcKafkaProperties") KafkaProperties iepcKafkaProperties) {
        final KafkaTemplate<String, Object> kafkaTemplate = new KafkaTemplate<>(xinkeProducerFactory(iepcKafkaProperties));
        return kafkaTemplate;
    }

    /**
     * 构建第一个kafka的消费者监听容器工厂
     *
     * @param iepcKafkaProperties 第一个kafka配置
     * @return 第一个kafka的消费者监听容器工厂
     */
    @Bean("iepcKafkaListenerContainerFactory")
    public KafkaListenerContainerFactory<ConcurrentMessageListenerContainer<Integer, String>>
    iepcKafkaListenerContainerFactory(@Autowired @Qualifier("iepcKafkaProperties") KafkaProperties iepcKafkaProperties) {
        ConcurrentKafkaListenerContainerFactory<Integer, String> factory =
                new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(iepcConsumerFactory(iepcKafkaProperties));
        return factory;
    }

    /**
     * 新建第一个kafka的消费者工厂
     *
     * @param iepcKafkaProperties 第一个kafka配置
     * @return 第一个kafka的消费者工厂
     */
    private ConsumerFactory<? super Integer, ? super String> iepcConsumerFactory(KafkaProperties iepcKafkaProperties) {
        final DefaultKafkaConsumerFactory<Object, Object> defaultKafkaConsumerFactory = new DefaultKafkaConsumerFactory<>(iepcKafkaProperties.buildConsumerProperties());
        return defaultKafkaConsumerFactory;
    }

    /**
     * 新建第一个kafka的生产者工厂
     *
     * @param iepcKafkaProperties 第一个kafka配置
     * @return 第一个kafka的生产者工厂
     */
    private DefaultKafkaProducerFactory<String, String> iepcProducerFactory(KafkaProperties iepcKafkaProperties) {
        DefaultKafkaProducerFactory<String, String> defaultKafkaProducerFactory = new DefaultKafkaProducerFactory<>(iepcKafkaProperties.buildProducerProperties());
        return defaultKafkaProducerFactory;
    }

    private DefaultKafkaProducerFactory<String, Object> xinkeProducerFactory(KafkaProperties iepcKafkaProperties) {
        DefaultKafkaProducerFactory<String, Object> defaultKafkaProducerFactory = new DefaultKafkaProducerFactory<>(iepcKafkaProperties.buildProducerProperties());
        return defaultKafkaProducerFactory;
    }
}
