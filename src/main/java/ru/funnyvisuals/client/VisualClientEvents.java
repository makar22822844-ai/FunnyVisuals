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

@EventBusSubscriber(modid = "funnyvisuals", value = Dist.CLIENT, bus = EventBusSubscriber.Bus.GAME)
public final class VisualClientEvents {
    private static int particleCounter;
    private VisualClientEvents() {}

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;
        particleCounter++;

        int intensity = ParticleCustomizer.intensity();
        if (VisualSettings.enabled(VisualModule.TRAILS) && particleCounter % Math.max(1, 4 / intensity) == 0) {
            mc.level.addParticle(ParticleCustomizer.style().particle(),
                    mc.player.getX(), mc.player.getY() + 0.08, mc.player.getZ(), 0.0, 0.015, 0.0);
        }
        if (VisualSettings.enabled(VisualModule.WORLD_PARTICLES) && particleCounter % Math.max(2, 8 / intensity) == 0) {
            for (int i = 0; i < intensity; i++) {
                double angle = mc.player.getRandom().nextDouble() * Math.PI * 2.0;
                double radius = 0.8 + mc.player.getRandom().nextDouble() * 1.2;
                double x = mc.player.getX() + Math.cos(angle) * radius;
                double z = mc.player.getZ() + Math.sin(angle) * radius;
                mc.level.addParticle(ParticleCustomizer.style().particle(), x,
                        mc.player.getY() + 0.5 + mc.player.getRandom().nextDouble(), z, 0.0, 0.025, 0.0);
            }
        }

        // Soft waypoint beacon made from particles; only nearby markers are rendered.
        if (VisualSettings.enabled(VisualModule.WAYPOINTS) && particleCounter % 5 == 0) {
            for (WaypointManager.Waypoint point : WaypointManager.all()) {
                if (WaypointManager.distanceTo(point) >= 0 && WaypointManager.distanceTo(point) <= 48) {
                    var beam = WaypointManager.beamParticle(point);
                    for (int y = 0; y <= 5; y++) {
                        mc.level.addParticle(beam, point.x() + 0.5, point.y() + y + 0.5,
                                point.z() + 0.5, 0.0, 0.015, 0.0);
                    }
                }
            }
        }
    }

    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.options.hideGui) return;
        GuiGraphics g = event.getGuiGraphics();

        if (VisualSettings.enabled(VisualModule.FPS))
            drawHudText(g, HudLayout.Element.FPS, "FPS: " + mc.getFps(), 0xFFFFFF);
        if (VisualSettings.enabled(VisualModule.COORDS)) {
            String coordinates = String.format(java.util.Locale.ROOT, "XYZ: %.1f / %.1f / %.1f",
                    mc.player.getX(), mc.player.getY(), mc.player.getZ());
            drawHudText(g, HudLayout.Element.COORDS, coordinates, 0xDDEEFF);
        }
        if (VisualSettings.enabled(VisualModule.WAYPOINTS)) {
            WaypointManager.Waypoint waypoint = WaypointManager.selected();
            if (waypoint != null) {
                double distance = WaypointManager.distanceTo(waypoint);
                String text = distance < 0 ? waypoint.name() + " · другой мир"
                        : waypoint.name() + " · " + Math.round(distance) + " блоков " + WaypointManager.directionTo(waypoint);
                drawHudText(g, HudLayout.Element.WAYPOINTS, text, WaypointManager.colorRgb(waypoint));
            }
        }
        if (VisualSettings.enabled(VisualModule.COOLDOWNS)) {
            float cooldown = mc.player.getAttackStrengthScale(0.0F);
            int x = HudLayout.getX(HudLayout.Element.COOLDOWNS, g.guiWidth());
            int y = HudLayout.getY(HudLayout.Element.COOLDOWNS);
            float scale = HudLayout.getScale(HudLayout.Element.COOLDOWNS);
            g.pose().pushMatrix(); g.pose().translate((float)x, (float)y); g.pose().scale(scale, scale);
            int barWidth = 82;
            g.fill(0, 2, barWidth, 8, 0xA0000000);
            g.fill(0, 2, Math.round(barWidth * cooldown), 8, 0xFF55DDAA);
            draw(g, mc, "Атака " + Math.round(cooldown * 100) + "%", barWidth + 5, 0, 0xFFFFFF);
            g.pose().popMatrix();
        }
        if (VisualSettings.enabled(VisualModule.ARMOR_HUD)) {
            int x = HudLayout.getX(HudLayout.Element.ARMOR, g.guiWidth());
            int y = HudLayout.getY(HudLayout.Element.ARMOR);
            float scale = HudLayout.getScale(HudLayout.Element.ARMOR);
            EquipmentSlot[] slots = { EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET };
            g.pose().pushMatrix(); g.pose().translate((float)x, (float)y); g.pose().scale(scale, scale);
            int itemX = 0;
            for (EquipmentSlot slot : slots) {
                ItemStack stack = mc.player.getItemBySlot(slot);
                if (!stack.isEmpty()) { g.renderItem(stack, itemX, 0); g.renderItemDecorations(mc.font, stack, itemX, 0); }
                itemX += 20;
            }
            g.pose().popMatrix();
        }
        if (VisualSettings.enabled(VisualModule.TARGET_INFO) && mc.hitResult instanceof EntityHitResult hit) {
            Entity target = hit.getEntity();
            drawHudText(g, HudLayout.Element.TARGET_INFO, "Цель: " + target.getName().getString(), 0xFFFFAA55);
        }
        if (VisualSettings.enabled(VisualModule.BINDS)) {
            int x = HudLayout.getX(HudLayout.Element.BINDS, g.guiWidth());
            int y = HudLayout.getY(HudLayout.Element.BINDS);
            float scale = HudLayout.getScale(HudLayout.Element.BINDS);
            g.pose().pushMatrix(); g.pose().translate((float)x, (float)y); g.pose().scale(scale, scale);
            int bindY = 0;
            for (VisualModule module : VisualModule.values()) {
                if (module.implemented() && module != VisualModule.BINDS && module != VisualModule.PARTICLE_CUSTOMIZER
                        && VisualSettings.enabled(module)) {
                    String label = module.title();
                    int textWidth = mc.font.width(label);
                    g.fill(-4, bindY - 2, textWidth + 4, bindY + 10, 0x90000000);
                    draw(g, mc, label, 0, bindY, 0xFFB7F7D8);
                    bindY += 14;
                }
            }
            g.pose().popMatrix();
        }
        if (VisualSettings.enabled(VisualModule.DAMAGE_TINT) && mc.player.hurtTime > 0) {
            int alpha = Math.min(75, mc.player.hurtTime * 5);
            g.fill(0, 0, g.guiWidth(), g.guiHeight(), (alpha << 24) | 0x00FF2020);
        }
    }

    private static void drawHudText(GuiGraphics g, HudLayout.Element element, String text, int color) {
        Minecraft mc = Minecraft.getInstance();
        int x = HudLayout.getX(element, g.guiWidth()), y = HudLayout.getY(element);
        color = HudLayout.getColor(element, color);
        float scale = HudLayout.getScale(element);
        g.pose().pushMatrix(); g.pose().translate((float)x, (float)y); g.pose().scale(scale, scale);
        draw(g, mc, text, 0, 0, color); g.pose().popMatrix();
    }
    private static void draw(GuiGraphics g, Minecraft mc, String text, int x, int y, int color) {
        g.drawString(mc.font, text, x, y, color, true);
    }
}
