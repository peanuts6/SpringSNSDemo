package com.xqy.snsdemo.im.producer;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.apache.rocketmq.client.producer.DefaultMQProducer;
import org.apache.rocketmq.client.producer.SendResult;
import org.apache.rocketmq.common.message.Message;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class RocketMQProducer {
    @Value("${rocketmq.name-server:127.0.0.1:9876}")
    private String nameServer;

    @Value("${rocketmq.producer.group:rocket-producer-group}")
    private String producerGroup;

    private DefaultMQProducer producer;

    @PostConstruct
    public void start() throws Exception {
        producer = new DefaultMQProducer(producerGroup);
        producer.setNamesrvAddr(nameServer);
        producer.start();
        System.out.println("🚀 RocketMQ Producer started");
    }

    public void send(String topic, String body) throws Exception {
        Message msg = new Message(topic, "TagA", body.getBytes());
        SendResult result = producer.send(msg);
        System.out.println("✅ Message sent: " + result);
    }

    @PreDestroy
    public void shutdown() {
        if (producer != null) {
            producer.shutdown();
            System.out.println("🛑 RocketMQ Producer shutdown");
        }
    }

}
