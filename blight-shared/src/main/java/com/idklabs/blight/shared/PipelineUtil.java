package com.idklabs.blight.shared;

import java.util.Set;

import org.reflections.Reflections;

import com.google.protobuf.GeneratedMessage;
import com.idklabs.blight.shared.proto.Infra;
import io.netty.channel.ChannelPipeline;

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
        pipeline.addLast(handlerFactory.getDecoder());
        pipeline.addLast(handlerFactory.getEncoder());
    }
}
