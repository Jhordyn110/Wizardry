package wizardry;

import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.model.animal.equine.*;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.world.entity.animal.equine.Horse;
import net.minecraft.client.renderer.entity.state.HorseRenderState;
import net.minecraft.client.renderer.entity.state.WolfRenderState;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.animal.golem.IronGolemModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.IronGolemRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@Mod(value="ebwizardry",dist=Dist.CLIENT)
public final class SummonRenderers {
    private static final Identifier WOLF_SKIN=Magic.id("textures/entity/spirit_wolf.png");
    private static final Identifier HORSE_SKIN=Magic.id("textures/entity/spirit_horse.png");
    private static final Identifier GOLEM_SKIN=Magic.id("textures/entity/spectral_golem.png");
    private static final Identifier ICE=Magic.id("textures/entity/ice_wraith.png");
    private static final Identifier TEXTURE=Magic.id("textures/entity/lightning_wraith.png");
    private static final ModelLayerLocation GIANT=new ModelLayerLocation(Magic.id("ice_giant"),"main");
    private static final ModelLayerLocation PHOENIX=new ModelLayerLocation(Magic.id("phoenix"),"main");
    private static final Identifier GIANT_SKIN=Magic.id("textures/entity/ice_giant.png");
    private static final Identifier PHOENIX_SKIN=Magic.id("textures/entity/phoenix.png");

    private static final class Bird extends EntityModel<LivingEntityRenderState> {
        private final ModelPart neck,body,tail,feathers,left,right;
        Bird(ModelPart root) {
            super(root);
            neck=root.getChild("neck");
            body=root.getChild("body");
            tail=body.getChild("tail");
            feathers=tail.getChild("tailFeathers");
            left=body.getChild("leftWing");
            right=body.getChild("rightWing");
        }
        @Override public void setupAnim(LivingEntityRenderState state) {
            super.setupAnim(state);
            neck.xRot=(float)Math.toRadians(state.xRot);
            neck.yRot=(float)Math.toRadians(state.yRot);
            body.xRot=.3f+(float)Math.cos(state.ageInTicks*.1f)*.15f;
            tail.xRot=body.xRot*1.1f;
            feathers.xRot=body.xRot*1.2f;
            right.yRot=(float)(Math.cos(state.ageInTicks*.3f)*Math.PI*.15);
            left.yRot=-right.yRot;
        }
    }
    private static final class PhoenixRenderer extends MobRenderer<Phoenix,LivingEntityRenderState,Bird> {
        PhoenixRenderer(EntityRendererProvider.Context context) { super(context,new Bird(context.bakeLayer(PHOENIX)),1); }
        @Override public LivingEntityRenderState createRenderState() { return new LivingEntityRenderState(); }
        @Override public Identifier getTextureLocation(LivingEntityRenderState state) { return PHOENIX_SKIN; }
        @Override protected int getBlockLightLevel(Phoenix entity,BlockPos pos) { return 15; }
    }
    private static final class GiantRenderer extends MobRenderer<IceGiant,IronGolemRenderState,IronGolemModel> {
        GiantRenderer(EntityRendererProvider.Context context) { super(context,new IronGolemModel(context.bakeLayer(GIANT)),.5f); }
        @Override public IronGolemRenderState createRenderState() { return new IronGolemRenderState(); }
        @Override public Identifier getTextureLocation(IronGolemRenderState state) { return GIANT_SKIN; }
        @Override public void extractRenderState(IceGiant giant,IronGolemRenderState state,float partialTicks) {
            super.extractRenderState(giant,state,partialTicks);
            state.attackTicksRemaining=Math.max(0,giant.getAttackAnimationTick()-partialTicks);
        }
    }
    public SummonRenderers(IEventBus bus) {
        MageRenderer.install(bus);
        bus.addListener((EntityRenderersEvent.RegisterLayerDefinitions e)->{
            e.registerLayerDefinition(RemnantRenderer.LAYER,RemnantRenderer::layer);
            e.registerLayerDefinition(GIANT,SummonLayers::ice_giant);
            e.registerLayerDefinition(PHOENIX,SummonLayers::phoenix);
        });
        bus.addListener((EntityRenderersEvent.RegisterRenderers e)->{
            e.registerEntityRenderer(Remnant.TYPE.get(),RemnantRenderer::new);
            e.registerEntityRenderer(Minions.MAGIC_SLIME.get(),SlimeRenderer::new);
            e.registerEntityRenderer(Minions.ZOMBIE_MINION.get(),ZombieRenderer::new);
            e.registerEntityRenderer(Minions.HUSK_MINION.get(),HuskRenderer::new);
            e.registerEntityRenderer(Minions.SKELETON_MINION.get(),SkeletonRenderer::new);
            e.registerEntityRenderer(Minions.STRAY_MINION.get(),StrayRenderer::new);
            e.registerEntityRenderer(Minions.WITHER_SKELETON_MINION.get(),WitherSkeletonRenderer::new);
            e.registerEntityRenderer(Minions.SPIDER_MINION.get(),CaveSpiderRenderer::new);
            e.registerEntityRenderer(Minions.SILVERFISH_MINION.get(),SilverfishRenderer::new);
            e.registerEntityRenderer(Minions.VEX_MINION.get(),VexRenderer::new);
            e.registerEntityRenderer(Minions.SPIRIT_WOLF.get(),c->new WolfRenderer(c) {
                @Override public Identifier getTextureLocation(WolfRenderState state) { return WOLF_SKIN; }
            });
            e.registerEntityRenderer(Minions.SPIRIT_HORSE.get(),c->new AbstractHorseRenderer<Horse,HorseRenderState,HorseModel>(
                c,new HorseModel(c.bakeLayer(ModelLayers.HORSE)),new BabyHorseModel(c.bakeLayer(ModelLayers.HORSE_BABY))) {
                @Override public HorseRenderState createRenderState() { return new HorseRenderState(); }
                @Override public Identifier getTextureLocation(HorseRenderState state) { return HORSE_SKIN; }
            });
            e.registerEntityRenderer(Minions.SPECTRAL_GOLEM.get(),c->new IronGolemRenderer(c) {
                @Override public Identifier getTextureLocation(IronGolemRenderState state) { return GOLEM_SKIN; }
            });
            e.registerEntityRenderer(Minions.DECOY.get(),HuskRenderer::new);
            e.registerEntityRenderer(Summons.PHOENIX.get(),PhoenixRenderer::new);
            e.registerEntityRenderer(Summons.SHADOW.get(),NoopRenderer::new);
            e.registerEntityRenderer(Summons.GIANT.get(),GiantRenderer::new);
            e.registerEntityRenderer(Summons.WRAITH.get(),context -> new BlazeRenderer(context) {
                @Override public Identifier getTextureLocation(LivingEntityRenderState state) { return TEXTURE; }
            });
            e.registerEntityRenderer(Summons.FIRE.get(),BlazeRenderer::new);
            e.registerEntityRenderer(Summons.ICE.get(),context -> new BlazeRenderer(context) {
                @Override public Identifier getTextureLocation(LivingEntityRenderState state) { return ICE; }
            });
            e.registerEntityRenderer(Summons.ELEMENTAL.get(),NoopRenderer::new);
        });
    }
}
