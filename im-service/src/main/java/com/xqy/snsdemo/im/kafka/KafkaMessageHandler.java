package com.xqy.snsdemo.im.kafka;

import org.springframework.kafka.support.Acknowledgment;

public interface KafkaMessageHandler<T> {
    String getType();   // 消息类型标识，例如 "STRING" / "MESSAGE" / "EVENT" / "ALERT" ...
    void handle(T data, Acknowledgment ack);
}
