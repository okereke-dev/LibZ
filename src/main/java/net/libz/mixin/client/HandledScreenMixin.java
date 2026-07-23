package net.libz.mixin.client;

import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.libz.util.DrawTabHelper;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.Slot;

// Yarn's own field names for these (x/y/focusedSlot) never matched Mojang's
// official ones (leftPos/topPos/hoveredSlot) - migrateMappings translates
// real symbol usages but not @Shadow's implicit name-matching, so these had
// to be renamed by hand even before the 26.2 jump itself.
@Environment(EnvType.CLIENT)
@Mixin(AbstractContainerScreen.class)
public abstract class HandledScreenMixin extends Screen {

    @Shadow
    protected int leftPos;
    @Shadow
    protected int topPos;
    @Shadow
    @Nullable
    protected Slot hoveredSlot;

    public HandledScreenMixin(Component title) {
        super(title);
    }

    // render(GuiGraphics,...) was replaced by extractRenderState(GuiGraphicsExtractor,...)
    // as part of 26.x's extract-then-submit rendering rewrite (same pattern
    // hit porting Nameplate's entity-label rendering).
    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void renderMixin(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta, CallbackInfo info) {
        DrawTabHelper.drawTab(minecraft, context, this, leftPos, topPos, mouseX, mouseY);
    }

    // mouseClicked(double,double,int) -> mouseClicked(MouseButtonEvent, boolean)
    @Inject(method = "mouseClicked", at = @At("HEAD"))
    private void mouseClickedMixin(MouseButtonEvent event, boolean doubleClick, CallbackInfoReturnable<Boolean> info) {
        DrawTabHelper.onTabButtonClick(minecraft, this, this.leftPos, this.topPos, event.x(), event.y(), this.hoveredSlot != null);
    }
}
