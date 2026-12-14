package ru.haswell.nexus.item;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import ru.haswell.nexus.NexusItems;

import java.util.List;

/** Nexus-owned ingots with bundled textures; rendering never queries optional mods. */
public final class NexusIngotItem extends Item {
    private final IIcon[] ingotIcons = new IIcon[3];
    private IIcon fallbackIcon;

    public NexusIngotItem() {
        setHasSubtypes(true);
        setMaxDamage(0);
        setMaxStackSize(64);
        setUnlocalizedName("haswellnexus.ingot");
        setCreativeTab(CreativeTabs.tabMaterials);
    }

    @Override
    public String getUnlocalizedName(ItemStack stack) {
        NexusItems.IngotDefinition definition = NexusItems.getIngotDefinition(stack.getItemDamage());
        return definition == null
                ? super.getUnlocalizedName()
                : super.getUnlocalizedName() + "." + definition.getMaterialId();
    }

    @Override
    @SuppressWarnings({"rawtypes", "unchecked"})
    @SideOnly(Side.CLIENT)
    public void getSubItems(Item item, CreativeTabs tab, List list) {
        for (NexusItems.IngotDefinition definition : NexusItems.getIngots()) {
            list.add(new ItemStack(item, 1, definition.getMetadata()));
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister iconRegister) {
        fallbackIcon = iconRegister.registerIcon("minecraft:iron_ingot");
        for (NexusItems.IngotDefinition definition : NexusItems.getIngots()) {
            ingotIcons[definition.getMetadata()] = iconRegister.registerIcon(
                    "haswellnexus:ingot_" + definition.getMaterialId()
            );
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamage(int metadata) {
        return metadata >= 0 && metadata < ingotIcons.length && ingotIcons[metadata] != null
                ? ingotIcons[metadata]
                : fallbackIcon == null ? super.getIconFromDamage(metadata) : fallbackIcon;
    }
}
