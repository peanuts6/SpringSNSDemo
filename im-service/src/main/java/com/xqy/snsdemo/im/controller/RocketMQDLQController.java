/*
死信队列消费
POST http://localhost:8084/rocketmq/dlq/consume?consumerGroup=rocket-consumer-group
 */
package com.xqy.snsdemo.im.controller;

import org.apache.rocketmq.client.consumer.DefaultMQPushConsumer;
import org.apache.rocketmq.client.consumer.listener.ConsumeConcurrentlyContext;
import org.apache.rocketmq.client.consumer.listener.ConsumeConcurrentlyStatus;
import org.apache.rocketmq.client.consumer.listener.MessageListenerConcurrently;
import org.apache.rocketmq.common.message.MessageExt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class RocketMQDLQController {
    @PostMapping("/rocketmq/dlq/consume")
    public String consumeDLQ(@RequestParam String consumerGroup) throws Exception {
        String dlqTopic = "%DLQ%" + consumerGroup;

        DefaultMQPushConsumer consumer = new DefaultMQPushConsumer("dlq-consumer-" + consumerGroup);
        consumer.setNamesrvAddr("127.0.0.1:9876"); // TODO: 改成你的 NameServer
        consumer.subscribe(dlqTopic, "*");

        consumer.registerMessageListener(new MessageListenerConcurrently() {
            @Override
            public ConsumeConcurrentlyStatus consumeMessage(List<MessageExt> msgs, ConsumeConcurrentlyContext context) {
                for (MessageExt msg : msgs) {
                    System.out.printf("死信消息: msgId=%s, body=%s%n", msg.getMsgId(), new String(msg.getBody()));
                }
                return ConsumeConcurrentlyStatus.CONSUME_SUCCESS;
            }
        });

        consumer.start();
        return "DLQ Consumer started for group: " + consumerGroup;
    }
}
