package pt.nucleo;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.vault.VaultBlockEntity;
import net.minecraft.world.phys.BlockHitResult;

public class AutoNucleo implements ClientModInitializer {
    private int esperaCofre = 0;

    @Override
    public void onInitializeClient() {
        // cofre: clica quando mostra o núcleo pesado
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (esperaCofre > 0) {
                esperaCofre--;
                return;
            }
            if (client.player == null || client.level == null || client.gameMode == null) return;
            if (!client.player.getMainHandItem().is(Items.OMINOUS_TRIAL_KEY)) return;
            if (!(client.hitResult instanceof BlockHitResult hit)) return;
            if (!(client.level.getBlockEntity(hit.getBlockPos()) instanceof VaultBlockEntity cofre)) return;
            if (!cofre.getSharedData().getDisplayItem().is(Items.HEAVY_CORE)) return;

            client.gameMode.useItemOn(client.player, InteractionHand.MAIN_HAND, hit);
            esperaCofre = 40; // 2 segundos
        });

        // baús e menus: shift + clique no núcleo pesado
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (!(screen instanceof AbstractContainerScreen<?> container)) return;

            int[] espera = {0};
            ScreenEvents.afterTick(screen).register(s -> {
                if (espera[0] > 0) {
                    espera[0]--;
                    return;
                }
                if (client.player == null || client.gameMode == null) return;

                var menu = container.getMenu();
                if (!menu.getCarried().isEmpty()) return;

                for (Slot slot : menu.slots) {
                    if (slot.container instanceof Inventory) continue;
                    if (!slot.getItem().is(Items.HEAVY_CORE)) continue;

                    client.gameMode.handleContainerInput(
                            menu.containerId, slot.index, 0, ContainerInput.QUICK_MOVE, client.player);
                    espera[0] = 4;
                    break;
                }
            });
        });
    }
}
