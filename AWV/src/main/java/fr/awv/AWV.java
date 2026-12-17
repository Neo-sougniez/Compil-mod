package fr.awv;
import net.minecraft.world.item.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.level.Level;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.phys.Vec3;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.registries.*;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.registries.Registries;
import java.util.*;
@Mod("awv") public class AWV {
 public static final DeferredRegister<Item> ITEMS=DeferredRegister.create(ForgeRegistries.ITEMS,"awv");
 public static final DeferredRegister<EntityType<?>> ENTITIES=DeferredRegister.create(ForgeRegistries.ENTITY_TYPES,"awv");
 public static final DeferredRegister<CreativeModeTab> TABS=DeferredRegister.create(Registries.CREATIVE_MODE_TAB,"awv");
 public static final String[] VEH={"tank","jeep","helicopter","fighter","patrol_boat","drone"};
 public static final String[] GUN={"pistol","smg","rifle","shotgun","sniper","guided_launcher"};
 public static final List<RegistryObject<Item>> VEH_ITEMS=new ArrayList<>(), GUN_ITEMS=new ArrayList<>();
 public static final RegistryObject<Item> AMMO=ITEMS.register("ammo",()->new Item(new Item.Properties().stacksTo(64)));
 public static final RegistryObject<Item> CONTROL=ITEMS.register("controller",()->new Controller());
 public static final RegistryObject<EntityType<Vehicle>> VEHICLE=ENTITIES.register("vehicle",()->EntityType.Builder.<Vehicle>of(Vehicle::new,MobCategory.MISC).sized(1.8f,1.3f).clientTrackingRange(10).updateInterval(1).build("awv:vehicle"));
 static {for(int i=0;i<VEH.length;i++){final int k=i;VEH_ITEMS.add(ITEMS.register(VEH[i],()->new VehicleItem(k)));}for(int i=0;i<GUN.length;i++){final int k=i;GUN_ITEMS.add(ITEMS.register(GUN[i],()->new Gun(k)));}}
 public AWV(){IEventBus b=FMLJavaModLoadingContext.get().getModEventBus();ITEMS.register(b);ENTITIES.register(b);TABS.register(b);MinecraftForge.EVENT_BUS.addListener(this::tick);}
 public static final RegistryObject<CreativeModeTab> TAB=TABS.register("main",()->CreativeModeTab.builder().title(Component.literal("Advanced Warfare & Vehicles")).icon(()->new ItemStack(VEH_ITEMS.get(0).get())).displayItems((p,o)->{VEH_ITEMS.forEach(x->o.accept(x.get()));GUN_ITEMS.forEach(x->o.accept(x.get()));o.accept(AMMO.get());o.accept(CONTROL.get());}).build());
 static boolean ammo(Player p){if(p.getAbilities().instabuild)return true;for(int i=0;i<p.getInventory().getContainerSize();i++){ItemStack s=p.getInventory().getItem(i);if(s.is(AMMO.get())){s.shrink(1);return true;}}p.displayClientMessage(Component.literal("Munitions manquantes"),true);return false;}
 static Arrow shot(Player p,Vec3 pos,Vec3 dir,double damage,float speed){Arrow a=new Arrow(p.level(),p);a.setPos(pos.x,pos.y,pos.z);a.setBaseDamage(damage);a.pickup=net.minecraft.world.entity.projectile.AbstractArrow.Pickup.DISALLOWED;a.shoot(dir.x,dir.y,dir.z,speed,0.5f);p.level().addFreshEntity(a);return a;}
 static class VehicleItem extends Item{final int kind;VehicleItem(int k){super(new Properties().stacksTo(1));kind=k;}public InteractionResult useOn(UseOnContext c){if(!c.getLevel().isClientSide){Vehicle v=VEHICLE.get().create(c.getLevel());if(v==null)return InteractionResult.FAIL;var b=c.getClickedPos().relative(c.getClickedFace());v.setPos(b.getX()+.5,b.getY(),b.getZ()+.5);v.kind(kind);if(c.getPlayer()!=null)v.setYRot(c.getPlayer().getYRot());if(!c.getLevel().noCollision(v))return InteractionResult.FAIL;c.getLevel().addFreshEntity(v);if(c.getPlayer()!=null&&!c.getPlayer().getAbilities().instabuild)c.getItemInHand().shrink(1);}return InteractionResult.sidedSuccess(c.getLevel().isClientSide);}}
 static class Gun extends Item{final int kind;Gun(int k){super(new Properties().stacksTo(1));kind=k;}public InteractionResultHolder<ItemStack> use(Level l,Player p,InteractionHand h){ItemStack s=p.getItemInHand(h);if(!l.isClientSide&&ammo(p)){Arrow a=shot(p,p.getEyePosition(),p.getLookAngle(),new double[]{2,2,3,2,5,4}[kind],2f);if(kind==5){a.getPersistentData().putUUID("awvGuide",p.getUUID());a.setNoGravity(true);}p.getCooldowns().addCooldown(this,new int[]{10,4,6,18,24,35}[kind]);}return InteractionResultHolder.sidedSuccess(s,l.isClientSide);}}
 static class Controller extends Item{Controller(){super(new Properties().stacksTo(1));}public InteractionResultHolder<ItemStack> use(Level l,Player p,InteractionHand h){if(!l.isClientSide){if(p.getVehicle() instanceof Vehicle mounted){mounted.fire(p);return InteractionResultHolder.sidedSuccess(p.getItemInHand(h),false);}Vehicle v=l.getEntitiesOfClass(Vehicle.class,p.getBoundingBox().inflate(32),x->x.kind()==5).stream().min(Comparator.comparingDouble(x->x.distanceToSqr(p))).orElse(null);if(v!=null){if(p.isShiftKeyDown())v.remote=null;else if(p.getUUID().equals(v.remote)){if(ammo(p))shot(p,v.position().add(0,0.7,0),p.getLookAngle(),2,2);}else v.remote=p.getUUID();p.displayClientMessage(Component.literal("Drone: "+(v.remote==null?"déconnecté":"connecté")),true);}}return InteractionResultHolder.sidedSuccess(p.getItemInHand(h),l.isClientSide);}}
 void tick(TickEvent.LevelTickEvent e){if(e.phase!=TickEvent.Phase.END||!(e.level instanceof ServerLevel l))return;for(Entity en:l.getAllEntities())if(en instanceof Arrow a&&a.getPersistentData().hasUUID("awvGuide")){if(a.tickCount>80||a.onGround()){a.getPersistentData().remove("awvGuide");a.setNoGravity(false);continue;}Player p=l.getPlayerByUUID(a.getPersistentData().getUUID("awvGuide"));if(p!=null)a.setDeltaMovement(p.getLookAngle().scale(1.3));}}
}
