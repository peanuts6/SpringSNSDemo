package com.xqy.snsdemo.im.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.xqy.snsdemo.im.model.Message;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@Service
public class KafkaMessageProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public KafkaMessageProducer(KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public <T> void send(String type, T data) {
        try {
            // 包装消息：包含 type + data
            String payload = objectMapper.writeValueAsString(
                    Map.of("type", type, "data", data)
            );

            // 发送到统一的 topic
            kafkaTemplate.send("kafka-topic", payload);
            System.out.println("[PRODUCER] 已发送消息 type=" + type + " payload=" + payload);
        } catch (Exception e) {
            throw new RuntimeException("消息发送失败", e);
        }
    }

    // 发送到指定 topic
    public <T> void send(String topic, String type, T data) {
        try {
            // 如果是实体消息，自动生成 UUID 和创建时间
            if (data instanceof Message message) {
                if (message.getMessageUuid() == null) {
                    message.setMessageUuid(UUID.randomUUID().toString());
                }
                if (message.getCreatedAt() == null) {
                    message.setCreatedAt(Timestamp.valueOf(LocalDateTime.now()));
                }
                // 如果是 String 类型，可选择是否封装 UUID
                // 这里示例不生成 UUID
                // 如果需要 UUID，可以像 Message 一样封装成 Map
            }
            //Object payloadData = data;

            String payload = objectMapper.writeValueAsString(
                    Map.of("type", type, "data", data)
            );
            kafkaTemplate.send(topic, payload);
            System.out.println("[PRODUCER] 已发送消息到 " + topic + "，type=" + type + " payload=" + payload);
        } catch (Exception e) {
            throw new RuntimeException("消息发送失败", e);
        }
    }

    /**
     * 发送消息到 DLT（死信队列）
     */
    public <T> void sendToDLT(String originalTopic, int partition, String type, T data) {
        String dltTopic = originalTopic + ".DLT";
        try {
            String payload = objectMapper.writeValueAsString(
                    Map.of("type", type, "data", data)
            );

            kafkaTemplate.send(dltTopic, partition, null, payload);
            //kafkaTemplate.send(new TopicPartition(dltTopic, partition), null, payload);
            System.out.println("[PRODUCER][DLT] 已发送消息到 " + dltTopic + "，type=" + type);
        } catch (Exception e) {
            throw new RuntimeException("DLT 消息发送失败", e);
        }
    }



    /**
     * 发送消息（带 messageId 作为 key）
     */
    public void sendMessage(String content, String sender, String receiver) {
        /*String messageId = UUID.randomUUID().toString(); // 唯一ID

        // 拼装消息体，可以用 JSON 格式
        String payload = String.format("{\"messageUuid\":\"%s\",\"content\":\"%s\",\"senderId\":\"%s\",\"receiverId\":\"%s\"}",
                messageId, content, sender, receiver);

        ProducerRecord<String, String> record =
                new ProducerRecord<>(TOPIC, messageId, payload);
        System.out.printf("messageId%s,record%s%n", messageId, record.toString());
        try {
            Future<RecordMetadata> future = producer.send(record);
            RecordMetadata metadata = future.get();
            System.out.printf("[IM PRODUCER] Sent messageId=%s, topic=%s, partition=%d, offset=%d%n",
                    messageId, metadata.topic(), metadata.partition(), metadata.offset());
        } catch (Exception e) {
            e.printStackTrace();
        }*/
    }

    public void sendStringMessage(String topic, String message) {
        kafkaTemplate.send(topic, message);
        System.out.println("✅ Sent message: " + message + " to topic: " + topic);
        //
    }

}
