package fr.awv;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.phys.Vec3;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.*;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.chat.Component;
import net.minecraftforge.network.NetworkHooks;
import java.util.UUID;
public class Vehicle extends Entity {
 static final EntityDataAccessor<Integer> KIND=SynchedEntityData.defineId(Vehicle.class,EntityDataSerializers.INT);
 static final EntityDataAccessor<Integer> FUEL=SynchedEntityData.defineId(Vehicle.class,EntityDataSerializers.INT);
 int hp=100; UUID remote; int cooldown;
 public Vehicle(EntityType<? extends Vehicle> t,Level l){super(t,l);}
 protected void defineSynchedData(){entityData.define(KIND,0);entityData.define(FUEL,0);}
 public int kind(){return entityData.get(KIND);} public void kind(int k){entityData.set(KIND,Math.max(0,Math.min(5,k)));}
 protected void readAdditionalSaveData(CompoundTag n){kind(n.getInt("Kind"));entityData.set(FUEL,n.getInt("Fuel"));hp=n.contains("HP")?n.getInt("HP"):100;}
 protected void addAdditionalSaveData(CompoundTag n){n.putInt("Kind",kind());n.putInt("Fuel",entityData.get(FUEL));n.putInt("HP",hp);}
 public Packet<ClientGamePacketListener> getAddEntityPacket(){return NetworkHooks.getEntitySpawningPacket(this);}
 public boolean isPickable(){return true;} public boolean isPushable(){return true;} public double getPassengersRidingOffset(){return .65;}
 public InteractionResult interact(Player p,InteractionHand h){ItemStack s=p.getItemInHand(h);if(!level().isClientSide){int f=s.is(Items.COAL)||s.is(Items.CHARCOAL)?2400:s.is(Items.COAL_BLOCK)?24000:s.is(Items.LAVA_BUCKET)?36000:0;if(s.is(AWV.CONTROL.get())&&getFirstPassenger()==p){fire(p);}else if(f>0){entityData.set(FUEL,Math.min(72000,entityData.get(FUEL)+f));if(!p.getAbilities().instabuild){boolean lava=s.is(Items.LAVA_BUCKET);s.shrink(1);if(lava)p.getInventory().placeItemBackInInventory(new ItemStack(Items.BUCKET));}p.displayClientMessage(Component.literal("Carburant: "+entityData.get(FUEL)/20+" s"),true);}else if(p.isShiftKeyDown()&&s.isEmpty()){spawnAtLocation(AWV.VEH_ITEMS.get(kind()).get());discard();}else if(kind()!=5)p.startRiding(this);}return InteractionResult.sidedSuccess(level().isClientSide);}
 public boolean hurt(DamageSource s,float a){if(!level().isClientSide){hp-=Math.max(1,(int)a);if(hp<=0)discard();}return true;}
 public void fire(Player p){if(level().isClientSide||getFirstPassenger()!=p||cooldown>0)return;if(!AWV.ammo(p))return;Vec3 dir=p.getLookAngle();AWV.shot(p,position().add(0,1.4,0).add(dir.scale(1.6)),dir,kind()==0?6:3,2f);cooldown=kind()==0?30:10;}
 public void tick(){super.tick();if(level().isClientSide)return;if(cooldown>0)cooldown--;Player p=getFirstPassenger() instanceof Player x?x:remote==null?null:level().getPlayerByUUID(remote);if(p!=null&&p.distanceToSqr(this)>4096&&remote!=null){remote=null;p=null;}int f=entityData.get(FUEL);boolean air=kind()==2||kind()==3||kind()==5;Vec3 vel=getDeltaMovement();if(p!=null&&(f>0||p.getAbilities().instabuild)){setYRot(p.getYRot());Vec3 look=p.getLookAngle();double forward=remote!=null?0.65:p.zza;double speed=new double[]{.24,.45,.48,.75,.38,.35}[kind()];Vec3 d=air?look:new Vec3(look.x,0,look.z).normalize();vel=d.scale(forward*speed);if(!air)vel=vel.add(0,kind()==4&&isInWater()?.05:Math.max(-.5,getDeltaMovement().y-.08),0);if(Math.abs(forward)>.01&&!p.getAbilities().instabuild)entityData.set(FUEL,f-1);if(tickCount%20==0)p.displayClientMessage(Component.literal("Carburant: "+f/20+" s | Blindage: "+hp),true);}else vel=new Vec3(0,kind()==4&&isInWater()?.03:Math.max(-.5,vel.y-.08),0);setDeltaMovement(vel);move(MoverType.SELF,vel);}
}
