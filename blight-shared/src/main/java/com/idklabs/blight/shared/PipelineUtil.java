package com.idklabs.blight.shared;

import com.google.protobuf.GeneratedMessage;
import com.idklabs.blight.shared.netty.ProtocolBufferChannelHandlerFactory;
import com.idklabs.blight.shared.proto.Infra;
import io.netty.channel.ChannelPipeline;
import io.netty.handler.codec.compression.SnappyFramedDecoder;
import io.netty.handler.codec.compression.SnappyFramedEncoder;
import org.reflections.Reflections;

import java.util.Set;

/**
 * Created by nick.caballero on 8/22/15.
 */
public class PipelineUtil {
    public static final Set<Class<? extends GeneratedMessage>> MESSAGE_TYPES;

    static {
        Reflections reflections = new Reflections(Infra.class.getPackage().getName());
        MESSAGE_TYPES = reflections.getSubTypesOf(GeneratedMessage.class);
    }

    public static void configureProtocolBufferHandler(ChannelPipeline pipeline) throws Exception {
        ProtocolBufferChannelHandlerFactory handlerFactory = new ProtocolBufferChannelHandlerFactory();
        pipeline.addLast(new SnappyFramedDecoder());
        pipeline.addLast(handlerFactory.getDecoder());
        pipeline.addLast(new SnappyFramedEncoder());
        pipeline.addLast(handlerFactory.getEncoder());
    }
}
