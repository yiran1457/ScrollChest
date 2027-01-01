package net.yiran.scroll_chest;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.yiran.scroll_chest.block.ScrollChestBlock;
import net.yiran.scroll_chest.block.ScrollChestBlockEntity;
import net.yiran.scroll_chest.block.WoodScrollChestBlock;

@Mod(ScrollChest.MODID)
public class ScrollChest {
    public static final String MODID = "scroll_chest";
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MODID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, MODID);

    public static final DeferredBlock<ScrollChestBlock> scrollChestBlock =
            BLOCKS.register("scroll_chest", ScrollChestBlock::new);
    public static final DeferredBlock<WoodScrollChestBlock> woodScrollChestBlock =
            BLOCKS.register("wood_scroll_chest", WoodScrollChestBlock::new);
    public static final DeferredItem<BlockItem> blockItem = ITEMS.registerSimpleBlockItem(scrollChestBlock);
    public static final DeferredItem<BlockItem> woodBlockItem = ITEMS.registerSimpleBlockItem(woodScrollChestBlock);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ScrollChestBlockEntity>> scrollChestBlockEntityType =
            BLOCK_ENTITIES.register("scroll_chest", () -> BlockEntityType.Builder.of(
                    ScrollChestBlockEntity::new, scrollChestBlock.get(), woodScrollChestBlock.get()).build(null));

    public ScrollChest(IEventBus modBus) {
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        BLOCK_ENTITIES.register(modBus);
        modBus.addListener(this::onBuildCreativeModeTab);
        modBus.addListener(this::registerCapabilities);
    }

    private void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, scrollChestBlockEntityType.get(),
                (chest, side) -> chest.isRemoved() ? null : chest.getItemHandler());
    }

    public void onBuildCreativeModeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == ResourceKey.create(Registries.CREATIVE_MODE_TAB, ResourceLocation.fromNamespaceAndPath("tetra", "default"))) {
            event.accept(woodBlockItem.get().getDefaultInstance());
            event.accept(blockItem.get().getDefaultInstance());
        }
    }
}
