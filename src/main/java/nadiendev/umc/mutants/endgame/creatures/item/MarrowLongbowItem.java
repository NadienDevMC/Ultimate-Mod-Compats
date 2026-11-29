package nadiendev.umc.mutants.endgame.creatures.item;

import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Unit;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/**
 * Marrow Longbow (Mutant Skeleton): arrows fly faster and hit 50% harder, and a fully drawn shot looses a volley of three
 * like the mutant skeleton's multishot (the two extra arrows cannot be picked up).
 */
public class MarrowLongbowItem extends BowItem {

    public static final double DAMAGE_MULTIPLIER = 1.5;
    private static final float SPREAD = 7.0F;

    public MarrowLongbowItem(Properties properties) {
        super(properties);
    }

    @Override
    protected void shoot(ServerLevel level, LivingEntity shooter, InteractionHand hand, ItemStack weapon, List<ItemStack> projectiles,
            float velocity, float inaccuracy, boolean crit, @Nullable LivingEntity target) {
        List<ItemStack> volley = projectiles;
        if (crit && !projectiles.isEmpty()) {
            volley = new ArrayList<>(projectiles);
            for (int i = 0; i < 2; i++) {
                ItemStack extra = projectiles.get(0).copyWithCount(1);
                extra.set(DataComponents.INTANGIBLE_PROJECTILE, Unit.INSTANCE);
                volley.add(extra);
            }
        }
        super.shoot(level, shooter, hand, weapon, volley, velocity * 1.1F, inaccuracy * 0.5F, crit, target);
    }

    @Override
    protected void shootProjectile(LivingEntity shooter, Projectile projectile, int index, float velocity, float inaccuracy, float angle,
            @Nullable LivingEntity target) {
        float offset = index == 0 ? 0.0F : (index % 2 == 1 ? -SPREAD : SPREAD) * ((index + 1) / 2);
        super.shootProjectile(shooter, projectile, index, velocity, inaccuracy, angle + offset, target);
    }

    @Override
    protected Projectile createProjectile(Level level, LivingEntity shooter, ItemStack weapon, ItemStack ammo, boolean crit) {
        Projectile projectile = super.createProjectile(level, shooter, weapon, ammo, crit);
        if (projectile instanceof AbstractArrow arrow) {
            arrow.setBaseDamage(arrow.getBaseDamage() * DAMAGE_MULTIPLIER);
        }
        return projectile;
    }

    @Override
    public boolean isValidRepairItem(ItemStack stack, ItemStack repair) {
        return repair.is(Items.NETHERITE_INGOT);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        EndgamePowers.tooltip(this, tooltip);
    }
}
