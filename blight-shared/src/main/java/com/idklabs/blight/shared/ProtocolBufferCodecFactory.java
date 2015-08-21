package com.idklabs.blight.shared;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.Set;

import org.apache.commons.io.IOUtils;
import org.apache.mina.core.buffer.IoBuffer;
import org.apache.mina.core.session.IoSession;
import org.apache.mina.filter.codec.ProtocolCodecFactory;
import org.apache.mina.filter.codec.ProtocolDecoder;
import org.apache.mina.filter.codec.ProtocolDecoderAdapter;
import org.apache.mina.filter.codec.ProtocolDecoderOutput;
import org.apache.mina.filter.codec.ProtocolEncoder;
import org.apache.mina.filter.codec.ProtocolEncoderAdapter;
import org.apache.mina.filter.codec.ProtocolEncoderOutput;
import org.reflections.Reflections;

import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import com.google.common.collect.Maps;
import com.google.protobuf.GeneratedMessage;
import com.google.protobuf.MessageLite;
import com.idklabs.blight.shared.proto.Led;
import org.xerial.snappy.SnappyInputStream;
import org.xerial.snappy.SnappyOutputStream;

/**
 * Created by nick.caballero on 8/20/15.
 */
public class ProtocolBufferCodecFactory implements ProtocolCodecFactory {

    public static final char TYPE_DELIMITER = '_';
    private final BiMap<Class<?>, Integer> typeMap;

    public ProtocolBufferCodecFactory() {
        this(Led.class.getPackage().getName());
    }

    public ProtocolBufferCodecFactory(String packageToScan) {
        Reflections reflections = new Reflections(packageToScan);
        Set<Class<? extends GeneratedMessage>> messageTypes =
                        reflections.getSubTypesOf(GeneratedMessage.class);
        typeMap = HashBiMap.create(messageTypes.size());
        for (Class<? extends GeneratedMessage> type : messageTypes) {
            typeMap.put(type, type.getName().hashCode());
        }
    }

    @Override
    public ProtocolEncoder getEncoder(IoSession session) throws Exception {
        return new Encoder(typeMap);
    }

    @Override
    public ProtocolDecoder getDecoder(IoSession session) throws Exception {
        return new Decoder(typeMap.inverse());
    }

    private static class Encoder extends ProtocolEncoderAdapter {

        private final Map<Class<?>, Integer> typeMap;

        public Encoder(Map<Class<?>, Integer> typeMap) {
            this.typeMap = typeMap;
        }

        @Override
        public void encode(IoSession session, Object message, ProtocolEncoderOutput out)
                        throws Exception {
            if (message instanceof GeneratedMessage) {
                ByteArrayOutputStream stream = new ByteArrayOutputStream();
                SnappyOutputStream snappyStream = new SnappyOutputStream(stream);

                int typeKey = typeMap.get(message.getClass());
                IOUtils.write(String.valueOf(typeKey), snappyStream);
                snappyStream.write(TYPE_DELIMITER);
                ((MessageLite) message).writeTo(snappyStream);

                IOUtils.closeQuietly(snappyStream);
                out.write(IoBuffer.wrap(stream.toByteArray()));
            } else {
                throw new IllegalArgumentException("Not a Protocol Message");
            }
        }
    }

    private static class Decoder extends ProtocolDecoderAdapter {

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
        public void decode(IoSession session, IoBuffer in, ProtocolDecoderOutput out)
                        throws Exception {
            InputStream stream = new SnappyInputStream(in.asInputStream());
            int typeKey = readTypeKey(stream);
            Method type = methodMap.get(typeKey);
            Object object = type.invoke(null, stream);
            out.write(object);
            IOUtils.closeQuietly(stream);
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
