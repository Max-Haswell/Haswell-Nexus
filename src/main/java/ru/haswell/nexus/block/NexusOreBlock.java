package ru.haswell.nexus.block;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;
import ru.haswell.nexus.OreDefinition;
import ru.haswell.nexus.OreSourceMapping;

import java.util.Random;

/** Nexus ore block with bundled textures and local mining properties. */
public final class NexusOreBlock extends Block {
    private final OreDefinition definition;
    private IIcon oreTexture;
    private IIcon fallbackTexture;
    private volatile OreSourceMapping dropMapping;
    private volatile boolean dropMappingResolved;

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

    /** Keep source-mod item drops compatible while using Nexus-owned block textures and properties. */
    @Override
    public Item getItemDropped(int metadata, Random random, int fortune) {
        OreSourceMapping mapping = getDropMapping();
        if (mapping != null) {
            Block source = mapping.getSourceBlock();
            if (source != null && source != this) {
                Item item = source.getItemDropped(mapping.getMetadata(), random, fortune);
                if (item != null) {
                    return item;
                }
            }
        }
        return Item.getItemFromBlock(this);
    }

    @Override
    public int quantityDropped(Random random) {
        OreSourceMapping mapping = getDropMapping();
        if (mapping != null) {
            Block source = mapping.getSourceBlock();
            if (source != null && source != this) {
                return source.quantityDropped(random);
            }
        }
        return 1;
    }

    @Override
    public int quantityDropped(int metadata, int fortune, Random random) {
        OreSourceMapping mapping = getDropMapping();
        if (mapping != null) {
            Block source = mapping.getSourceBlock();
            if (source != null && source != this) {
                return source.quantityDropped(mapping.getMetadata(), fortune, random);
            }
        }
        return 1;
    }

    @Override
    public int damageDropped(int metadata) {
        OreSourceMapping mapping = getDropMapping();
        if (mapping != null) {
            Block source = mapping.getSourceBlock();
            if (source != null && source != this) {
                return source.damageDropped(mapping.getMetadata());
            }
        }
        return 0;
    }

    @Override
    public void onBlockPreDestroy(World world, int x, int y, int z, int metadata) {
        if (!world.isRemote) {
            dropXpOnBlockBreak(world, x, y, z, definition.getExperience());
        }
    }

    private OreSourceMapping getDropMapping() {
        if (!dropMappingResolved) {
            synchronized (this) {
                if (!dropMappingResolved) {
                    for (OreSourceMapping candidate : definition.getSourceMappings()) {
                        if (candidate.isReplacementEnabled() && candidate.getSourceBlock() != null) {
                            dropMapping = candidate;
                            break;
                        }
                    }
                    dropMappingResolved = true;
                }
            }
        }
        return dropMapping;
    }
}
