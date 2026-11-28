package com.crapclient.Modules;

import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.channel.ChannelPipeline;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.network.play.server.S12PacketEntityVelocity;
import net.minecraft.network.play.server.S27PacketExplosion;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.ReflectionHelper;

/**
 * Cancels all knockback. Hooks the connection's netty pipeline, drops velocity
 * packets aimed at us, and zeroes the push in explosion packets (the explosion
 * itself still plays). Re-hooks on every new connection. Singleplayer only.
 */
public class VelocityModule extends Module {
    private final Minecraft mc = Minecraft.getMinecraft();

    private static final String HANDLER_NAME = "crapclient_velocity";
    private static final String[] EXPLOSION_MOTION = {"field_149152_f", "field_149153_g", "field_149159_h"};

    private Channel hookedChannel = null;

    public VelocityModule() {
        super("Velocity", Category.COMBAT);
        setDescription("Cancels knockback from hits and explosions.");
        setSingleplayerOnly(true);
    }

    // Runs regardless of enabled state so the hook is in place before you need it.
    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        NetHandlerPlayClient net = mc.getNetHandler();
        if (net == null || net.getNetworkManager() == null) return;
        Channel channel = net.getNetworkManager().channel();
        if (channel == null || channel == hookedChannel) return;
        hookedChannel = channel;

        ChannelPipeline pipeline = channel.pipeline();
        if (pipeline.get(HANDLER_NAME) != null || pipeline.get("packet_handler") == null) return;
        pipeline.addBefore("packet_handler", HANDLER_NAME, new ChannelInboundHandlerAdapter() {
            @Override
            public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
                if (VelocityModule.this.isEnabled()) {
                    if (msg instanceof S12PacketEntityVelocity) {
                        EntityPlayerSP self = mc.thePlayer; // netty thread: read once
                        if (self != null && ((S12PacketEntityVelocity) msg).getEntityID() == self.getEntityId()) {
                            return; // swallow
                        }
                    } else if (msg instanceof S27PacketExplosion) {
                        for (String field : EXPLOSION_MOTION) {
                            ReflectionHelper.setPrivateValue(S27PacketExplosion.class,
                                    (S27PacketExplosion) msg, 0.0f, field);
                        }
                    }
                }
                super.channelRead(ctx, msg);
            }
        });
    }
}
