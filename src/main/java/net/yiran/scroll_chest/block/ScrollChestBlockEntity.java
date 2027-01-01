package net.yiran.scroll_chest.block;

import net.yiran.scroll_chest.ScrollChest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import net.neoforged.neoforge.items.wrapper.InvWrapper;
import se.mickelus.tetra.blocks.scroll.ScrollData;
import se.mickelus.tetra.blocks.scroll.ScrollItem;

import javax.annotation.Nullable;
import java.util.stream.Stream;

public class ScrollChestBlockEntity extends BlockEntity implements Container, MenuProvider {

    private static final int SIZE = 54;
    private final NonNullList<ItemStack> items = NonNullList.withSize(SIZE, ItemStack.EMPTY);
    private final IItemHandlerModifiable chestHandler = new InvWrapper(this);

    public ScrollChestBlockEntity(BlockPos blockPos, BlockState blockState) {
        super(ScrollChest.scrollChestBlockEntityType.get(), blockPos, blockState);
    }

    private Stream<ScrollData> scrolls() {
        return items.stream()
                .filter(stack -> stack.getItem() instanceof ScrollItem)
                .map(ScrollData::getOrEmpty);
    }

    public ResourceLocation[] getSchematicNames() {
        return scrolls()
                .flatMap(scrollData -> scrollData.schematics().stream())
                .toArray(ResourceLocation[]::new);
    }

    public ResourceLocation[] getCommonSchematicNames() {
        return scrolls()
                .filter(scrollData -> !scrollData.isIntricate())
                .flatMap(scrollData -> scrollData.schematics().stream())
                .toArray(ResourceLocation[]::new);
    }

    public ResourceLocation[] getCraftEffectNames() {
        return scrolls()
                .flatMap(scrollData -> scrollData.craftingEffects().stream())
                .toArray(ResourceLocation[]::new);
    }

    public ResourceLocation[] getCommonCraftEffectNames() {
        return scrolls()
                .filter(scrollData -> !scrollData.isIntricate())
                .flatMap(scrollData -> scrollData.craftingEffects().stream())
                .toArray(ResourceLocation[]::new);
    }

    @Override
    public void setChanged() {
        super.setChanged();
        if (level instanceof ServerLevel serverLevel) {
            serverLevel.getChunkSource().blockChanged(getBlockPos());
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        items.clear();
        ContainerHelper.loadAllItems(tag, items, registries);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ContainerHelper.saveAllItems(tag, items, registries);
    }

    public IItemHandlerModifiable getItemHandler() {
        return chestHandler;
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("scroll_chest.title");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int windowId, Inventory inventory, Player player) {
        return ChestMenu.sixRows(windowId, inventory, this);
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }

    @Override
    public int getContainerSize() {
        return SIZE;
    }

    @Override
    public boolean isEmpty() {
        return items.stream().allMatch(ItemStack::isEmpty);
    }

    @Override
    public ItemStack getItem(int index) {
        return index >= 0 && index < this.items.size() ? this.items.get(index) : ItemStack.EMPTY;
    }

    @Override
    public ItemStack removeItem(int index, int count) {
        ItemStack itemstack = ContainerHelper.removeItem(this.items, index, count);
        if (!itemstack.isEmpty()) {
            this.setChanged();
        }

        return itemstack;
    }

    @Override
    public ItemStack removeItemNoUpdate(int index) {
        ItemStack itemstack = this.items.get(index);
        if (itemstack.isEmpty()) {
            return ItemStack.EMPTY;
        } else {
            this.items.set(index, ItemStack.EMPTY);
            return itemstack;
        }
    }

    @Override
    public void setItem(int index, ItemStack stack) {
        this.items.set(index, stack);
        if (!stack.isEmpty() && stack.getCount() > this.getMaxStackSize()) {
            stack.setCount(this.getMaxStackSize());
        }

        this.setChanged();
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }

    @Override
    public void clearContent() {
        this.items.clear();
        this.setChanged();
    }
}
