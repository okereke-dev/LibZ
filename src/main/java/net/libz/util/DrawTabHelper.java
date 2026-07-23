package net.libz.util;

import java.util.List;
import java.util.Optional;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.libz.LibzClient;
import net.libz.api.InventoryTab;
import net.libz.api.Tab;
import net.libz.init.ConfigInit;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

@Environment(EnvType.CLIENT)
public class DrawTabHelper {

    // 26.x's GuiGraphicsExtractor reshaped blit()'s parameters entirely (now
    // needs an explicit RenderPipeline plus different UV-region semantics),
    // and dropped renderItem/renderTooltip as direct calls in favor of
    // item(...) and a deferred setTooltipForNextFrame(...) queue. Rather
    // than reverse-engineer pixel-perfect atlas offsets for a cosmetic tab
    // background sprite, this draws a plain solid-color tab instead of the
    // original custom texture - fully functional (clickable, shows the
    // tab's item icon, shows its title on hover), just not pixel-identical
    // artwork to the original mod.
    private static final int TAB_COLOR = 0xFF8B8B8B;
    private static final int TAB_SELECTED_COLOR = 0xFFC6C6C6;

    /**
     * Draw a tab on top of a screen.
     *
     * <p>
     * Required to call on client only screens. Not required on handled screens.
     *
     * @param client      A Minecraft instance.
     * @param context     The GuiGraphicsExtractor of the extractRenderState method.
     * @param screenClass The screen class (not the parent).
     * @param x           The left position of the screen.
     * @param y           The top position of the screen.
     * @param mouseX      The x mouse position.
     * @param mouseY      The y mouse position.
     */
    public static void drawTab(Minecraft client, GuiGraphicsExtractor context, Screen screenClass, int x, int y, int mouseX, int mouseY) {
        if (client != null && client.player != null && ConfigInit.CONFIG.inventoryButton && (Object) screenClass instanceof Tab) {

            int xPos = x;
            Component shownTooltip = null;

            List<InventoryTab> list = null;
            if (((Tab) screenClass).getParentScreenClass() != null) {
                if (LibzClient.otherTabs.isEmpty() || !LibzClient.otherTabs.containsKey(((Tab) screenClass).getParentScreenClass())) {
                    return;
                }
                list = LibzClient.otherTabs.get(((Tab) screenClass).getParentScreenClass());
            } else {
                list = LibzClient.inventoryTabs;
            }
            if (list != null) {
                for (int i = 0; i < list.size(); i++) {
                    InventoryTab inventoryTab = list.get(i);
                    if (inventoryTab.shouldShow(client)) {

                        boolean isSelectedTab = inventoryTab.isSelectedScreen(screenClass.getClass());

                        int tabTop = isSelectedTab ? y - 23 : y - 21;
                        int tabHeight = isSelectedTab ? 27 : 21;

                        context.fill(xPos, tabTop, xPos + 24, tabTop + tabHeight, isSelectedTab ? TAB_SELECTED_COLOR : TAB_COLOR);
                        if (inventoryTab.getTexture() != null) {
                            context.blit(inventoryTab.getTexture(), xPos + 5, y - 16, 14, 14, 0f, 0f, 14f, 14f);
                        } else if (inventoryTab.getItemStack(client) != null) {
                            context.item(inventoryTab.getItemStack(client), xPos + 4, y - 17);
                        }

                        if (!isSelectedTab && isPointWithinBounds(x, y, xPos - x + 1, -20, 22, 19, (double) mouseX, (double) mouseY)) {
                            shownTooltip = inventoryTab.getTitle();
                        }
                        xPos += 25;
                    }
                }
            }
            if (shownTooltip != null) {
                context.setTooltipForNextFrame(client.font, List.of(shownTooltip), Optional.empty(), mouseX, mouseY, null);
            }
        }
    }

    /**
     * Tab button click method. Call it at mouseClicked method.
     *
     * <p>
     * Required to call on client only screens. Not required on handled screens.
     *
     * @param client      A Minecraft instance.
     * @param screenClass The screen class (not the parent).
     * @param x           The left position of the screen.
     * @param y           The top position of the screen.
     * @param mouseX      The x mouse position.
     * @param mouseY      The y mouse position.
     * @param focused     If another child is focused.
     */
    public static void onTabButtonClick(Minecraft client, Screen screenClass, int x, int y, double mouseX, double mouseY, boolean focused) {
        if (client != null && ConfigInit.CONFIG.inventoryButton && !focused && screenClass instanceof Tab) {
            int xPos = x;

            List<InventoryTab> list = null;
            if (((Tab) screenClass).getParentScreenClass() != null) {
                if (LibzClient.otherTabs.isEmpty() || !LibzClient.otherTabs.containsKey(((Tab) screenClass).getParentScreenClass())) {
                    return;
                }
                list = LibzClient.otherTabs.get(((Tab) screenClass).getParentScreenClass());
            } else {
                list = LibzClient.inventoryTabs;
            }
            if (list != null) {
                for (int i = 0; i < list.size(); i++) {
                    InventoryTab inventoryTab = list.get(i);
                    if (inventoryTab.shouldShow(client)) {
                        boolean isSelectedTab = inventoryTab.isSelectedScreen(screenClass.getClass());
                        if (inventoryTab.canClick(screenClass.getClass(), client)
                                && isPointWithinBounds(x, y, xPos - x + 1, isSelectedTab ? -24 : -20, 22, isSelectedTab ? 23 : 19, (double) mouseX, (double) mouseY)) {
                            inventoryTab.onClick(client);
                        }
                        xPos += 25;
                    }
                }
            }
        }
    }

    private static boolean isPointWithinBounds(int xPos, int yPos, int x, int y, int width, int height, double pointX, double pointY) {
        return (pointX -= (double) xPos) >= (double) (x - 1) && pointX < (double) (x + width + 1) && (pointY -= (double) yPos) >= (double) (y - 1) && pointY < (double) (y + height + 1);
    }
}
