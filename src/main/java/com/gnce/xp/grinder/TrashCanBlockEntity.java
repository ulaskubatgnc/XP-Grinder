package com.gnce.xp.grinder;

import net.fabricmc.fabric.api.menu.v1.ExtendedMenuProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;

public class TrashCanBlockEntity extends BlockEntity implements ExtendedMenuProvider<BlockPos>, WorldlyContainer {
    private static final int[] TOP_SLOTS = {0, 1, 2, 3, 4, 5, 6, 7, 8};
    private static final int[] SIDE_SLOTS = {11, 9};
    private static final int[] BOTTOM_SLOTS = {10};

    public static final int MAX_PROGRESS = 20;
    public static final int XP_PER_BOTTLE = 10;

    // 0-8: Çöp | 9: Boş Şişe | 10: Dolu XP Şişesi | 11: Yakıt (Fuel)
    private final NonNullList<ItemStack> items = NonNullList.withSize(12, ItemStack.EMPTY);
    private int storedXp = 0;
    private int grindProgress = 0;
    private int burnTime = 0;
    private int burnDuration = 0;

    private final ContainerData dataAccess = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> storedXp;
                case 1 -> grindProgress;
                case 2 -> burnTime;
                case 3 -> burnDuration;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            switch (index) {
                case 0 -> storedXp = value;
                case 1 -> grindProgress = value;
                case 2 -> burnTime = value;
                case 3 -> burnDuration = value;
            }
        }

        @Override
        public int getCount() {
            return 4;
        }
    };

    public TrashCanBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.TRASH_CAN_BLOCK_ENTITY, pos, state);
    }

    public ContainerData getDataAccess() {
        return this.dataAccess;
    }

    public static int getFuelBurnTime(ItemStack stack) {
        if (stack.isEmpty()) return 0;
        if (stack.is(Items.LAVA_BUCKET)) return 20000;
        if (stack.is(Items.COAL_BLOCK)) return 16000;
        if (stack.is(Items.DRIED_KELP_BLOCK)) return 4000;
        if (stack.is(Items.BLAZE_ROD)) return 2400;
        if (stack.is(Items.COAL) || stack.is(Items.CHARCOAL)) return 1600;
        if (stack.is(ItemTags.LOGS) || stack.is(ItemTags.PLANKS)) return 300;
        if (stack.is(ItemTags.WOODEN_SLABS)) return 150;
        if (stack.is(Items.STICK) || stack.is(ItemTags.SAPLINGS) || stack.is(ItemTags.WOOL) || stack.is(Items.BAMBOO)) return 100;
        return 0;
    }

    public static boolean isFuel(ItemStack stack) {
        return getFuelBurnTime(stack) > 0;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, TrashCanBlockEntity be) {
        boolean changed = false;

        if (be.burnTime > 0) {
            be.burnTime--;
            changed = true;
        }

        int slotToGrind = -1;
        for (int i = 0; i < 9; i++) {
            if (!be.items.get(i).isEmpty()) {
                slotToGrind = i;
                break;
            }
        }

        if (slotToGrind != -1 && be.burnTime == 0) {
            ItemStack fuelStack = be.items.get(11);
            int fuelTicks = getFuelBurnTime(fuelStack);
            if (fuelTicks > 0) {
                be.burnTime = fuelTicks;
                be.burnDuration = fuelTicks;
                boolean isLavaBucket = fuelStack.is(Items.LAVA_BUCKET);
                fuelStack.shrink(1);
                if (fuelStack.isEmpty()) {
                    be.items.set(11, isLavaBucket ? new ItemStack(Items.BUCKET) : ItemStack.EMPTY);
                }
                changed = true;
            }
        }

        if (slotToGrind != -1 && be.burnTime > 0) {
            be.grindProgress++;

            if (level instanceof ServerLevel serverLevel && level.getGameTime() % 6 == 0) {
                serverLevel.sendParticles(
                        ParticleTypes.SMOKE,
                        pos.getX() + 0.5,
                        pos.getY() + 0.95,
                        pos.getZ() + 0.5,
                        1,
                        0.15, 0.05, 0.15,
                        0.01
                );
                if (level.getRandom().nextFloat() < 0.4f) {
                    serverLevel.sendParticles(
                            ParticleTypes.FLAME,
                            pos.getX() + 0.5,
                            pos.getY() + 0.9,
                            pos.getZ() + 0.5,
                            1,
                            0.12, 0.02, 0.12,
                            0.01
                    );
                }
            }

            if (be.grindProgress >= MAX_PROGRESS) {
                be.grindProgress = 0;
                ItemStack stack = be.items.get(slotToGrind);
                int gainedXp = calculateSingleItemXp(stack);
                stack.shrink(1);
                if (stack.isEmpty()) {
                    be.items.set(slotToGrind, ItemStack.EMPTY);
                }
                be.storedXp += gainedXp;
                changed = true;

                if (level instanceof ServerLevel serverLevel) {
                    serverLevel.playSound(
                            null,
                            pos,
                            SoundEvents.GRINDSTONE_USE,
                            SoundSource.BLOCKS,
                            0.25f,
                            1.1f + (serverLevel.getRandom().nextFloat() * 0.25f)
                    );
                    serverLevel.sendParticles(
                            ParticleTypes.HAPPY_VILLAGER,
                            pos.getX() + 0.5,
                            pos.getY() + 1.0,
                            pos.getZ() + 0.5,
                            3,
                            0.2, 0.1, 0.2,
                            0.02
                    );
                }
            }
        } else if (be.grindProgress != 0) {
            be.grindProgress = 0;
            changed = true;
        }

        ItemStack bottleInput = be.items.get(9);
        ItemStack bottleOutput = be.items.get(10);

        if (be.storedXp >= XP_PER_BOTTLE && bottleInput.is(Items.GLASS_BOTTLE)) {
            boolean canOutput = bottleOutput.isEmpty() ||
                    (bottleOutput.is(Items.EXPERIENCE_BOTTLE) && bottleOutput.getCount() < bottleOutput.getMaxStackSize());

            if (canOutput) {
                be.storedXp -= XP_PER_BOTTLE;
                bottleInput.shrink(1);
                if (bottleInput.isEmpty()) {
                    be.items.set(9, ItemStack.EMPTY);
                }

                if (bottleOutput.isEmpty()) {
                    be.items.set(10, new ItemStack(Items.EXPERIENCE_BOTTLE, 1));
                } else {
                    bottleOutput.grow(1);
                }
                changed = true;

                if (level instanceof ServerLevel serverLevel) {
                    serverLevel.playSound(
                            null,
                            pos,
                            SoundEvents.BOTTLE_FILL,
                            SoundSource.BLOCKS,
                            0.4f,
                            1.0f + (serverLevel.getRandom().nextFloat() * 0.2f)
                    );
                }
            }
        }

        if (changed) {
            be.setChanged();
        }
    }

    private static int calculateSingleItemXp(ItemStack stack) {
        // 1. Nadirlik Katmanı (DataComponents.RARITY)
        Rarity rarity = stack.getOrDefault(DataComponents.RARITY, Rarity.COMMON);
        int rarityXp = switch (rarity) {
            case UNCOMMON -> 5;
            case RARE -> 15;
            case EPIC -> 35;
            default -> 1;
        };

        // 2. Maden / Materyal Bonusu (Modlu ve vanilya eşya ID'leri dahil)
        String path = BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath().toLowerCase(Locale.ROOT);
        int materialBonus = 0;
        if (path.contains("netherite")) {
            materialBonus = 10;
        } else if (path.contains("diamond")) {
            materialBonus = 5;
        } else if (path.contains("emerald")) {
            materialBonus = 4;
        } else if (path.contains("gold")) {
            materialBonus = 2;
        }

        // 3. Zırh/Alet Dayanıklılık Bonusu + Kalan Can Oranı Çarpanı
        int baseXp;
        if (stack.isDamageableItem() && stack.getMaxDamage() > 0) {
            int maxDamage = stack.getMaxDamage();
            int remaining = Math.max(0, maxDamage - stack.getDamageValue());
            float durabilityRatio = (float) remaining / (float) maxDamage;

            float durabilityBonus = maxDamage / 60.0f;
            baseXp = Math.max(1, Math.round((rarityXp + materialBonus + durabilityBonus) * durabilityRatio));
        } else {
            baseXp = rarityXp + materialBonus;
        }

        // 4. Büyü Katmanı
        int enchantXp = 0;
        ItemEnchantments enchantments = stack.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
        if (enchantments.isEmpty() && stack.has(DataComponents.STORED_ENCHANTMENTS)) {
            enchantments = stack.get(DataComponents.STORED_ENCHANTMENTS);
        }

        if (enchantments != null && !enchantments.isEmpty()) {
            for (var entry : enchantments.entrySet()) {
                enchantXp += entry.getIntValue() * 15;
            }
        }

        return baseXp + enchantXp;
    }

    public void convertItemsToXp(ServerPlayer player) {
        if (this.storedXp > 0) {
            player.giveExperiencePoints(this.storedXp);
            this.storedXp = 0;
            this.setChanged();

            if (this.level instanceof ServerLevel serverLevel) {
                serverLevel.playSound(
                        null,
                        this.worldPosition,
                        SoundEvents.EXPERIENCE_ORB_PICKUP,
                        SoundSource.BLOCKS,
                        0.8f,
                        1.0f + (serverLevel.getRandom().nextFloat() * 0.2f)
                );
                serverLevel.sendParticles(
                        ParticleTypes.HAPPY_VILLAGER,
                        this.worldPosition.getX() + 0.5,
                        this.worldPosition.getY() + 1.0,
                        this.worldPosition.getZ() + 0.5,
                        12,
                        0.3, 0.2, 0.3,
                        0.05
                );
            }
        }
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState oldState) {
        if (this.level != null) {
            Containers.dropContents(this.level, pos, this);
            if (this.level instanceof ServerLevel serverLevel && this.storedXp > 0) {
                ExperienceOrb.award(serverLevel, Vec3.atCenterOf(pos), this.storedXp);
                this.storedXp = 0;
            }
        }
        super.preRemoveSideEffects(pos, oldState);
    }

    @Override
    public BlockPos getScreenOpeningData(ServerPlayer player) {
        return this.worldPosition;
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.xpgrinder.xp_trash_can");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int syncId, Inventory playerInventory, Player player) {
        return new TrashCanScreenHandler(syncId, playerInventory, this, this.dataAccess);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output, this.items);
        output.putInt("StoredXp", this.storedXp);
        output.putInt("GrindProgress", this.grindProgress);
        output.putInt("BurnTime", this.burnTime);
        output.putInt("BurnDuration", this.burnDuration);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        ContainerHelper.loadAllItems(input, this.items);
        this.storedXp = input.getIntOr("StoredXp", 0);
        this.grindProgress = input.getIntOr("GrindProgress", 0);
        this.burnTime = input.getIntOr("BurnTime", 0);
        this.burnDuration = input.getIntOr("BurnDuration", 0);
    }

    @Override
    public int[] getSlotsForFace(Direction side) {
        if (side == Direction.UP) return TOP_SLOTS;
        if (side == Direction.DOWN) return BOTTOM_SLOTS;
        return SIDE_SLOTS;
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction dir) {
        if (slot == 11) {
            return isFuel(stack);
        }
        if (slot == 9) {
            return stack.is(Items.GLASS_BOTTLE);
        }
        return slot < 9;
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction dir) {
        return slot == 10 && dir == Direction.DOWN;
    }

    @Override
    public int getContainerSize() {
        return this.items.size();
    }

    @Override
    public boolean isEmpty() {
        for (ItemStack stack : this.items) {
            if (!stack.isEmpty()) return false;
        }
        return true;
    }

    @Override
    public ItemStack getItem(int slot) {
        return this.items.get(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        ItemStack result = ContainerHelper.removeItem(this.items, slot, amount);
        if (!result.isEmpty()) this.setChanged();
        return result;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        return ContainerHelper.takeItem(this.items, slot);
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        this.items.set(slot, stack);
        stack.limitSize(this.getMaxStackSize(stack));
        this.setChanged();
    }

    @Override
    public boolean stillValid(Player player) {
        return Container.stillValidBlockEntity(this, player);
    }

    @Override
    public void clearContent() {
        this.items.clear();
    }
}