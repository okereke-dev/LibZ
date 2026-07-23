package net.libz.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.libz.api.Tab;
import net.libz.util.DrawTabHelper;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.InventoryMenu;

// InventoryScreen overrides extractRenderState itself (it draws the player
// model preview on top of whatever the base AbstractContainerScreen drew),
// so it needs its own explicit hook here for correct draw order - the
// generic HandledScreenMixin's injection into AbstractContainerScreen's own
// extractRenderState isn't enough on its own for this specific screen.
//
// InventoryScreen's real (and only) public constructor now takes a single
// Player and builds its own CraftingRecipeBookComponent internally - this
// stub constructor only needs to type-check against the real superclass
// constructor it's declared to extend (Mixin discards this constructor body
// at merge time; it's never actually invoked).
@Environment(EnvType.CLIENT)
@Mixin(InventoryScreen.class)
public abstract class InventoryScreenMixin extends AbstractRecipeBookScreen<InventoryMenu> implements Tab {

    public InventoryScreenMixin(InventoryMenu screenHandler, RecipeBookComponent<?> recipeBookComponent, Inventory playerInventory, Component text) {
        super(screenHandler, recipeBookComponent, playerInventory, text);
    }

    @Inject(method = "mouseClicked", at = @At("HEAD"))
    private void mouseClickedMixin(MouseButtonEvent event, boolean doubleClick, CallbackInfoReturnable<Boolean> info) {
        DrawTabHelper.onTabButtonClick(minecraft, this, this.leftPos, this.topPos, event.x(), event.y(), this.hoveredSlot != null);
    }

    @Inject(method = "extractRenderState", at = @At("TAIL"))
    protected void drawBackgroundMixin(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta, CallbackInfo info) {
        DrawTabHelper.drawTab(minecraft, context, this, leftPos, topPos, mouseX, mouseY);
    }
}
