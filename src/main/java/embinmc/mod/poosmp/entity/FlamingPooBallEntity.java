package embinmc.mod.poosmp.entity;

import embinmc.mod.poosmp.item.PooItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import org.jspecify.annotations.Nullable;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;

public class FlamingPooBallEntity extends Entity implements ItemSupplier {
    public static final double SPEED = 8.0 / 20.0;
    private static final double MAX_DISTANCE = 100.0;
    private @Nullable UUID owner;
    private final ItemStack displayStack = new ItemStack(PooItems.RAW_RED_POO);
    private final Set<Integer> hit = new HashSet<>();
    private double travelled;

    public FlamingPooBallEntity(EntityType<? extends FlamingPooBallEntity> type, Level level) {
        super(type, level);
    }

    public FlamingPooBallEntity(Level level, Entity thrower) {
        this(PooEntities.FLAMING_POO_BALL, level);
        this.owner = thrower.getUUID();
        this.setPos(thrower.getEyePosition());
        this.setDeltaMovement(thrower.getLookAngle().scale(SPEED));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {}

    @Override
    public boolean isOnFire() {
        return true;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        return false;
    }

    @Override
    public ItemStack getItem() {
        return this.displayStack;
    }

    @Override
    public void tick() {
        super.tick();
        if (!(this.level() instanceof ServerLevel level)) {
            for (int i = 0; i < 2; i++) {
                this.level().addParticle(ParticleTypes.FLAME,
                        this.getX() + (this.random.nextDouble() - 0.5) * 0.3,
                        this.getY() + this.random.nextDouble() * 0.3,
                        this.getZ() + (this.random.nextDouble() - 0.5) * 0.3,
                        0.0, 0.02, 0.0);
            }
            this.setPos(this.position().add(this.getDeltaMovement()));
            return;
        }

        Vec3 start = this.position();
        Vec3 velocity = this.getDeltaMovement();
        if (velocity.lengthSqr() == 0.0) {
            this.discard();
            return;
        }
        Vec3 end = start.add(velocity);
        if (!this.breakBlocks(level, start, velocity)) {
            this.discard();
            return;
        }

        AABB sweep = this.getBoundingBox().expandTowards(velocity).inflate(0.1);
        for (Entity target : level.getEntities(this, sweep, entity -> entity.isAlive() && !entity.getUUID().equals(this.owner) && !this.hit.contains(entity.getId()))) {
            this.hit.add(target.getId());
            target.hurtServer(level, this.damageSources().onFire(), 6.0f);
            target.igniteForSeconds(5);
        }

        this.setPos(end);
        this.travelled += velocity.length();
        if (this.travelled >= MAX_DISTANCE) {
            this.discard();
        }
    }

    private boolean breakBlocks(ServerLevel level, Vec3 start, Vec3 velocity) {
        int steps = Math.max(1, (int) Math.ceil(velocity.length() / 0.1));
        Set<BlockPos> path = new LinkedHashSet<>();
        for (int i = 1; i <= steps; i++) {
            path.add(BlockPos.containing(start.add(velocity.scale((double) i / steps))));
        }
        for (BlockPos pos : path) {
            BlockState state = level.getBlockState(pos);
            if (state.isAir() || state.getBlock() instanceof LiquidBlock) continue;
            if (state.getDestroySpeed(level, pos) < 0) return false;
            level.destroyBlock(pos, true, this);
        }
        return true;
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        this.travelled = input.getDoubleOr("Travelled", 0.0);
        this.owner = input.read("Owner", UUIDUtil.CODEC).orElse(null);
        this.hit.clear();
        input.getIntArray("HitEntities").ifPresent(ids -> {
            for (int id : ids) this.hit.add(id);
        });
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        output.putDouble("Travelled", this.travelled);
        output.storeNullable("Owner", UUIDUtil.CODEC, this.owner);
        output.putIntArray("HitEntities", this.hit.stream().mapToInt(Integer::intValue).toArray());
    }
}
