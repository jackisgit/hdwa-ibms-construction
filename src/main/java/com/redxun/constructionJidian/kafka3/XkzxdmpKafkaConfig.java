package com.redxun.constructionJidian.kafka3;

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
 * 第二个kafka配置
 */
@Configuration
public class XkzxdmpKafkaConfig {

    /**
     * 读取第二个kafka配置
     *
     * @return 第二个kafka配置
     */
    @ConfigurationProperties(prefix = "spring.kafka.xkzxdmp")
    @Bean
    public KafkaProperties xkzxdmpKafkaProperties() {
        return new KafkaProperties();
    }

    /**
     * 构建第二个kafka的生产者发送template
     *
     * @param xkzxdmpKafkaProperties 第二个kafka配置
     * @return 第二个kafka的生产者发送template
     */
    @Bean
    public KafkaTemplate<String, String> xkzxdmpKafkaTemplate(
            @Autowired @Qualifier("xkzxdmpKafkaProperties") KafkaProperties xkzxdmpKafkaProperties) {
        return new KafkaTemplate<>(xkzxdmpProducerFactory(xkzxdmpKafkaProperties));
    }

    /**
     * 构建第二个kafka的消费者监听容器工厂
     *
     * @param xkzxdmpKafkaProperties 第二个kafka配置
     * @return 第二个kafka的消费者监听容器工厂
     */
    @Bean("xkzxdmpKafkaListenerContainerFactory")
    public KafkaListenerContainerFactory<ConcurrentMessageListenerContainer<Integer, String>>
    xkzxdmpKafkaListenerContainerFactory(@Autowired @Qualifier("xkzxdmpKafkaProperties") KafkaProperties xkzxdmpKafkaProperties) {
        ConcurrentKafkaListenerContainerFactory<Integer, String> factory =
                new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(xkzxdmpConsumerFactory(xkzxdmpKafkaProperties));
        return factory;
    }

    /**
     * 新建第二个kafka的消费者工厂
     *
     * @param xkzxdmpKafkaProperties 第二个kafka配置
     * @return 第二个kafka的消费者工厂
     */
    private ConsumerFactory<? super Integer, ? super String> xkzxdmpConsumerFactory(KafkaProperties xkzxdmpKafkaProperties) {
        return new DefaultKafkaConsumerFactory<>(xkzxdmpKafkaProperties.buildConsumerProperties());
    }

    /**
     * 新建第二个kafka的生产者工厂
     *
     * @param xkzxdmpKafkaProperties 第二个kafka配置
     * @return 第二个kafka的生产者工厂
     */
    private DefaultKafkaProducerFactory<String, String> xkzxdmpProducerFactory(KafkaProperties xkzxdmpKafkaProperties) {
        return new DefaultKafkaProducerFactory<>(xkzxdmpKafkaProperties.buildProducerProperties());
    }
}
