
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

    private static int particleCounter;

    private VisualClientEvents() {}

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();

        if (mc.player == null || mc.level == null) {
            return;
        }

        particleCounter++;

        // Следы игрока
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

        // Частицы вокруг игрока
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

    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();

        if (mc.player == null || mc.level == null || mc.options.hideGui) {
            return;
        }

        GuiGraphics g = event.getGuiGraphics();

        // FPS
        if (VisualSettings.enabled(VisualModule.FPS)) {
            drawHudText(
                    g,
                    HudLayout.Element.FPS,
                    "FPS: " + mc.getFps(),
                    0xFFFFFF
            );
        }

        // Координаты
        if (VisualSettings.enabled(VisualModule.COORDS)) {
            String coordinates = String.format(
                    java.util.Locale.ROOT,
                    "XYZ: %.1f / %.1f / %.1f",
                    mc.player.getX(),
                    mc.player.getY(),
                    mc.player.getZ()
            );

            drawHudText(
                    g,
                    HudLayout.Element.COORDS,
                    coordinates,
                    0xDDEEFF
            );
        }

        // Waypoints: выбранная метка, расстояние и направление
        if (VisualSettings.enabled(VisualModule.WAYPOINTS)) {
            WaypointManager.Waypoint waypoint = WaypointManager.selected();
            if (waypoint != null) {
                double distance = WaypointManager.distanceTo(waypoint);
                String waypointText = distance < 0
                        ? waypoint.name() + " · другой мир"
                        : waypoint.name() + " · " + Math.round(distance)
                                + " блоков " + WaypointManager.directionTo(waypoint);
                drawHudText(g, HudLayout.Element.WAYPOINTS, waypointText, 0xFFB7F7D8);
            }
        }

        // Перезарядка атаки
        if (VisualSettings.enabled(VisualModule.COOLDOWNS)) {
            float cooldown = mc.player.getAttackStrengthScale(0.0F);

            int x = HudLayout.getX(
                    HudLayout.Element.COOLDOWNS,
                    g.guiWidth()
            );

            int y = HudLayout.getY(HudLayout.Element.COOLDOWNS);
            float scale = HudLayout.getScale(HudLayout.Element.COOLDOWNS);

            g.pose().pushMatrix();
            g.pose().translate((float) x, (float) y);
            g.pose().scale(scale, scale);

            int width = 82;

            g.fill(0, 2, width, 8, 0xA0000000);
            g.fill(
                    0,
                    2,
                    Math.round(width * cooldown),
                    8,
                    0xFF55DDAA
            );

            draw(
                    g,
                    mc,
                    "Атака " + Math.round(cooldown * 100) + "%",
                    width + 5,
                    0,
                    0xFFFFFF
            );

            g.pose().popMatrix();
        }

        // Armor HUD
        if (VisualSettings.enabled(VisualModule.ARMOR_HUD)) {
            int x = HudLayout.getX(
                    HudLayout.Element.ARMOR,
                    g.guiWidth()
            );

            int y = HudLayout.getY(HudLayout.Element.ARMOR);
            float scale = HudLayout.getScale(HudLayout.Element.ARMOR);

            EquipmentSlot[] armorSlots = {
                    EquipmentSlot.HEAD,
                    EquipmentSlot.CHEST,
                    EquipmentSlot.LEGS,
                    EquipmentSlot.FEET
            };

            g.pose().pushMatrix();
            g.pose().translate((float) x, (float) y);
            g.pose().scale(scale, scale);

            int itemX = 0;

            for (EquipmentSlot slot : armorSlots) {
                ItemStack stack = mc.player.getItemBySlot(slot);

                if (!stack.isEmpty()) {
                    g.renderItem(stack, itemX, 0);
                    g.renderItemDecorations(
                            mc.font,
                            stack,
                            itemX,
                            0
                    );
                }

                itemX += 20;
            }

            g.pose().popMatrix();
        }

        // Информация о цели
        if (VisualSettings.enabled(VisualModule.TARGET_INFO)
                && mc.hitResult instanceof EntityHitResult hit) {

            Entity target = hit.getEntity();

            drawHudText(
                    g,
                    HudLayout.Element.TARGET_INFO,
                    "Цель: " + target.getName().getString(),
                    0xFFFFAA55
            );
        }

        // Активные модули
        if (VisualSettings.enabled(VisualModule.BINDS)) {
            int x = HudLayout.getX(
                    HudLayout.Element.BINDS,
                    g.guiWidth()
            );

            int y = HudLayout.getY(HudLayout.Element.BINDS);
            float scale = HudLayout.getScale(HudLayout.Element.BINDS);

            g.pose().pushMatrix();
            g.pose().translate((float) x, (float) y);
            g.pose().scale(scale, scale);

            int bindY = 0;

            for (VisualModule module : VisualModule.values()) {
                if (module.implemented()
                        && module != VisualModule.BINDS
                        && VisualSettings.enabled(module)) {

                    String label = module.title();
                    int textWidth = mc.font.width(label);

                    g.fill(
                            -4,
                            bindY - 2,
                            textWidth + 4,
                            bindY + 10,
                            0x90000000
                    );

                    draw(
                            g,
                            mc,
                            label,
                            0,
                            bindY,
                            0xFFB7F7D8
                    );

                    bindY += 14;
                }
            }

            g.pose().popMatrix();
        }

        // Красный экран при получении урона
        if (VisualSettings.enabled(VisualModule.DAMAGE_TINT)
                && mc.player.hurtTime > 0) {

            int alpha = Math.min(75, mc.player.hurtTime * 5);

            g.fill(
                    0,
                    0,
                    g.guiWidth(),
                    g.guiHeight(),
                    (alpha << 24) | 0x00FF2020
            );
        }
    }

    private static void drawHudText(
            GuiGraphics g,
            HudLayout.Element element,
            String text,
            int color
    ) {
        Minecraft mc = Minecraft.getInstance();

        int x = HudLayout.getX(element, g.guiWidth());
        int y = HudLayout.getY(element);
        float scale = HudLayout.getScale(element);

        g.pose().pushMatrix();
        g.pose().translate((float) x, (float) y);
        g.pose().scale(scale, scale);

        draw(g, mc, text, 0, 0, color);

        g.pose().popMatrix();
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
