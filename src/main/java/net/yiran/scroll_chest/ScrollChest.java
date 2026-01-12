package net.yiran.scroll_chest;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.yiran.scroll_chest.block.WoodScrollChestBlock;
import net.yiran.scroll_chest.block.ScrollChestBlock;
import net.yiran.scroll_chest.block.ScrollChestBlockEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@SuppressWarnings("removal")
@Mod(ScrollChest.MODID)
public class ScrollChest {
    public static final String MODID = "scroll_chest";
    public static DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, MODID);
    public static DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MODID);
    public static DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, MODID);

    public static RegistryObject<ScrollChestBlock> scrollChestBlock = BLOCKS.register("scroll_chest", ScrollChestBlock::new);
    public static RegistryObject<WoodScrollChestBlock> woodScrollChestBlock = BLOCKS.register("wood_scroll_chest", WoodScrollChestBlock::new);
    public static RegistryObject<BlockItem> blockItem = ITEMS.register("scroll_chest", () -> new BlockItem(scrollChestBlock.get(), new Item.Properties()));
    public static RegistryObject<BlockItem> woodBlockItem = ITEMS.register("wood_scroll_chest", () -> new BlockItem(woodScrollChestBlock.get(), new Item.Properties()));
    public static RegistryObject<BlockEntityType<ScrollChestBlockEntity>> scrollChestBlockEntityType = BLOCK_ENTITIES.register("scroll_chest", () -> BlockEntityType.Builder.of(ScrollChestBlockEntity::new, scrollChestBlock.get(),woodScrollChestBlock.get()).build(null));

    public ScrollChest() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        BLOCK_ENTITIES.register(modBus);
        modBus.addListener(this::onBuildCreativeModeTab);
    }


    public void onBuildCreativeModeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == ResourceKey.create(Registries.CREATIVE_MODE_TAB, new ResourceLocation("tetra", "default"))) {
            event.accept(woodBlockItem.get().getDefaultInstance());
            event.accept(blockItem.get().getDefaultInstance());
        }
    }

}
