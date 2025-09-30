/*
 * curl -X POST "http://localhost:8084/rocketmq/send?msg=HelloRocketMQ"
 */

package com.xqy.snsdemo.im.controller;

import com.xqy.snsdemo.im.producer.RocketMQProducer;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/rocketmq")
public class RocketMQController {
    private final RocketMQProducer producer;

    public RocketMQController(RocketMQProducer producer) {
        this.producer = producer;
    }

    @PostMapping("/send")
    public String sendMessage(@RequestParam String msg) throws Exception {
        producer.send("demo-topic",msg);
        return "消息已发送: " + msg;
    }
}
