package com.xqy.snsdemo.im.kafka;

import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

@Component
public class KafkaStringMessageHandler implements KafkaMessageHandler<String> {
    @Override
    public String getType() {
        return "STRING";
    }

    @Override
    public void handle(String data, Acknowledgment ack) {

        System.out.println("[STRING] 处理字符串消息: " + data);

        // 成功后手动提交 offset
        ack.acknowledge();
    }
}
