package mod.acgaming.cpa;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAITasks;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.EntityRegistry;

import mod.acgaming.cpa.ai.CPAEntityAIAvoidPlayer;
import mod.acgaming.cpa.config.CPAConfig;

@Mod.EventBusSubscriber(modid = CustomPlayerAvoidance.MOD_ID)
@Mod(modid = CustomPlayerAvoidance.MOD_ID, name = CustomPlayerAvoidance.NAME, version = CustomPlayerAvoidance.VERSION, acceptedMinecraftVersions = CustomPlayerAvoidance.ACCEPTED_VERSIONS)
public class CustomPlayerAvoidance
{
    public static final String MOD_ID = Tags.MOD_ID;
    public static final String NAME = Tags.NAME;
    public static final String VERSION = Tags.VERSION;
    public static final String ACCEPTED_VERSIONS = "[1.12.2]";
    public static final Logger LOGGER = LogManager.getLogger(NAME);

    @SubscribeEvent
    public static void onEntityJoinWorld(EntityJoinWorldEvent event)
    {
        if (event.getWorld().isRemote || !(event.getEntity() instanceof EntityLiving)) return;
        EntityLiving entity = (EntityLiving) event.getEntity();
        String entityId = EntityRegistry.getEntry(entity.getClass()).getRegistryName().toString();
        CPAConfig.MobConfig mobConfig = CPAConfig.getMobConfig(entityId);
        if (mobConfig == null) return;
        boolean hasAvoidTag = hasAvoidanceTag(entity);
        if (mobConfig.spawnWithTag || hasAvoidTag)
        {
            addAvoidanceTask(entity, mobConfig);
            if (mobConfig.spawnWithTag && !hasAvoidTag)
            {
                setAvoidanceTag(entity);
            }
        }
    }

    @SubscribeEvent
    public static void onLivingUpdate(LivingEvent.LivingUpdateEvent event)
    {
        if (event.getEntity().getEntityWorld().isRemote || !(event.getEntity() instanceof EntityLiving) || event.getEntity().getEntityWorld().getWorldTime() % CPAConfig.tickRate != 0) return;
        EntityLiving entity = (EntityLiving) event.getEntity();
        String entityId = EntityRegistry.getEntry(entity.getClass()).getRegistryName().toString();
        CPAConfig.MobConfig mobConfig = CPAConfig.getMobConfig(entityId);
        if (mobConfig == null || mobConfig.spawnWithTag) return;
        boolean hasAvoidTag = hasAvoidanceTag(entity);
        boolean hasAvoidTask = hasAvoidanceTask(entity);
        if (hasAvoidTag && !hasAvoidTask) addAvoidanceTask(entity, mobConfig);
    }

    private static boolean hasAvoidanceTag(EntityLiving entity)
    {
        return entity.getEntityData().getBoolean("CustomAvoidPlayer");
    }

    private static void setAvoidanceTag(EntityLiving entity)
    {
        entity.getEntityData().setBoolean("CustomAvoidPlayer", true);
    }

    private static boolean hasAvoidanceTask(EntityLiving entity)
    {
        for (EntityAITasks.EntityAITaskEntry task : entity.tasks.taskEntries)
        {
            if (task.action instanceof CPAEntityAIAvoidPlayer) return true;
        }
        return false;
    }

    private static void addAvoidanceTask(EntityLiving entity, CPAConfig.MobConfig mobConfig)
    {
        EntityAIBase avoidAI = new CPAEntityAIAvoidPlayer<>(entity, EntityPlayer.class, mobConfig.farRadius, mobConfig.nearRadius, mobConfig.farSpeed, mobConfig.nearSpeed);
        entity.tasks.addTask(0, avoidAI);
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event)
    {
        CPAConfig.syncConfig();
    }
}
