package embinmc.mod.poosmp.mixin;

import embinmc.mod.poosmp.item.PooEnchantments;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.EnchantmentMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EnchantmentMenu.class)
public abstract class EnchantmentMenuMixin {
    @Unique private Player poosmp$player;

    @Inject(method = "<init>(ILnet/minecraft/world/entity/player/Inventory;Lnet/minecraft/world/inventory/ContainerLevelAccess;)V", at = @At("TAIL"))
    private void poosmp$rememberPlayer(int id, Inventory inventory, ContainerLevelAccess access, CallbackInfo ci) {
        this.poosmp$player = inventory.player;
    }

    // Elure: roll enchantments as if the table were 5 levels stronger per Elure level (better + more enchants, same XP cost)
    @ModifyArg(method = "getEnchantmentList", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/enchantment/EnchantmentHelper;selectEnchantment(Lnet/minecraft/util/RandomSource;Lnet/minecraft/world/item/ItemStack;ILjava/util/stream/Stream;)Ljava/util/List;"), index = 2)
    private int poosmp$elure(int power) {
        return this.poosmp$player == null ? power : power + 5 * PooEnchantments.level(this.poosmp$player, PooEnchantments.ELURE);
    }
}
