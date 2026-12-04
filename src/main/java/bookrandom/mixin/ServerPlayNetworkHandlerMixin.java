package bookrandom.mixin;

import bookrandom.BookRandomMod;
import net.minecraft.network.packet.c2s.play.HandSwingC2SPacket;
import net.minecraft.server.network.ServerPlayNetworkHandler;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayNetworkHandler.class)
public abstract class ServerPlayNetworkHandlerMixin {

    @Shadow
    public ServerPlayerEntity player;

    // TAIL, чтобы сработать уже в главном потоке сервера, а не в сетевом
    @Inject(method = "onHandSwing", at = @At("TAIL"))
    private void bookrandom$onHandSwing(HandSwingC2SPacket packet, CallbackInfo ci) {
        BookRandomMod.onLeftClick(this.player);
    }
}
