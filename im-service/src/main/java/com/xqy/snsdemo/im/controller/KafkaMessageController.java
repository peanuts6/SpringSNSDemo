package com.xqy.snsdemo.im.controller;

import com.xqy.snsdemo.im.kafka.KafkaMessageProducer;
import com.xqy.snsdemo.im.model.Message;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/messages")
public class KafkaMessageController {
    private final KafkaMessageProducer kafkaProducer;

    public KafkaMessageController(KafkaMessageProducer producerService) {
        this.kafkaProducer = producerService;
    }

    /*
    curl -X POST "http://localhost:8084/messages/send?msg=helloKafka"
     */
    @PostMapping("/sendString")
    public ResponseEntity<String> sendString(@RequestParam String msg) {
        kafkaProducer.send("STRING", msg);
        return ResponseEntity.ok().body("String Message sent: " + msg);
    }

    /*
    curl -X POST "http://localhost:8084/messages/sendnew?content=helloKafka&sender=0&receiver=1"
    curl -X POST "http://localhost:8084/messages/sendnew?receiver=2&content=helloKafkaB&sender=0"
    curl -X POST "http://localhost:8084/messages/sendnew?receiver=3&content=helloKafkaC&sender=0"
     */
    @PostMapping("/sendnew")
    public ResponseEntity<String> send(@RequestParam String content,
                                       @RequestParam Long sender,
                                       @RequestParam Long receiver) {
        System.out.println(String.format("content%s,sender%s,receiver%s", content, sender, receiver));
        Message message = new Message();
        message.setContent(content);
        message.setSenderId(sender);
        message.setReceiverId(receiver);
        kafkaProducer.send("kafka-topic", "MESSAGE", message);
        return ResponseEntity.ok().body("Message sent: " + content);
    }

    @PostMapping("/sendString2")
    public ResponseEntity<String> sendStringOld(@RequestParam String msg) {
        kafkaProducer.sendStringMessage("demo-topic-string", msg);
        return ResponseEntity.ok().body("String Message sent: " + msg);
    }

    @PostMapping("/sendold")
    public String sendOld(@RequestParam String content,
                       @RequestParam String sender,
                       @RequestParam String receiver) {
        System.out.println(String.format("content%s,sender%s,receiver%s", content, sender, receiver));
        kafkaProducer.sendMessage(content, sender, receiver);
        return "Message sent: " + content;
    }
}
