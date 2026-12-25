
package ru.funnyvisuals.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.EntityHitResult;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

@EventBusSubscriber(modid = "funnyvisuals", value = Dist.CLIENT)
public final class VisualClientEvents {
    private static double previousGamma = -1.0;
    private static int particleCounter;

    private VisualClientEvents() {}

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();

        if (mc.player == null || mc.level == null) {
            restoreGamma(mc);
            return;
        }

        if (VisualSettings.enabled(VisualModule.FULLBRIGHT)) {
            if (previousGamma < 0) {
                previousGamma = mc.options.gamma().get();
            }
            mc.options.gamma().set(1.0);
        } else {
            restoreGamma(mc);
        }

        particleCounter++;

        if (particleCounter % 3 == 0
                && VisualSettings.enabled(VisualModule.TRAILS)) {
            mc.level.addParticle(
                    ParticleTypes.END_ROD,
                    mc.player.getX(),
                    mc.player.getY() + 0.08,
                    mc.player.getZ(),
                    0.0, 0.015, 0.0
            );
        }

        if (particleCounter % 8 == 0
                && VisualSettings.enabled(VisualModule.WORLD_PARTICLES)) {
            double angle = mc.player.getRandom().nextDouble() * Math.PI * 2.0;
            double radius = 0.8 + mc.player.getRandom().nextDouble() * 1.2;
            double x = mc.player.getX() + Math.cos(angle) * radius;
            double z = mc.player.getZ() + Math.sin(angle) * radius;

            mc.level.addParticle(
                    ParticleTypes.HAPPY_VILLAGER,
                    x,
                    mc.player.getY() + 0.5
                            + mc.player.getRandom().nextDouble(),
                    z,
                    0.0, 0.025, 0.0
            );
        }
    }

    private static void restoreGamma(Minecraft mc) {
        if (previousGamma >= 0) {
            mc.options.gamma().set(previousGamma);
            previousGamma = -1.0;
        }
    }

    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();

        if (mc.player == null || mc.level == null || mc.options.hideGui) {
            return;
        }

        GuiGraphics g = event.getGuiGraphics();
        int y = 8;

        if (VisualSettings.enabled(VisualModule.FPS)) {
            draw(g, mc, "FPS: " + mc.getFps(), 8, y, 0xFFFFFF);
            y += 12;
        }

        if (VisualSettings.enabled(VisualModule.COORDS)) {
            draw(
                    g, mc,
                    String.format(
                            "XYZ: %.1f / %.1f / %.1f",
                            mc.player.getX(),
                            mc.player.getY(),
                            mc.player.getZ()
                    ),
                    8, y, 0xDDEEFF
            );
            y += 12;
        }

        if (VisualSettings.enabled(VisualModule.COOLDOWNS)) {
            float cooldown = mc.player.getAttackStrengthScale(0.0F);
            int width = 82;
            int x = 8;
            int barY = y + 2;

            g.fill(x, barY, x + width, barY + 6, 0xA0000000);
            g.fill(
                    x, barY,
                    x + Math.round(width * cooldown),
                    barY + 6,
                    0xFF55DDAA
            );

            draw(
                    g, mc,
                    "Атака " + Math.round(cooldown * 100) + "%",
                    x + width + 5, y, 0xFFFFFF
            );
            y += 13;
        }

        if (VisualSettings.enabled(VisualModule.ARMOR_HUD)) {
            int x = 8;

            EquipmentSlot[] armorSlots = {
                    EquipmentSlot.HEAD,
                    EquipmentSlot.CHEST,
                    EquipmentSlot.LEGS,
                    EquipmentSlot.FEET
            };

            for (EquipmentSlot slot : armorSlots) {
                ItemStack stack = mc.player.getItemBySlot(slot);

                if (!stack.isEmpty()) {
                    g.renderItem(stack, x, y);
                    g.renderItemDecorations(mc.font, stack, x, y);
                }

                x += 20;
            }

            y += 20;
        }

        if (VisualSettings.enabled(VisualModule.TARGET_INFO)
                && mc.hitResult instanceof EntityHitResult hit) {
            Entity target = hit.getEntity();

            draw(
                    g, mc,
                    "Цель: " + target.getName().getString(),
                    8, y, 0xFFFFAA55
            );
            y += 12;
        }

        if (VisualSettings.enabled(VisualModule.BINDS)) {
            int x = g.guiWidth() - 112;
            int bindY = 8;

            for (VisualModule module : VisualModule.values()) {
                if (module.implemented()
                        && module != VisualModule.BINDS
                        && VisualSettings.enabled(module)) {

                    String text = module.title();
                    int w = mc.font.width(text);

                    g.fill(
                            x - 4, bindY - 2,
                            x + w + 4, bindY + 10,
                            0x90000000
                    );

                    draw(g, mc, text, x, bindY, 0xFFB7F7D8);
                    bindY += 14;
                }
            }
        }

        if (VisualSettings.enabled(VisualModule.DAMAGE_TINT)
                && mc.player.hurtTime > 0) {
            int alpha = Math.min(75, mc.player.hurtTime * 5);

            g.fill(
                    0, 0,
                    g.guiWidth(), g.guiHeight(),
                    (alpha << 24) | 0x00FF2020
            );
        }
    }

    private static void draw(
            GuiGraphics g,
            Minecraft mc,
            String text,
            int x,
            int y,
            int color
    ) {
        g.drawString(mc.font, text, x, y, color, true);
    }
}
