package ru.haswell.nexus.block;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.util.IIcon;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.world.World;
import ru.haswell.nexus.OreDefinition;

import java.util.Locale;
import java.util.Random;

/**
 * A Nexus-owned block that reuses the corresponding source-mod icon and mining drops
 * when that source block is installed. It remains a valid standalone block without IC2.
 */
public final class NexusOreBlock extends Block {
    private final OreDefinition definition;
    private IIcon sourceTexture;
    private IIcon fallbackTexture;
    private volatile Block sourceBlock;
    private volatile boolean sourceBlockResolved;

    public NexusOreBlock(OreDefinition definition) {
        super(Material.rock);
        this.definition = definition;
        setBlockName("haswellnexus." + definition.getRegistryName());
        setHardness(definition.getHardness());
        setResistance(definition.getResistance());
        setHarvestLevel("pickaxe", definition.getHarvestLevel());
        setStepSound(Block.soundTypeStone);
        setCreativeTab(CreativeTabs.tabBlock);
    }

    @Override
    public void registerBlockIcons(IIconRegister iconRegister) {
        fallbackTexture = iconRegister.registerIcon("iron_ore");

        if (isSourceModLoaded() && getSourceBlock() == null) {
            // This is also a fallback for IC2 forks which keep the texture asset but
            // no longer register their original ore block.
            sourceTexture = iconRegister.registerIcon(definition.getSourceTextureName());
        }
    }

    @Override
    public IIcon getIcon(int side, int metadata) {
        Block original = getSourceBlock();
        if (original != null && original != this) {
            IIcon originalIcon = original.getIcon(side, metadata);
            if (originalIcon != null) {
                return originalIcon;
            }
        }

        if (isSourceModLoaded() && sourceTexture != null) {
            return sourceTexture;
        }

        return fallbackTexture == null ? super.getIcon(side, metadata) : fallbackTexture;
    }

    @Override
    public Item getItemDropped(int metadata, Random random, int fortune) {
        Block original = getSourceBlock();
        if (original != null && original != this) {
            Item originalDrop = original.getItemDropped(metadata, random, fortune);
            if (originalDrop != null) {
                return originalDrop;
            }
        }
        return Item.getItemFromBlock(this);
    }

    @Override
    public int quantityDropped(Random random) {
        Block original = getSourceBlock();
        return original != null && original != this
                ? original.quantityDropped(random)
                : super.quantityDropped(random);
    }

    @Override
    public int quantityDropped(int metadata, int fortune, Random random) {
        Block original = getSourceBlock();
        return original != null && original != this
                ? original.quantityDropped(metadata, fortune, random)
                : super.quantityDropped(metadata, fortune, random);
    }

    @Override
    public int damageDropped(int metadata) {
        Block original = getSourceBlock();
        return original != null && original != this
                ? original.damageDropped(metadata)
                : super.damageDropped(metadata);
    }

    @Override
    public void onBlockPreDestroy(World world, int x, int y, int z, int metadata) {
        if (!world.isRemote) {
            dropXpOnBlockBreak(world, x, y, z, definition.getExperience());
        }
    }

    private Block getSourceBlock() {
        if (!sourceBlockResolved) {
            sourceBlockResolved = true;
            sourceBlock = GameRegistry.findBlock(definition.getSourceModId(), definition.getSourceBlockName());
            if (sourceBlock == null) {
                sourceBlock = GameRegistry.findBlock(
                        definition.getSourceModId().toLowerCase(Locale.ROOT),
                        definition.getSourceBlockName()
                );
            }
        }
        return sourceBlock;
    }

    private boolean isSourceModLoaded() {
        return Loader.isModLoaded(definition.getSourceModId())
                || Loader.isModLoaded(definition.getSourceModId().toLowerCase(Locale.ROOT));
    }
}
