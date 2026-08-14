package io.github.diskria.multilineactionbar.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.*;
import net.minecraft.client.gui.components.MultiLineLabel;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ARGB;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Hud.class)
public abstract class HudMixin {

    @Unique
    private MultiLineLabel overlayMessageText;

    @Shadow
    @Final
    private Minecraft minecraft;

    @Shadow
    public abstract Font getFont();

    @Inject(
        method = "setOverlayMessage",
        at = @At(value = "HEAD")
    )
    private void setOverlayMessageInject(Component string, boolean animate, CallbackInfo ci) {
        overlayMessageText = MultiLineLabel.create(getFont(), string, minecraft.getWindow().getGuiScaledWidth() - 50);
    }

    @WrapOperation(
        method = "extractOverlayMessage",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;textWithBackdrop(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;IIII)V",
            ordinal = 0
        )
    )
    private void showMultiLineOverlayIfNeeded(
        GuiGraphicsExtractor extractor, Font font, Component str, int textX, int textY, int textWidth, int textColor, Operation<Void> original
    ) {
        int linesCount = overlayMessageText.getLineCount();
        if (linesCount > 1) {
            if (linesCount % 2 == 1) {
                linesCount--;
            }
            textY -= (linesCount * font.lineHeight) / 2;
            float opacity = ARGB.alpha(textColor) / 255.0F;
            ActiveTextCollector collector = extractor.textRenderer();
            ActiveTextCollector.Parameters oldParams = collector.defaultParameters();
            collector.defaultParameters(oldParams.withOpacity(opacity));
            overlayMessageText.visitLines(TextAlignment.CENTER, 0, textY, font.lineHeight, collector);
            collector.defaultParameters(oldParams);
        } else {
            original.call(extractor, font, str, textX, textY, textWidth, textColor);
        }
    }
}
