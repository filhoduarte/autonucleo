package pt.nucleo;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Items;

public class AutoNucleo implements ClientModInitializer {
    // ticks entre cliques (20 ticks = 1 segundo)
    private static final int ESPERA = 4;

    @Override
    public void onInitializeClient() {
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
                // só mexe se o cursor estiver vazio
                if (!menu.getCarried().isEmpty()) return;

                for (Slot slot : menu.slots) {
                    // ignora o teu próprio inventário
                    if (slot.container instanceof Inventory) continue;
                    if (!slot.getItem().is(Items.HEAVY_CORE)) continue;

                    // shift + clique
                    client.gameMode.handleContainerInput(
                            menu.containerId, slot.index, 0, ContainerInput.QUICK_MOVE, client.player);
                    espera[0] = ESPERA;
                    break;
                }
            });
        });
    }
}
