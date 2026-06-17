package net.acnotaname.armored.index;

import com.tterrag.registrate.builders.EntityBuilder;
import com.tterrag.registrate.util.entry.EntityEntry;
import com.tterrag.registrate.util.nullness.NonNullConsumer;
import dev.simulated_team.simulated.registrate.SimulatedRegistrate;
import net.acnotaname.armored.CreateArmored;
import net.acnotaname.armored.content.energies.LaserProjectile;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import rbasamoyai.createbigcannons.CreateBigCannons;
import rbasamoyai.createbigcannons.index.CBCMunitionPropertiesHandlers;
import rbasamoyai.createbigcannons.multiloader.EntityTypeConfigurator;
import rbasamoyai.createbigcannons.munitions.big_cannon.AbstractBigCannonProjectile;
import rbasamoyai.createbigcannons.munitions.big_cannon.BigCannonProjectileRenderer;
import rbasamoyai.createbigcannons.munitions.config.MunitionPropertiesHandler;
import rbasamoyai.createbigcannons.munitions.config.PropertiesTypeHandler;
import rbasamoyai.ritchiesprojectilelib.RPLTags;

import java.util.function.Consumer;

public class ArmoredEntities
{
    private static final SimulatedRegistrate REGISTRATE = CreateArmored.getRegistrate();

    public static final EntityEntry<LaserProjectile> LASER_PROJECTILE = cannonProjectile("laser_projectile", LaserProjectile::new, CBCMunitionPropertiesHandlers.INERT_BIG_CANNON_PROJECTILE);

    private static <T extends AbstractBigCannonProjectile> EntityEntry<T> cannonProjectile(String id, EntityType.EntityFactory<T> factory, PropertiesTypeHandler<EntityType<?>, ?> handler)
    {
        return ((EntityBuilder) REGISTRATE.entity(id, factory, MobCategory.MISC).properties(cannonProperties()).renderer(() -> BigCannonProjectileRenderer::new).tag(new TagKey[]{RPLTags.PRECISE_MOTION}).onRegister((type) -> MunitionPropertiesHandler.registerProjectileHandler((EntityType<T>) type, handler))).register();
    }

    private static <T> NonNullConsumer<T> cannonProperties()
    {
        return configure((c) -> c.size(0.8F, 0.8F).fireImmune().updateInterval(1).updateVelocity(false).trackingRange(16));
    }

    private static <T> NonNullConsumer<T> configure(Consumer<EntityTypeConfigurator> cons)
    {
        return (b) -> cons.accept(EntityTypeConfigurator.of(b));
    }

    public static void register()
    {
        //
    }
}
