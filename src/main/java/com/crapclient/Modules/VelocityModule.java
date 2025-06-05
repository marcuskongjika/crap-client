package com.crapclient.Modules;

import io.netty.channel.Channel;
import io.netty.channel.ChannelDuplexHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelPipeline;
import io.netty.channel.ChannelPromise;
import net.minecraft.client.Minecraft;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.play.server.S12PacketEntityVelocity;
import net.minecraft.network.play.server.S27PacketExplosion;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;


public class VelocityModule extends Module {
    private final Minecraft mc = Minecraft.getMinecraft();

    private static final String HANDLER_NAME = "velocity_cancel_handler";

    private boolean injected = false;

    public VelocityModule() {
        super("Velocity");
        // If you want a default bind, do it here, e.g.:
        // setKeyBind(org.lwjgl.input.Keyboard.KEY_V);
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (mc.getNetHandler() == null) return;

        // Try to inject once (when first connected)
        if (!injected) {
            injectHandler();
            injected = true;
        }
    }


    private void injectHandler() {
        NetworkManager manager = mc.getNetHandler().getNetworkManager();
        if (manager == null) return;
        Channel channel = manager.channel();
        if (channel == null) return;

        ChannelPipeline pipeline = channel.pipeline();
        if (pipeline.get(HANDLER_NAME) != null) return;

        pipeline.addBefore("packet_handler", HANDLER_NAME, new ChannelDuplexHandler() {
            @Override
            public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
                // If our module is not enabled, just forward everything:
                if (!VelocityModule.this.isEnabled()) {
                    super.channelRead(ctx, msg);
                    return;
                }

                if (msg instanceof S12PacketEntityVelocity) {
                    S12PacketEntityVelocity vel = (S12PacketEntityVelocity) msg;
                    if (vel.getEntityID() == mc.thePlayer.getEntityId()) {
                        return;
                    }
                }
                else if (msg instanceof S27PacketExplosion) {
                    return;
                }

                super.channelRead(ctx, msg);
            }

            @Override
            public void write(ChannelHandlerContext ctx, Object msg, ChannelPromise promise) throws Exception {
                super.write(ctx, msg, promise);
            }
        });
    }
}
