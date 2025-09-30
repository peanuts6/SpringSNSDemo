package com.xqy.snsdemo.im.kafka;

import com.alibaba.fastjson.JSONObject;
import com.xqy.snsdemo.im.model.Message;
import com.xqy.snsdemo.im.repo.MessageRepository;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class KalfkaEntityMessageHandler implements KafkaMessageHandler<Message> {
    private final MessageRepository repository;

    public KalfkaEntityMessageHandler(MessageRepository repository) {
        this.repository = repository;
    }

    @Override
    public String getType() {
        return "MESSAGE";
    }

    @Override
    public void handle(Message message, Acknowledgment ack) {
        System.out.println("[MESSAGE] 处理实体消息: " + JSONObject.toJSONString(message));
        try {
            String uuid = message.getMessageUuid();

            // 幂等性检查：根据 messageId 去 DB 查询是否已存在
            Optional<Message> existing = repository.findByMessageUuid(uuid);
            if (existing.isPresent()) {
                System.out.println("[IM PERSIST] Duplicate message ignored, messageId=" + uuid);
                return;
            }

            repository.save(message);

            // 成功后手动提交 offset
            ack.acknowledge();

            System.out.println("[IM PERSIST] Saved message: " + uuid);
        } catch (Exception e) {
            System.err.println("[IM PERSIST ERROR] " + e.getMessage());
            throw e; // 可继续抛出到调用方
        }
    }
}
