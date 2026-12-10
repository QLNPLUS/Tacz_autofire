package com.qyl27.taczautofire.mixin;

import com.qyl27.taczautofire.config.FireIntervalLimits;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.api.item.gun.FireMode;
import com.tacz.guns.resource.pojo.data.gun.GunData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Applies the configured fire interval limiter to TACZ guns.
 *
 * <p>{@code GunData#getShootInterval} is the single place where TACZ turns a gun's RPM into the
 * minimum delay between two shots. The client uses it to predict and gate shooting, and the server
 * uses it to validate incoming shots, so raising the returned value slows the gun down on both sides
 * without touching TACZ's own cooldown bookkeeping.
 */
@Mixin(value = GunData.class, remap = false)
public abstract class GunDataMixin {
    @Inject(method = "getShootInterval", at = @At("RETURN"), cancellable = true, remap = false)
    private void taczAutoFire$applyFireIntervalLimit(
            LivingEntity shooter,
            FireMode fireMode,
            ItemStack gunStack,
            CallbackInfoReturnable<Long> callback
    ) {
        if (gunStack == null || gunStack.isEmpty()) {
            return;
        }
        IGun gun = IGun.getIGunOrNull(gunStack);
        if (gun == null) {
            return;
        }
        ResourceLocation gunId = gun.getGunId(gunStack);
        if (gunId == null) {
            return;
        }

        long natural = callback.getReturnValueJ();
        long limited = FireIntervalLimits.limit(gunId.toString(), natural);
        if (limited != natural) {
            callback.setReturnValue(limited);
        }
    }
}
