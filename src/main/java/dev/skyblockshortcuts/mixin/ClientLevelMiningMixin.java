package dev.skyblockshortcuts.mixin;

import dev.skyblockshortcuts.hud.ExtraHud;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientLevel.class)
public abstract class ClientLevelMiningMixin {
    @Inject(method = "setServerVerifiedBlockState", at = @At("HEAD"))
    private void skyblockshortcuts$observeServerBlock(BlockPos pos, BlockState state, int flags, CallbackInfo ci) {
        ExtraHud.observeServerBlock(pos, state);
    }
}
