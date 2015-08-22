package com.idklabs.blight.shared;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.apache.commons.io.IOUtils;
import org.reflections.Reflections;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.xerial.snappy.SnappyInputStream;
import org.xerial.snappy.SnappyOutputStream;

import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import com.google.common.collect.Maps;
import com.google.protobuf.GeneratedMessage;
import com.google.protobuf.MessageLite;
import com.google.protobuf.MessageLiteOrBuilder;
import com.idklabs.blight.shared.proto.Led;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufInputStream;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToMessageDecoder;
import io.netty.handler.codec.MessageToMessageEncoder;

/**
 * Created by nick.caballero on 8/20/15.
 */
public class ProtocolBufferChannelHandlerFactory {

    public static final char TYPE_DELIMITER = '_';
    private final BiMap<Class<?>, Integer> typeMap;

    public ProtocolBufferChannelHandlerFactory() {
        this(Led.class.getPackage().getName());
    }

    public ProtocolBufferChannelHandlerFactory(String packageToScan) {
        Reflections reflections = new Reflections(packageToScan);
        Set<Class<? extends GeneratedMessage>> messageTypes =
                        reflections.getSubTypesOf(GeneratedMessage.class);
        typeMap = HashBiMap.create(messageTypes.size());
        for (Class<? extends GeneratedMessage> type : messageTypes) {
            typeMap.put(type, type.getName().hashCode());
        }
    }

    public Encoder getEncoder() throws Exception {
        return new Encoder(typeMap);
    }

    public Decoder getDecoder() throws Exception {
        return new Decoder(typeMap.inverse());
    }

    private static class Encoder extends MessageToMessageEncoder<MessageLiteOrBuilder> {

        private final Map<Class<?>, Integer> typeMap;

        public Encoder(Map<Class<?>, Integer> typeMap) {
            this.typeMap = typeMap;
        }

        @Override
        protected void encode(ChannelHandlerContext ctx, MessageLiteOrBuilder msg, List<Object> out)
                        throws Exception {
            ByteArrayOutputStream stream = new ByteArrayOutputStream();
            SnappyOutputStream snappyStream = new SnappyOutputStream(stream);

            int typeKey = typeMap.get(msg.getClass());
            IOUtils.write(String.valueOf(typeKey), snappyStream);
            snappyStream.write(TYPE_DELIMITER);
            ((MessageLite) msg).writeTo(snappyStream);

            IOUtils.closeQuietly(snappyStream);
            out.add(Unpooled.wrappedBuffer(stream.toByteArray()));
        }
    }

    private static class Decoder extends MessageToMessageDecoder<ByteBuf> {

        private static final Logger LOGGER = LoggerFactory.getLogger(Decoder.class);

        private final Map<Integer, Method> methodMap;
        private final int typeKeySize;

        public Decoder(Map<Integer, Class<?>> typeMap) throws Exception {
            int largestKeySize = 0;
            methodMap = Maps.newHashMapWithExpectedSize(typeMap.size());
            for (Map.Entry<Integer, Class<?>> entry : typeMap.entrySet()) {
                Method method = entry.getValue().getMethod("parseFrom", InputStream.class);
                methodMap.put(entry.getKey(), method);

                int keyLength = entry.getKey().toString().length();
                if (largestKeySize < keyLength) {
                    largestKeySize = keyLength;
                }
            }
            typeKeySize = largestKeySize + 1;
        }

        @Override
        protected void decode(ChannelHandlerContext ctx, ByteBuf msg, List<Object> out)
                        throws Exception {
            InputStream inputStream = new ByteBufInputStream(msg);
            try {
                Object object = decode(inputStream);
                out.add(object);
            } catch (Exception e) {
                LOGGER.warn("Encountered decoding error. {}", e.getMessage());
                out.add(new Object());
            }
        }

        private Object decode(InputStream inputStream) throws Exception {
            InputStream stream = new SnappyInputStream(inputStream);
            int typeKey = readTypeKey(stream);
            Method type = methodMap.get(typeKey);
            Object object = type.invoke(null, stream);
            IOUtils.closeQuietly(stream);
            return object;
        }

        private int readTypeKey(InputStream stream) throws IOException {
            int b, read = 0;
            char[] buff = new char[typeKeySize];
            while ((b = stream.read()) != '_') {
                buff[read++] = (char) b;
            }
            return Integer.parseInt(new String(buff, 0, read));
        }
    }
}
