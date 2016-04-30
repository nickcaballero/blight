package com.idklabs.blight.master.websocket;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.collect.Maps;
import org.eclipse.jetty.websocket.api.Session;
import org.eclipse.jetty.websocket.api.annotations.OnWebSocketMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.Method;
import java.lang.reflect.Type;
import java.util.Map;
import java.util.Set;

import static org.reflections.ReflectionUtils.getMethods;
import static org.reflections.ReflectionUtils.withAnnotation;

/**
 * Created by nick.caballero on 8/22/15.
 */
public class AbstractEndpoint {

    private final Map<String, Method> handlerMap;

    protected final Logger logger = LoggerFactory.getLogger(getClass());
    protected final ObjectMapper objectMapper;

    private Session session;

    @SuppressWarnings("unchecked")
    public AbstractEndpoint(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
        Set<Method> methods = getMethods(getClass(), withAnnotation(Handler.class));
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

    protected void setSession(Session session) {
        this.session = session;
    }

    protected Session getSession() {
        return session;
    }

    protected void sendMessage(Object object) throws IOException {
        String message = objectMapper.writeValueAsString(object);
        session.getRemote().sendString(message);
    }

    @OnWebSocketMessage
    public void onMessage(String text) throws Exception {
        try {
            String[] message = text.split("\\|", 2);
            Method method = handlerMap.get(message[0]);
            Type[] parameterTypes = method.getGenericParameterTypes();
            if (parameterTypes.length > 0) {
                Type expectedType = parameterTypes[0];
                Object incoming = objectMapper.readValue(message[1], asTypeReference(expectedType));

                Object outgoing = method.invoke(this, incoming);
                if (isRpcMethod(method)) {
                    Rpc<?> rpc = (Rpc<?>) outgoing;
                    rpc.setId(((Rpc) incoming).getId());

                    sendMessage(outgoing);
                }
            } else {
                method.invoke(this);
            }
        } catch (Exception e) {
            logger.error("Encountered error while handling message", e);
        }
    }

    private boolean isRpcMethod(Method method) {
        return Rpc.class.isAssignableFrom(method.getParameterTypes()[0]);
    }

    private TypeReference asTypeReference(final Type expectedType) {
        return new TypeReference<Object>() {
            @Override
            public Type getType() {
                return expectedType;
            }
        };
    }

    @Documented
    @Retention(RetentionPolicy.RUNTIME)
    @Target(value = {ElementType.METHOD})
    public @interface Handler {
        String value();
    }
}
