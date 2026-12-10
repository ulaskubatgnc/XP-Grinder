package com.gnce.xp.grinder;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class TrashCanScreen extends AbstractContainerScreen<TrashCanScreenHandler> {
    private Button collectButton;

    public TrashCanScreen(TrashCanScreenHandler handler, Inventory inventory, Component title) {
        super(handler, inventory, title, 176, 156);
        this.inventoryLabelY = 66;
    }

    @Override
    protected void init() {
        super.init();
        int buttonWidth = 84;
        int buttonHeight = 16;
        int buttonX = this.leftPos + 31;
        int buttonY = this.topPos + 45;

        this.collectButton = this.addRenderableWidget(Button.builder(
                Component.literal("XP: " + this.menu.getStoredXp()),
                button -> ClientPlayNetworking.send(new ConvertTrashPayload(this.menu.getBlockPos()))
        ).bounds(buttonX, buttonY, buttonWidth, buttonHeight).build());
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        if (this.collectButton != null) {
            this.collectButton.setMessage(Component.literal("XP: " + this.menu.getStoredXp()));
            this.collectButton.active = this.menu.getStoredXp() > 0;
        }
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractBackground(graphics, mouseX, mouseY, delta);
        int x = this.leftPos;
        int y = this.topPos;

        graphics.fill(x, y, x + imageWidth, y + imageHeight, 0xFFC6C6C6);
        graphics.outline(x, y, imageWidth, imageHeight, 0xFF373737);

        // 9 çöp slotu
        for (int col = 0; col < 9; col++) {
            drawSlotBox(graphics, x + 7 + col * 18, y + 19);
        }

        // Turuncu yakıt çubuğu (Yakıt slotunun hemen üstünde)
        int fuelBarX = x + 7;
        int fuelBarY = y + 39;
        int fuelBarW = 18;
        graphics.fill(fuelBarX, fuelBarY, fuelBarX + fuelBarW, fuelBarY + 4, 0xFF555555);
        int burnTime = this.menu.getBurnTime();
        int burnDuration = this.menu.getBurnDuration();
        if (burnTime > 0 && burnDuration > 0) {
            int filled = (burnTime * fuelBarW) / burnDuration;
            if (filled < 1) filled = 1;
            graphics.fill(fuelBarX, fuelBarY, fuelBarX + filled, fuelBarY + 4, 0xFFFF8800);
        }

        // Yeşil öğütme ilerleme çubuğu (XP butonunun hemen üstünde)
        int barX = x + 31;
        int barY = y + 39;
        int barWidth = 84;
        graphics.fill(barX, barY, barX + barWidth, barY + 4, 0xFF555555);
        int progress = this.menu.getGrindProgress();
        if (progress > 0) {
            int filled = (progress * barWidth) / TrashCanBlockEntity.MAX_PROGRESS;
            graphics.fill(barX, barY, barX + filled, barY + 4, 0xFF55FF55);
        }

        // Sol: Yakıt Slotu | Sağ-iç: Boş Şişe | Sağ-dış: Dolu XP Şişesi
        drawSlotBox(graphics, x + 7, y + 44);
        drawSlotBox(graphics, x + 120, y + 44);
        drawSlotBox(graphics, x + 151, y + 44);

        // Boş şişe -> Dolu şişe arası küçük ok işareti
        graphics.fill(x + 141, y + 52, x + 148, y + 54, 0xFF555555);
        graphics.fill(x + 146, y + 50, x + 148, y + 56, 0xFF555555);

        // Oyuncu envanteri (3x9)
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                drawSlotBox(graphics, x + 7 + col * 18, y + 76 + row * 18);
            }
        }

        // Oyuncu hotbar (1x9)
        for (int col = 0; col < 9; col++) {
            drawSlotBox(graphics, x + 7 + col * 18, y + 134);
        }
    }

    private void drawSlotBox(GuiGraphicsExtractor graphics, int sx, int sy) {
        graphics.fill(sx, sy, sx + 18, sy + 18, 0xFF8B8B8B);
        graphics.fill(sx, sy, sx + 17, sy + 1, 0xFF373737);
        graphics.fill(sx, sy, sx + 1, sy + 17, 0xFF373737);
        graphics.fill(sx + 1, sy + 17, sx + 18, sy + 18, 0xFFFFFFFF);
        graphics.fill(sx + 17, sy + 1, sx + 18, sy + 18, 0xFFFFFFFF);
    }
}