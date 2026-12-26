package com.franco.mod;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.Items;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ComputeFovModifierEvent;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = FrancoMod.ID, value = Dist.CLIENT)
public class Mira {
    static boolean apuntando() {
        Minecraft mc = Minecraft.getInstance();
        return mc.player != null && mc.options.getCameraType().isFirstPerson()
                && mc.player.isUsingItem() && mc.player.getUseItem().is(Items.BOW);
    }

    @SubscribeEvent
    public static void zoom(ComputeFovModifierEvent e) {
        if (apuntando()) e.setNewFovModifier(0.2F); // mas bajo = mas zoom
    }

    @SubscribeEvent
    public static void sinMano(RenderHandEvent e) {
        if (apuntando()) e.setCanceled(true);
    }

    @SubscribeEvent
    public static void mira(RenderGuiOverlayEvent.Pre e) {
        if (!apuntando() || !e.getOverlay().id().equals(VanillaGuiOverlay.CROSSHAIR.id())) return;
        e.setCanceled(true);
        GuiGraphics g = e.getGuiGraphics();
        int w = g.guiWidth(), h = g.guiHeight();
        int cx = w / 2, cy = h / 2, r = h * 45 / 100;
        int negro = 0xFF000000;

        // Todo negro menos el circulo del lente
        for (int y = 0; y < h; y++) {
            int dy = y - cy;
            if (Math.abs(dy) >= r) {
                g.fill(0, y, w, y + 1, negro);
            } else {
                int dx = (int) Math.sqrt(r * r - dy * dy);
                g.fill(0, y, cx - dx, y + 1, negro);
                g.fill(cx + dx, y, w, y + 1, negro);
            }
        }
        // Cruz, marcas y punto rojo
        g.fill(cx - r, cy, cx + r, cy + 1, negro);
        g.fill(cx, cy - r, cx + 1, cy + r, negro);
        for (int i = 1; i <= 4; i++) {
            int paso = i * r / 6;
            g.fill(cx - 3, cy + paso, cx + 4, cy + paso + 1, negro);
            g.fill(cx + paso, cy - 3, cx + paso + 1, cy + 4, negro);
            g.fill(cx - paso, cy - 3, cx - paso + 1, cy + 4, negro);
        }
        g.fill(cx - 1, cy - 1, cx + 2, cy + 2, 0xFFFF2020);
    }
}
