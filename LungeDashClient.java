package dev.lungedash;

import dev.lungedash.mixin.MinecraftInvoker;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import com.mojang.blaze3d.platform.InputConstants;

public class LungeDashClient implements ClientModInitializer {
    private KeyMapping dashKey;
    private int previousSlot = -1;
    private int spearSlot = -1;

    @Override
    public void onInitializeClient() {
        // Varsayilan tus R. Ayarlar > Kontroller'den fare tusuna da atanabilir.
        dashKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.lungedash.dash", InputConstants.KEY_R, KeyMapping.Category.GAMEPLAY));

        ClientTickEvents.START_CLIENT_TICK.register(this::tick);
    }

    private void tick(Minecraft client) {
        LocalPlayer player = client.player;
        if (player == null) {
            previousSlot = -1;
            return;
        }

        Inventory inventory = player.getInventory();

        // Bir onceki tickte atildiysak eski esyaya don.
        if (previousSlot != -1) {
            // Oyuncu bu arada elle slot degistirdiyse karisma.
            if (inventory.getSelectedSlot() == spearSlot) {
                inventory.setSelectedSlot(previousSlot);
            }
            previousSlot = -1;
            while (dashKey.consumeClick()) { }
            return;
        }

        boolean pressed = false;
        while (dashKey.consumeClick()) {
            pressed = true;
        }
        if (!pressed || player.isSpectator()) {
            return;
        }

        int slot = findLungeSpear(inventory);
        if (slot == -1) {
            return;
        }

        previousSlot = inventory.getSelectedSlot();
        spearSlot = slot;
        inventory.setSelectedSlot(slot);
        // Normal sol tik: yonu oyunun kendi Lunge mekanigi bakisa gore belirler.
        ((MinecraftInvoker) client).lungedash$startAttack();
    }

    private int findLungeSpear(Inventory inventory) {
        for (int slot = 0; slot < 9; slot++) {
            ItemStack stack = inventory.getItem(slot);
            for (Holder<Enchantment> enchantment : stack.getEnchantments().keySet()) {
                if (enchantment.is(Enchantments.LUNGE)) {
                    return slot;
                }
            }
        }
        return -1;
    }
}
