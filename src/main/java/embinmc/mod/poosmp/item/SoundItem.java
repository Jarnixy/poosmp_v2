package embinmc.mod.poosmp.item;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

public class SoundItem extends Item {
    private final SoundEvent sound;

    public SoundItem(Properties properties, SoundEvent sound) {
        super(properties);
        this.sound = sound;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        level.playSound(player, player.blockPosition(), this.sound, SoundSource.PLAYERS);
        return InteractionResult.SUCCESS;
    }
}
