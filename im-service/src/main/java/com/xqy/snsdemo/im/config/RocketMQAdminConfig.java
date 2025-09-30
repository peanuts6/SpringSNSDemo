/*
通过 REST 接口触发查询 / 消费，查询积压消息（consumer lag）、消费死信队列（DLQ）消息
 */
package com.xqy.snsdemo.im.config;

import org.apache.rocketmq.tools.admin.DefaultMQAdminExt;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RocketMQAdminConfig {
    @Bean(destroyMethod = "shutdown")
    public DefaultMQAdminExt rocketMQAdminExt() throws Exception {
        DefaultMQAdminExt adminExt = new DefaultMQAdminExt();
        adminExt.setNamesrvAddr("127.0.0.1:9876"); // TODO: 改成你的 NameServer 地址
        adminExt.start();
        return adminExt;
    }
}
