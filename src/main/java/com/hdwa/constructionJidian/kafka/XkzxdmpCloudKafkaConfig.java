package com.hdwa.constructionJidian.kafka;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.kafka.KafkaProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.config.KafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.ConcurrentMessageListenerContainer;

/**
 * 第三个kafka配置
 */
@Configuration
public class XkzxdmpCloudKafkaConfig {

    /**
     * 读取第三个kafka配置
     *
     * @return 第三个kafka配置
     */
    @ConfigurationProperties(prefix = "spring.kafka.xkzxdmp.cloud")
    @Bean
    public KafkaProperties xkzxdmpCloudKafkaProperties() {
        return new KafkaProperties();
    }

    /**
     * 构建第三个kafka的生产者发送template
     *
     * @param xkzxdmpCloudKafkaProperties 第三个kafka配置
     * @return 第三个kafka的生产者发送template
     */
    @Bean
    public KafkaTemplate<String, String> xkzxdmpCloudKafkaTemplate(
            @Autowired @Qualifier("xkzxdmpCloudKafkaProperties") KafkaProperties xkzxdmpCloudKafkaProperties) {
        return new KafkaTemplate<>(xkzxdmpCloudProducerFactory(xkzxdmpCloudKafkaProperties));
    }

    /**
     * 构建第三个kafka的消费者监听容器工厂
     *
     * @param xkzxdmpCloudKafkaProperties 第三个kafka配置
     * @return 第三个kafka的消费者监听容器工厂
     */
    @Bean("xkzxdmpCloudKafkaListenerContainerFactory")
    public KafkaListenerContainerFactory<ConcurrentMessageListenerContainer<Integer, String>>
    xkzxdmpCloudKafkaListenerContainerFactory(@Autowired @Qualifier("xkzxdmpCloudKafkaProperties") KafkaProperties xkzxdmpCloudKafkaProperties) {
        ConcurrentKafkaListenerContainerFactory<Integer, String> factory =
                new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(xkzxdmpCloudConsumerFactory(xkzxdmpCloudKafkaProperties));
        return factory;
    }

    /**
     * 新建第三个kafka的消费者工厂
     *
     * @param xkzxdmpCloudKafkaProperties 第三个kafka配置
     * @return 第三个kafka的消费者工厂
     */
    private ConsumerFactory<? super Integer, ? super String> xkzxdmpCloudConsumerFactory(KafkaProperties xkzxdmpCloudKafkaProperties) {
        return new DefaultKafkaConsumerFactory<>(xkzxdmpCloudKafkaProperties.buildConsumerProperties());
    }

    /**
     * 新建第三个kafka的生产者工厂
     *
     * @param xkzxdmpCloudKafkaProperties 第三个kafka配置
     * @return 第三个kafka的生产者工厂
     */
    private DefaultKafkaProducerFactory<String, String> xkzxdmpCloudProducerFactory(KafkaProperties xkzxdmpCloudKafkaProperties) {
        return new DefaultKafkaProducerFactory<>(xkzxdmpCloudKafkaProperties.buildProducerProperties());
    }
}
