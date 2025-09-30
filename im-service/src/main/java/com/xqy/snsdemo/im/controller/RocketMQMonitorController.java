/*
查询rocketmq积压消息
调用: http://localhost:8084/rocketmq/lag?consumerGroup=rocket-consumer-group
 */
package com.xqy.snsdemo.im.controller;

import org.apache.rocketmq.common.message.MessageQueue;
import org.apache.rocketmq.remoting.protocol.admin.ConsumeStats;
import org.apache.rocketmq.remoting.protocol.admin.OffsetWrapper;
import org.apache.rocketmq.tools.admin.DefaultMQAdminExt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
public class RocketMQMonitorController {
    private final DefaultMQAdminExt adminExt;

    public RocketMQMonitorController(DefaultMQAdminExt adminExt) {
        this.adminExt = adminExt;
    }

    @GetMapping("/rocketmq/lag")
    public Map<String, Object> getConsumerLag(@RequestParam String consumerGroup) throws Exception {
        Map<String, Object> result = new HashMap<>();
        ConsumeStats consumeStats = adminExt.examineConsumeStats(consumerGroup);

        List<Map<String, Object>> offsets = new ArrayList<>();
        for (Map.Entry<MessageQueue, OffsetWrapper> entry : consumeStats.getOffsetTable().entrySet()) {
            MessageQueue mq = entry.getKey();
            OffsetWrapper ow = entry.getValue();
            long lag = ow.getBrokerOffset() - ow.getConsumerOffset();

            Map<String, Object> record = new HashMap<>();
            record.put("topic", mq.getTopic());
            record.put("queueId", mq.getQueueId());
            record.put("lag", lag);

            offsets.add(record);
        }

        result.put("consumerGroup", consumerGroup);
        result.put("offsets", offsets);
        return result;
    }
}
