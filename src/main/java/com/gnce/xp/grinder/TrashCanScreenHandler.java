package com.gnce.xp.grinder;

import net.minecraft.core.BlockPos;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class TrashCanScreenHandler extends AbstractContainerMenu {
    private final Container container;
    private final BlockPos pos;
    private final ContainerData data;

    public TrashCanScreenHandler(int syncId, Inventory playerInventory, BlockPos pos) {
        this(syncId, playerInventory, new SimpleContainer(12), pos, new SimpleContainerData(4));
    }

    public TrashCanScreenHandler(int syncId, Inventory playerInventory, TrashCanBlockEntity blockEntity, ContainerData data) {
        this(syncId, playerInventory, blockEntity, blockEntity.getBlockPos(), data);
    }

    private TrashCanScreenHandler(int syncId, Inventory playerInventory, Container container, BlockPos pos, ContainerData data) {
        super(ModScreenHandlers.TRASH_CAN_MENU, syncId);
        checkContainerSize(container, 12);
        this.container = container;
        this.pos = pos;
        this.data = data;
        container.startOpen(playerInventory.player);

        // 0-8: 1x9 Çöp Kutusu Slotları
        for (int col = 0; col < 9; ++col) {
            this.addSlot(new Slot(container, col, 8 + col * 18, 20));
        }

        // 9: Boş Cam Şişe Giriş Slotu (Sağ-iç)
        this.addSlot(new Slot(container, 9, 121, 45) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.is(Items.GLASS_BOTTLE);
            }
        });

        // 10: Dolu Deneyim Şişesi Çıkış Slotu (Sağ-dış)
        this.addSlot(new Slot(container, 10, 152, 45) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }
        });

        // 11: Yakıt (Fuel) Slotu (Sol)
        this.addSlot(new Slot(container, 11, 8, 45) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return TrashCanBlockEntity.isFuel(stack);
            }
        });

        // 12-38: Oyuncu Ana Envanteri (3x9)
        for (int row = 0; row < 3; ++row) {
            for (int col = 0; col < 9; ++col) {
                this.addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, 77 + row * 18));
            }
        }

        // 39-47: Oyuncu Hotbar (1x9)
        for (int col = 0; col < 9; ++col) {
            this.addSlot(new Slot(playerInventory, col, 8 + col * 18, 135));
        }

        this.addDataSlots(data);
    }

    public BlockPos getBlockPos() {
        return this.pos;
    }

    public int getStoredXp() {
        return this.data.get(0);
    }

    public int getGrindProgress() {
        return this.data.get(1);
    }

    public int getBurnTime() {
        return this.data.get(2);
    }

    public int getBurnDuration() {
        return this.data.get(3);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int invSlot) {
        ItemStack newStack = ItemStack.EMPTY;
        Slot slot = this.slots.get(invSlot);
        if (slot != null && slot.hasItem()) {
            ItemStack originalStack = slot.getItem();
            newStack = originalStack.copy();

            if (invSlot < 12) {
                if (!this.moveItemStackTo(originalStack, 12, this.slots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else {
                if (originalStack.is(Items.GLASS_BOTTLE)) {
                    if (!this.moveItemStackTo(originalStack, 9, 10, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (TrashCanBlockEntity.isFuel(originalStack)) {
                    if (!this.moveItemStackTo(originalStack, 11, 12, false)) {
                        if (!this.moveItemStackTo(originalStack, 0, 9, false)) {
                            return ItemStack.EMPTY;
                        }
                    }
                } else if (!this.moveItemStackTo(originalStack, 0, 9, false)) {
                    return ItemStack.EMPTY;
                }
            }

            if (originalStack.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
        }
        return newStack;
    }

    @Override
    public boolean stillValid(Player player) {
        return this.container.stillValid(player);
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        this.container.stopOpen(player);
    }
}