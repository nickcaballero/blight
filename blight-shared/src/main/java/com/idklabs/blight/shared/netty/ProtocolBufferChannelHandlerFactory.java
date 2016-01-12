package com.idklabs.blight.shared.netty;

import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import com.google.common.collect.Maps;
import com.google.common.hash.HashCode;
import com.google.common.hash.HashFunction;
import com.google.common.hash.Hashing;
import com.google.protobuf.GeneratedMessage;
import com.google.protobuf.MessageLite;
import com.google.protobuf.MessageLiteOrBuilder;
import com.idklabs.blight.shared.proto.Led;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufInputStream;
import io.netty.buffer.ByteBufOutputStream;
import io.netty.buffer.PooledByteBufAllocator;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToMessageDecoder;
import io.netty.handler.codec.MessageToMessageEncoder;
import org.apache.commons.io.IOUtils;
import org.reflections.Reflections;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Method;
import java.nio.charset.Charset;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Created by nick.caballero on 8/20/15.
 */
public class ProtocolBufferChannelHandlerFactory {

    public static final char TYPE_DELIMITER = '_';
    private final BiMap<Class<?>, String> typeMap;

    public ProtocolBufferChannelHandlerFactory() {
        this(Led.class.getPackage().getName());
    }

    public ProtocolBufferChannelHandlerFactory(String packageToScan) {
        Reflections reflections = new Reflections(packageToScan);
        Set<Class<? extends GeneratedMessage>> messageTypes =
                reflections.getSubTypesOf(GeneratedMessage.class);
        typeMap = HashBiMap.create(messageTypes.size());
        HashFunction hashFunction = Hashing.murmur3_32();
        for (Class<? extends GeneratedMessage> type : messageTypes) {
            HashCode hashCode = hashFunction.hashString(type.getName(), Charset.forName("UTF-8"));
            typeMap.put(type, Integer.toString(hashCode.asInt()));
        }
    }

    public Encoder getEncoder() throws Exception {
        return new Encoder(typeMap);
    }

    public Decoder getDecoder() throws Exception {
        return new Decoder(typeMap.inverse());
    }

    private static class Encoder extends MessageToMessageEncoder<MessageLiteOrBuilder> {

        private final BiMap<Class<?>, String> typeMap;

        public Encoder(BiMap<Class<?>, String> typeMap) {
            this.typeMap = typeMap;
        }

        @Override
        protected void encode(ChannelHandlerContext ctx, MessageLiteOrBuilder msg, List<Object> out)
                throws Exception {
            String type = typeMap.get(msg.getClass());
            int size = ((MessageLite) msg).getSerializedSize() + type.length() + 1;

            ByteBuf buffer = PooledByteBufAllocator.DEFAULT.buffer(size);
            ByteBufOutputStream stream = new ByteBufOutputStream(buffer);
            IOUtils.write(type, stream);
            stream.write(TYPE_DELIMITER);
            ((MessageLite) msg).writeTo(stream);
            IOUtils.closeQuietly(stream);

            out.add(buffer);
        }
    }

    private static class Decoder extends MessageToMessageDecoder<ByteBuf> {

        private static final Logger LOGGER = LoggerFactory.getLogger(Decoder.class);

        private final Map<String, Method> methodMap;
        private final int typeKeySize;

        public Decoder(BiMap<String, Class<?>> typeMap) throws Exception {
            int largestKeySize = 0;
            methodMap = Maps.newHashMapWithExpectedSize(typeMap.size());
            for (Map.Entry<String, Class<?>> entry : typeMap.entrySet()) {
                Method method = entry.getValue().getMethod("parseFrom", InputStream.class);
                methodMap.put(entry.getKey(), method);

                int keyLength = entry.getKey().length();
                if (largestKeySize < keyLength) {
                    largestKeySize = keyLength;
                }
            }
            typeKeySize = largestKeySize + 1;
        }

        @Override
        protected void decode(ChannelHandlerContext ctx, ByteBuf msg, List<Object> out)
                throws Exception {
            msg.markReaderIndex();
            InputStream inputStream = new ByteBufInputStream(msg);
            try {
                Object object = decode(inputStream);
                out.add(object);
            } catch (Exception e) {
                msg.resetReaderIndex();
                String s = IOUtils.toString(new ByteBufInputStream(msg));

                LOGGER.warn("Encountered decoding error. {}\n {}", e.getMessage(), s);
                out.add(new Object());
            }
        }

        private Object decode(InputStream stream) throws Exception {
            String typeKey = readTypeKey(stream);
            Method type = methodMap.get(typeKey);
            return type.invoke(null, stream);
        }

        private String readTypeKey(InputStream stream) throws IOException {
            int b, read = 0;
            char[] buff = new char[typeKeySize];
            while ((b = stream.read()) != '_') {
                buff[read++] = (char) b;
            }
            return new String(buff, 0, read);
        }
    }
}
