package fr.awv;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
@Mod.EventBusSubscriber(modid="awv",bus=Mod.EventBusSubscriber.Bus.MOD,value=Dist.CLIENT)
public class Client {
 @SubscribeEvent public static void register(EntityRenderersEvent.RegisterRenderers e){e.registerEntityRenderer(AWV.VEHICLE.get(),Renderer::new);}
 static class Renderer extends EntityRenderer<Vehicle>{final net.minecraft.client.renderer.entity.ItemRenderer items;Renderer(EntityRendererProvider.Context c){super(c);items=c.getItemRenderer();shadowRadius=.8f;}
 public ResourceLocation getTextureLocation(Vehicle v){return new ResourceLocation("awv","textures/item/metal.png");}
 public void render(Vehicle v,float yaw,float partial,PoseStack p,MultiBufferSource b,int light){p.pushPose();p.translate(0,.65,0);p.mulPose(Axis.YP.rotationDegrees(-yaw));p.scale(2.2f,2.2f,2.2f);items.renderStatic(new ItemStack(AWV.VEH_ITEMS.get(v.kind()).get()),ItemDisplayContext.FIXED,light,OverlayTexture.NO_OVERLAY,p,b,v.level(),v.getId());p.popPose();super.render(v,yaw,partial,p,b,light);}}
}
