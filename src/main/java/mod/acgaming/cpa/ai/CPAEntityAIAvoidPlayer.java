package mod.acgaming.cpa.ai;

import com.google.common.base.Predicate;
import com.google.common.base.Predicates;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.RandomPositionGenerator;
import net.minecraft.pathfinding.Path;
import net.minecraft.pathfinding.PathNavigate;
import net.minecraft.util.math.Vec3d;

import java.util.List;

public class CPAEntityAIAvoidPlayer<T extends Entity> extends EntityAIBase
{
    private final Predicate<Entity> canBeSeenSelector;
    private final double farSpeed;
    private final double nearSpeed;
    private final float farRadius;
    private final float nearRadius;
    private final PathNavigate navigation;
    private final Class<T> classToAvoid;
    private final Predicate<? super T> avoidTargetSelector;
    protected EntityLiving entity;
    protected T closestLivingEntity;
    private Path path;

    public CPAEntityAIAvoidPlayer(EntityLiving entity, Class<T> classToAvoid, float farRadius, float nearRadius, double farSpeed, double nearSpeed)
    {
        this(entity, classToAvoid, Predicates.alwaysTrue(), farRadius, nearRadius, farSpeed, nearSpeed);
    }

    public CPAEntityAIAvoidPlayer(EntityLiving entity, Class<T> classToAvoid, Predicate<? super T> avoidTargetSelector, float farRadius, float nearRadius, double farSpeed, double nearSpeed)
    {
        this.canBeSeenSelector = selEntity -> selEntity.isEntityAlive() && CPAEntityAIAvoidPlayer.this.entity.getEntitySenses().canSee(selEntity);
        this.entity = entity;
        this.classToAvoid = classToAvoid;
        this.avoidTargetSelector = avoidTargetSelector;
        this.farRadius = farRadius;
        this.nearRadius = nearRadius;
        this.farSpeed = farSpeed;
        this.nearSpeed = nearSpeed;
        this.navigation = entity.getNavigator();
        this.setMutexBits(1);
    }

    @Override
    public boolean shouldExecute()
    {
        if (!this.entity.getEntityData().getBoolean("CustomAvoidPlayer"))
        {
            return false;
        }
        List<T> list = this.entity.world.getEntitiesWithinAABB(this.classToAvoid, this.entity.getEntityBoundingBox().grow(this.farRadius, 3.0D, this.farRadius), Predicates.and(this.canBeSeenSelector, this.avoidTargetSelector));
        if (list.isEmpty())
        {
            return false;
        }
        else
        {
            this.closestLivingEntity = list.get(0);
            Vec3d vec3d;
            if (this.entity instanceof EntityCreature)
            {
                vec3d = RandomPositionGenerator.findRandomTargetBlockAwayFrom((EntityCreature) this.entity, 16, 7, new Vec3d(this.closestLivingEntity.posX, this.closestLivingEntity.posY, this.closestLivingEntity.posZ));
            }
            else
            {
                vec3d = CPARandomLivingPosGenerator.findRandomTargetBlockAwayFrom(this.entity, 16, 7, new Vec3d(this.closestLivingEntity.posX, this.closestLivingEntity.posY, this.closestLivingEntity.posZ));
            }
            if (vec3d == null)
            {
                return false;
            }
            else if (this.closestLivingEntity.getDistanceSq(vec3d.x, vec3d.y, vec3d.z) < this.closestLivingEntity.getDistanceSq(this.entity))
            {
                return false;
            }
            else
            {
                this.path = this.navigation.getPathToXYZ(vec3d.x, vec3d.y, vec3d.z);
                return this.path != null;
            }
        }
    }

    @Override
    public boolean shouldContinueExecuting()
    {
        return !this.navigation.noPath() && this.entity.getEntityData().getBoolean("CustomAvoidPlayer");
    }

    @Override
    public void startExecuting()
    {
        this.navigation.setPath(this.path, this.farSpeed);
    }

    @Override
    public void resetTask()
    {
        this.closestLivingEntity = null;
    }

    @Override
    public void updateTask()
    {
        if (this.entity.getDistanceSq(this.closestLivingEntity) <= this.nearRadius * this.nearRadius)
        {
            this.entity.getNavigator().setSpeed(this.nearSpeed);
        }
        else
        {
            this.entity.getNavigator().setSpeed(this.farSpeed);
        }
    }
}
