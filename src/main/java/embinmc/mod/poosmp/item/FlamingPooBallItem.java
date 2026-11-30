package embinmc.mod.poosmp.item;

import embinmc.mod.poosmp.entity.FlamingPooBallEntity;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class FlamingPooBallItem extends Item {
    public FlamingPooBallItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide()) {
            level.addFreshEntity(new FlamingPooBallEntity(level, player));
            stack.consume(1, player);
        }
        return InteractionResult.SUCCESS;
    }
}
