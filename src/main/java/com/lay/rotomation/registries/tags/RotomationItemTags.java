package com.lay.rotomation.registries.tags;

import com.lay.rotomation.Rotomation;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public final class RotomationItemTags {

    public static TagKey<Item> UPGRADE_CHIPS = create("upgrade_chips");

    private static TagKey<Item> create(String id){
        return TagKey.create(
                Registries.ITEM,
                Rotomation.of(id)
        );
    }

    private RotomationItemTags() {} // Nuh uh.

}
