package com.idklabs.blight.master.websocket;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.Set;

import org.eclipse.jetty.websocket.api.annotations.OnWebSocketMessage;
import org.reflections.ReflectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.collect.Maps;

/**
 * Created by nick.caballero on 8/22/15.
 */
public class AbstractEndpoint {

    private final Map<String, Method> handlerMap;

    protected final Logger logger = LoggerFactory.getLogger(getClass());
    protected final ObjectMapper objectMapper;

    public AbstractEndpoint(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
        Set<Method> methods = ReflectionUtils.getMethods(getClass(),
                        ReflectionUtils.withAnnotation(Handler.class));
        handlerMap = Maps.newHashMapWithExpectedSize(methods.size());
        methods.forEach(method -> {
            Handler annotation = method.getAnnotation(Handler.class);
            String name = annotation.value();
            if (handlerMap.containsKey(name)) {
                throw new IllegalStateException("Encountered duplicate handler");
            }
            handlerMap.put(name, method);
        });
    }

    @OnWebSocketMessage
    public void onMessage(String text) throws Exception {
        try {
            String[] message = text.split("\\|", 2);
            Method method = handlerMap.get(message[0]);
            Class<?> expectedType = method.getParameterTypes()[0];
            Object object = objectMapper.readValue(message[1], expectedType);
            method.invoke(this, object);
        } catch (Exception e) {
            logger.error("Encountered error while handling message", e);
        }
    }

    @Documented
    @Retention(RetentionPolicy.RUNTIME)
    @Target(value = {ElementType.METHOD})
    public @interface Handler {
        String value();
    }
}
