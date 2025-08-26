package mod.acgaming.cpa.config;

import net.minecraftforge.common.config.Config;
import net.minecraftforge.common.config.ConfigManager;
import net.minecraftforge.fml.client.event.ConfigChangedEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.util.Map;
import mod.acgaming.cpa.CustomPlayerAvoidance;

@Config(modid = CustomPlayerAvoidance.MOD_ID)
public class CPAConfig
{
    private static final Map<String, MobConfig> MOB_CONFIG_MAP = new Object2ObjectOpenHashMap<>();

    @Config.Name("Avoid Player Mob List")
    @Config.Comment
        ({
            "List of mobs to apply avoidance AI on",
            "Format: modid:entity,spawnWithTag,farRadius,nearRadius,farSpeed,nearSpeed",
            "Example: minecraft:pig,true,10,5,1.0,1.5"
        })
    public static String[] mobList = new String[] {};

    @Config.Name("Tick Rate")
    @Config.Comment("Update rate for setting AI tasks in ticks")
    public static int tickRate = 40;

    public static void syncConfig()
    {
        MOB_CONFIG_MAP.clear();
        for (String entry : mobList)
        {
            try
            {
                String[] parts = entry.split(",");
                if (parts.length != 6)
                {
                    CustomPlayerAvoidance.LOGGER.error("Invalid config entry: {}", entry);
                    continue;
                }
                String mobName = parts[0].trim();
                boolean spawnWithTag = Boolean.parseBoolean(parts[1].trim());
                int farRadius = Integer.parseInt(parts[2].trim());
                int nearRadius = Integer.parseInt(parts[3].trim());
                float farSpeed = Float.parseFloat(parts[4].trim());
                float nearSpeed = Float.parseFloat(parts[5].trim());
                MOB_CONFIG_MAP.put(mobName, new MobConfig(spawnWithTag, farRadius, nearRadius, farSpeed, nearSpeed));
            }
            catch (Exception e)
            {
                CustomPlayerAvoidance.LOGGER.error("Error parsing config entry: {} - {}", entry, e.getMessage());
            }
        }
    }

    public static MobConfig getMobConfig(String entityId)
    {
        return MOB_CONFIG_MAP.get(entityId);
    }

    public static class MobConfig
    {
        public boolean spawnWithTag;
        public int farRadius;
        public int nearRadius;
        public float farSpeed;
        public float nearSpeed;

        public MobConfig(boolean spawnWithTag, int farRadius, int nearRadius, float farSpeed, float nearSpeed)
        {
            this.spawnWithTag = spawnWithTag;
            this.farRadius = farRadius;
            this.nearRadius = nearRadius;
            this.farSpeed = farSpeed;
            this.nearSpeed = nearSpeed;
        }
    }

    @Mod.EventBusSubscriber(modid = CustomPlayerAvoidance.MOD_ID)
    public static class EventHandler
    {
        @SubscribeEvent
        public static void onConfigChanged(ConfigChangedEvent.OnConfigChangedEvent event)
        {
            if (event.getModID().equals(CustomPlayerAvoidance.MOD_ID))
            {
                ConfigManager.sync(CustomPlayerAvoidance.MOD_ID, Config.Type.INSTANCE);
                syncConfig();
            }
        }
    }
}
