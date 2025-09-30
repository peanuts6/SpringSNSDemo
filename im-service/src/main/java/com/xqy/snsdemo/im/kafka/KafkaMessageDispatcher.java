package com.xqy.snsdemo.im.kafka;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.core.ResolvableType;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class KafkaMessageDispatcher {
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final Map<String, HandlerWrapper<?>> handlerMap = new HashMap<>();

    public KafkaMessageDispatcher(List<KafkaMessageHandler<?>> handlers) {
        for (KafkaMessageHandler<?> handler : handlers) {
            // 解析泛型类型
            ResolvableType type = ResolvableType.forClass(handler.getClass()).as(KafkaMessageHandler.class);
            Class<?> genericClass = type.getGeneric(0).resolve();  // 获取泛型 T

            handlerMap.put(handler.getType(), new HandlerWrapper<>(handler, genericClass));
            System.out.println("[Dispatcher] 注册 Handler: " + handler.getType() + " -> " + genericClass.getSimpleName());
            System.out.println("[Dispatcher] 注册 Handler: " + handler.getType()
                    + " -> " + (genericClass != null ? genericClass.getSimpleName() : "null"));
        }
    }

    public void dispatch(String payload, Acknowledgment ack) {
        try {
            System.out.println("[DISPATCH DEBUG] 原始 payload=" + payload);
            JsonNode root = objectMapper.readTree(payload);
            String type = root.get("type").asText();
            System.out.println("[DISPATCH DEBUG] 解析出的 type=" + type);
            JsonNode dataNode = root.get("data");

            HandlerWrapper<?> wrapper = handlerMap.get(type);
            System.out.println("[DISPATCH DEBUG] 匹配到 handler=" + wrapper);

            if (wrapper == null) {
                System.err.println("[DISPATCH] 未找到处理器: " + type);
                return;
            }

            System.out.println("[DISPATCH DEBUG] handler 的泛型=" + wrapper.genericClass);

            Object data;
            if (wrapper.genericClass.equals(String.class)) {
                data = dataNode.asText();
            } else {
                data = objectMapper.treeToValue(dataNode, wrapper.genericClass);
            }

            System.out.println("[DISPATCH DEBUG] 反序列化后的 data=" + data);
            wrapper.invoke(data, ack);
        } catch (Exception e) {
            System.err.println("[DISPATCH ERROR] 消息解析失败: " + payload);
            e.printStackTrace();
        }
    }

    // 内部包装类
    private static class HandlerWrapper<T> {
        private final KafkaMessageHandler<T> handler;
        private final Class<T> genericClass;

        HandlerWrapper(KafkaMessageHandler<T> handler, Class<?> genericClass) {
            this.handler = handler;
            this.genericClass = (Class<T>) genericClass;
        }

        void invoke(Object data, Acknowledgment ack) {
            handler.handle(genericClass.cast(data), ack); // Object 强制转换成对应类型
        }
    }
}
