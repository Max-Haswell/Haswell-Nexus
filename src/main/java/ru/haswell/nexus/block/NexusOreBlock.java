package ru.haswell.nexus.block;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;
import ru.haswell.nexus.OreDefinition;

import java.util.Random;

/** Nexus-owned ore block with bundled textures, mining behavior, and drops. */
public final class NexusOreBlock extends Block {
    private final OreDefinition definition;
    private IIcon oreTexture;
    private IIcon fallbackTexture;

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
        oreTexture = iconRegister.registerIcon(definition.getIconName());
        fallbackTexture = iconRegister.registerIcon("minecraft:iron_ore");
    }

    @Override
    public IIcon getIcon(int side, int metadata) {
        if (oreTexture != null) {
            return oreTexture;
        }
        return fallbackTexture == null ? super.getIcon(side, metadata) : fallbackTexture;
    }

    /** Always drops the Nexus block itself; source mods are never queried for drop behavior. */
    @Override
    public Item getItemDropped(int metadata, Random random, int fortune) {
        return Item.getItemFromBlock(this);
    }

    @Override
    public int quantityDropped(Random random) {
        return 1;
    }

    @Override
    public int quantityDropped(int metadata, int fortune, Random random) {
        return 1;
    }

    @Override
    public int damageDropped(int metadata) {
        return 0;
    }

    @Override
    public void onBlockPreDestroy(World world, int x, int y, int z, int metadata) {
        if (!world.isRemote) {
            dropXpOnBlockBreak(world, x, y, z, definition.getExperience());
        }
    }
}
