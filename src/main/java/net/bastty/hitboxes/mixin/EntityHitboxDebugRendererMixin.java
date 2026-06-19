package net.bastty.hitboxes.mixin;

import net.bastty.hitboxes.BasttyHitboxesClient;
import net.bastty.hitboxes.ColorRgb;
import net.bastty.hitboxes.config.BasttyHitboxesConfig;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.DrawStyle;
import net.minecraft.client.render.debug.EntityHitboxDebugRenderer;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(EntityHitboxDebugRenderer.class)
public abstract class EntityHitboxDebugRendererMixin {

    @Redirect(
            method = "drawHitbox",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/render/DrawStyle;stroked(I)Lnet/minecraft/client/render/DrawStyle;",
                    ordinal = 0
            )
    )
    private DrawStyle bastty$recolourMainHitbox(int originalColor, Entity entity, float tickProgress, boolean inLocalServer) {
        BasttyHitboxesConfig cfg = BasttyHitboxesConfig.INSTANCE;
        if (!cfg.enabled || !cfg.recolourVanillaHitboxes || inLocalServer) {
            return DrawStyle.stroked(originalColor, BasttyHitboxesConfig.safeThickness());
        }

        if (!(entity instanceof AbstractClientPlayerEntity player)) {
            return DrawStyle.stroked(originalColor, BasttyHitboxesConfig.safeThickness());
        }

        ColorRgb color = BasttyHitboxesClient.colourForPlayer(player);
        if (color == null) {
            return DrawStyle.stroked(originalColor, BasttyHitboxesConfig.safeThickness());
        }

        return DrawStyle.stroked(color.toArgb(), BasttyHitboxesConfig.safeThickness());
    }
}
