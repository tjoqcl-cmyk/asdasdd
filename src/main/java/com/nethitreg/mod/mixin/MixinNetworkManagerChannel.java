package com.nethitreg.mod.mixin;
import com.nethitreg.mod.*;
import io.netty.channel.*;
import io.netty.handler.proxy.Socks5ProxyHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import java.net.InetSocketAddress;

@Mixin(targets = "net.minecraft.network.NetworkManager$5")
public abstract class MixinNetworkManagerChannel {
    @Inject(method = "initChannel", at = @At("HEAD"))
    private void onInit(Channel ch, CallbackInfo ci) {
        if (RouteManager.qosEnabled) {
            try {
                ch.config().setOption(ChannelOption.IP_TOS, 0x18);
                ch.config().setOption(ChannelOption.TCP_NODELAY, true);
            } catch (Exception ignored) {}
        }
        RelayNode n = RouteManager.active;
        if (n != null && !n.isDirect()) {
            InetSocketAddress addr = new InetSocketAddress(n.host, n.port);
            Socks5ProxyHandler h = (n.user != null && !n.user.isEmpty())
                ? new Socks5ProxyHandler(addr, n.user, n.pass)
                : new Socks5ProxyHandler(addr);
            ch.pipeline().addFirst("nethitreg_socks5", h);
        }
    }
}
