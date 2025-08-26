package mod.acgaming.cpa.ai;

import javax.annotation.Nullable;

import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLiving;
import net.minecraft.pathfinding.PathNavigate;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

import java.util.Random;

// Stripped RandomPositionGenerator to work with EntityLiving
public class CPARandomLivingPosGenerator
{
    private static Vec3d staticVector = Vec3d.ZERO;

    @Nullable
    public static Vec3d findRandomTargetBlockAwayFrom(EntityLiving entityLiving, int xz, int y, Vec3d targetVec3)
    {
        staticVector = (new Vec3d(entityLiving.posX, entityLiving.posY, entityLiving.posZ)).subtract(targetVec3);
        return findRandomTargetBlock(entityLiving, xz, y, staticVector);
    }

    @Nullable
    private static Vec3d findRandomTargetBlock(EntityLiving entityLiving, int xz, int y, @Nullable Vec3d targetVec3)
    {
        return generateRandomPos(entityLiving, xz, y, targetVec3, true);
    }

    @Nullable
    private static Vec3d generateRandomPos(EntityLiving entityLiving, int p_191379_1_, int p_191379_2_, @Nullable Vec3d p_191379_3_, boolean p_191379_4_)
    {
        PathNavigate pathnavigate = entityLiving.getNavigator();
        Random random = entityLiving.getRNG();
        boolean flag1 = false;
        float f = -99999.0F;
        int k1 = 0;
        int i = 0;
        int j = 0;
        for (int k = 0; k < 10; ++k)
        {
            int l = random.nextInt(2 * p_191379_1_ + 1) - p_191379_1_;
            int i1 = random.nextInt(2 * p_191379_2_ + 1) - p_191379_2_;
            int j1 = random.nextInt(2 * p_191379_1_ + 1) - p_191379_1_;
            if (p_191379_3_ == null || (double) l * p_191379_3_.x + (double) j1 * p_191379_3_.z >= 0.0D)
            {
                BlockPos blockpos1 = new BlockPos((double) l + entityLiving.posX, (double) i1 + entityLiving.posY, (double) j1 + entityLiving.posZ);
                if (pathnavigate.canEntityStandOnPos(blockpos1))
                {
                    if (!p_191379_4_)
                    {
                        blockpos1 = moveAboveSolid(blockpos1, entityLiving);
                        if (isWaterDestination(blockpos1, entityLiving))
                        {
                            continue;
                        }
                    }
                    float f1 = 0.0F;
                    if (f1 > f)
                    {
                        f = f1;
                        k1 = l;
                        i = i1;
                        j = j1;
                        flag1 = true;
                    }
                }
            }
        }
        if (flag1)
        {
            return new Vec3d((double) k1 + entityLiving.posX, (double) i + entityLiving.posY, (double) j + entityLiving.posZ);
        }
        else
        {
            return null;
        }
    }

    private static BlockPos moveAboveSolid(BlockPos pos, EntityLiving entityLiving)
    {
        if (!entityLiving.world.getBlockState(pos).getMaterial().isSolid())
        {
            return pos;
        }
        else
        {
            BlockPos blockpos;
            for (blockpos = pos.up(); blockpos.getY() < entityLiving.world.getHeight() && entityLiving.world.getBlockState(blockpos).getMaterial().isSolid(); blockpos = blockpos.up())
            {
            }
            return blockpos;
        }
    }

    private static boolean isWaterDestination(BlockPos pos, EntityLiving entityLiving)
    {
        return entityLiving.world.getBlockState(pos).getMaterial() == Material.WATER;
    }
}
