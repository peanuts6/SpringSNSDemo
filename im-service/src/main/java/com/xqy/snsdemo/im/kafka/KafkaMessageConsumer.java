package com.xqy.snsdemo.im.kafka;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Service;

@Service
public class KafkaMessageConsumer {
    private final KafkaMessageDispatcher dispatcher;

    public KafkaMessageConsumer(KafkaMessageDispatcher dispatcher) {
        this.dispatcher = dispatcher;
    }

    @KafkaListener(topics = "kafka-topic", groupId = "kafka-consumer-group", containerFactory = "kafkaListenerContainerFactory")
    public void consume(String payload, Acknowledgment ack) {
        System.out.println("📩 Received message: " + payload);
        dispatcher.dispatch(payload, ack);
    }

    @KafkaListener(topics = "kafka-topic.DLT", groupId = "dlq-kafka-consumer-group", containerFactory = "kafkaListenerContainerFactory")
    public void consumeDLT(String payload, Acknowledgment ack) {
        System.err.println("[DLT] 收到死信消息: " + payload);
        dispatcher.dispatch(payload, ack);
        // TODO: 这里可以加告警、人工干预逻辑
    }

    /*@KafkaListener(topics = "demo-topic-string", groupId = "kafka-string-consumer-group", containerFactory = "stringKafkaListenerContainerFactory")
    public void consume(String message) {
        System.out.println("📩 Received message: " + message);
        //
    }*/
}
