package net.acnotaname.armored.index;

import com.tterrag.registrate.util.entry.EntityEntry;
import com.tterrag.registrate.util.nullness.NonNullConsumer;
import dev.simulated_team.simulated.registrate.SimulatedRegistrate;
import net.acnotaname.armored.CreateArmored;
import net.acnotaname.armored.content.energies.laser.munitions.LaserProjectile;
import net.acnotaname.armored.content.energies.laser.munitions.LightWaveProjectile;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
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

    public static final EntityEntry<LaserProjectile> LASER_PROJECTILE = cannonProjectile("laser_projectile", LaserProjectile::new, ArmoredMunitionProperties.LASER_PROJECTILE);
    public static final EntityEntry<LightWaveProjectile> LIGHT_WAVE_PROJECTILE = cannonProjectile("light_wave_projectile", LightWaveProjectile::new, ArmoredMunitionProperties.LASER_PROJECTILE);

    private static <T extends AbstractBigCannonProjectile> EntityEntry<T> cannonProjectile(String id, EntityType.EntityFactory<T> factory, PropertiesTypeHandler<EntityType<?>, ?> handler)
    {
        return REGISTRATE.entity(id, factory, MobCategory.MISC).properties(cannonProperties()).renderer(() -> BigCannonProjectileRenderer::new).tag(RPLTags.PRECISE_MOTION)
                .onRegister((type) -> MunitionPropertiesHandler.registerProjectileHandler(type, handler)).register();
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
