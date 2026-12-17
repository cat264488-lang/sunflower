package com.example.examplemod.client;

import com.example.examplemod.fermebos;
import com.example.examplemod.item.FieldScytheItem;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.LerpingBossEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.CustomizeGuiOverlayEvent;
import net.neoforged.neoforge.event.TickEvent;

/** Клієнтські події (шина Forge): клавіша Shift+R та власна смуга здоров'я боса. */
@Mod.EventBusSubscriber(modid = fermebos.MODID, value = Dist.CLIENT)
public class ClientForgeEvents {
    private static final String BOSS_NAME_KEY = "entity.fermebos.field_guardian";

    private static ResourceLocation tex(String name) {
        return new ResourceLocation(fermebos.MODID, "textures/gui/" + name + ".png");
    }

    private static final ResourceLocation BG_1 = tex("boss_bar_bg_p1");
    private static final ResourceLocation BG_2 = tex("boss_bar_bg_p2");
    private static final ResourceLocation FILL_1 = tex("boss_bar_fill_p1");
    private static final ResourceLocation FILL_2 = tex("boss_bar_fill_p2");
    private static final ResourceLocation FACE_1 = tex("boss_face_p1");
    private static final ResourceLocation FACE_2 = tex("boss_face_p2");

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || ClientModEvents.TOGGLE_SCYTHE == null) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        while (ClientModEvents.TOGGLE_SCYTHE.consumeClick()) {
            if (mc.player != null && mc.player.connection != null
                    && (mc.player.getMainHandItem().getItem() instanceof FieldScytheItem
                    || mc.player.getOffhandItem().getItem() instanceof FieldScytheItem)) {
                mc.player.connection.sendCommand("fermebos toggle_scythe");
            }
        }
    }

    /**
     * Замінює ванільну смугу боса на власну:
     *  - фаза 1: оформлення з пшениці, обличчя боса;
     *  - фаза 2 (здоров'я <= 50%): оформлення з отруйної пшениці й змінене обличчя.
     * Смуга показує реальне здоров'я (HP/200), тож після переходу вона не наповнюється знову,
     * а продовжує спадати від 50% до 0%.
     */
    @SubscribeEvent
    public static void onBossBar(CustomizeGuiOverlayEvent.BossEventProgress event) {
        LerpingBossEvent boss = event.getBossEvent();
        if (!(boss.getName().getContents() instanceof TranslatableContents contents)
                || !BOSS_NAME_KEY.equals(contents.getKey())) {
            return;
        }
        event.setCanceled(true);

        GuiGraphics g = event.getGuiGraphics();
        Minecraft mc = Minecraft.getInstance();
        int x = event.getX();
        int y = event.getY();
        float progress = Math.max(0.0F, Math.min(1.0F, boss.getProgress()));
        boolean phase2 = progress <= 0.5001F;

        // назва
        g.drawCenteredString(mc.font, Component.translatable(BOSS_NAME_KEY), x + 91, y,
                phase2 ? 0xFF8DE05A : 0xFFE9B84A);
        int barY = y + 11;
        // обличчя боса ліворуч від смуги
        g.blit(phase2 ? FACE_2 : FACE_1, x - 28, y + 1, 0, 0, 24, 24, 24, 24);
        // рамка та заповнення
        g.blit(phase2 ? BG_2 : BG_1, x, barY, 0, 0, 182, 14, 182, 14);
        int w = (int) (176.0F * progress);
        if (w > 0) {
            g.blit(phase2 ? FILL_2 : FILL_1, x + 3, barY + 3, 0, 0, w, 8, 176, 8);
        }
        // позначка 50% - межа фаз
        g.fill(x + 3 + 88, barY + 2, x + 3 + 89, barY + 12, 0xAA000000);

        event.setIncrement(36);
    }
}
