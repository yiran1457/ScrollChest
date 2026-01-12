package net.yiran.scroll_chest.block;

import net.yiran.scroll_chest.ScrollChest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandlerModifiable;
import net.minecraftforge.items.wrapper.InvWrapper;
import se.mickelus.tetra.blocks.scroll.ScrollData;
import se.mickelus.tetra.blocks.scroll.ScrollItem;

import javax.annotation.Nullable;

public class ScrollChestBlockEntity extends BlockEntity implements Container, MenuProvider {

    private NonNullList<ItemStack> items;
    private LazyOptional<IItemHandlerModifiable> chestHandler;

    public ScrollChestBlockEntity(BlockPos blockPos, BlockState blockState) {
        super(ScrollChest.scrollChestBlockEntityType.get(), blockPos, blockState);
        this.items = NonNullList.withSize(54, ItemStack.EMPTY);
    }

    public ResourceLocation[] getSchematicNames() {
        return items.stream()
                .filter(itemStack -> itemStack.getItem() instanceof ScrollItem)
                .filter(ItemStack::hasTag)
                .map(ScrollData::read)
                .flatMap(scrollData -> scrollData.schematics.stream())
                .toArray(ResourceLocation[]::new);
    }

    public ResourceLocation[] getCommonSchematicNames() {
        return items.stream()
                .filter(itemStack -> itemStack.getItem() instanceof ScrollItem)
                .filter(ItemStack::hasTag)
                .map(ScrollData::read)
                .filter(scrollData -> !scrollData.isIntricate)
                .flatMap(scrollData -> scrollData.schematics.stream())
                .toArray(ResourceLocation[]::new);
    }

    public ResourceLocation[] getCraftEffectNames() {
        return items.stream()
                .filter(itemStack -> itemStack.getItem() instanceof ScrollItem)
                .filter(ItemStack::hasTag)
                .map(ScrollData::read)
                .flatMap(scrollData -> scrollData.craftingEffects.stream())
                .toArray(ResourceLocation[]::new);
    }

    public ResourceLocation[] getCommonCraftEffectNames() {
        return items.stream()
                .filter(itemStack -> itemStack.getItem() instanceof ScrollItem)
                .filter(ItemStack::hasTag)
                .map(ScrollData::read)
                .filter(scrollData -> !scrollData.isIntricate)
                .flatMap(scrollData -> scrollData.craftingEffects.stream())
                .toArray(ResourceLocation[]::new);
    }

    @Override
    public void setChanged() {
        super.setChanged();
        if (level instanceof ServerLevel) {
            ((ServerChunkCache) level.getChunkSource()).blockChanged(getBlockPos());
        }
    }

    @Override
    public CompoundTag getUpdateTag() {
        return saveWithoutMetadata();
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void onDataPacket(Connection net, ClientboundBlockEntityDataPacket pkt) {
        super.onDataPacket(net, pkt);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);

        this.items = NonNullList.withSize(54, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag, this.items);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);

        ContainerHelper.saveAllItems(tag, this.items);
    }

    public <T> LazyOptional<T> getCapability(Capability<T> cap, Direction side) {
        if (cap == ForgeCapabilities.ITEM_HANDLER && !this.remove) {
            if (this.chestHandler == null) {
                this.chestHandler = LazyOptional.of(this::createHandler);
            }

            return this.chestHandler.cast();
        } else {
            return super.getCapability(cap, side);
        }
    }

    private IItemHandlerModifiable createHandler() {
        return new InvWrapper(this);
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("scroll_chest.title");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int windowId, Inventory inventory, Player player) {
        SimpleContainer container = new SimpleContainer(items.toArray(new ItemStack[0]));
        return ChestMenu.sixRows(windowId, inventory, this);
    }


    @Override
    public int getMaxStackSize() {
        return 1;
    }

    @Override
    public int getContainerSize() {
        return 54;
    }

    @Override
    public boolean isEmpty() {
        return items.isEmpty();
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
