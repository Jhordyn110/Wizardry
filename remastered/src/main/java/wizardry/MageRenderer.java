package wizardry;

import java.util.Locale;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.*;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

final class MageRenderer extends HumanoidMobRenderer<Mage,MageRenderer.State,HumanoidModel<MageRenderer.State>> {
    private static final ModelLayerLocation FACE=new ModelLayerLocation(Magic.id("wizard"),"main");
    private static final ModelLayerLocation ROBE=new ModelLayerLocation(Magic.id("wizard"),"robe");
    private static final ModelLayerLocation LEGS=new ModelLayerLocation(Magic.id("wizard"),"legs");
    private static final Identifier[] SKINS=new Identifier[12];
    private static final Identifier[] ROBES=new Identifier[Mage.School.values().length];
    private static final Identifier[] BOOTS=new Identifier[ROBES.length];

    static void install(IEventBus bus) {
        for (int i=0;i<12;i++) {
            String type=i<6 ? "wizard":"evil_wizard";
            SKINS[i]=Magic.id("textures/entity/"+type+"/"+type+"_"+i%6+".png");
        }
        for (var school:Mage.School.values()) {
            String path="textures/armour/wizard_armour"+(school==Mage.School.MAGIC ? "":"_"+school.name().toLowerCase(Locale.ROOT));
            ROBES[school.ordinal()]=Magic.id(path+".png");
            BOOTS[school.ordinal()]=Magic.id(path+"_legs.png");
        }
        bus.addListener((EntityRenderersEvent.RegisterLayerDefinitions e)->{
            e.registerLayerDefinition(FACE,MageRenderer::face);
            e.registerLayerDefinition(ROBE,MageRenderer::robe);
            e.registerLayerDefinition(LEGS,MageRenderer::legs);
        });
        bus.addListener((EntityRenderersEvent.RegisterRenderers e)->{
            e.registerEntityRenderer(Mage.WIZARD.get(),MageRenderer::new);
            e.registerEntityRenderer(Mage.EVIL.get(),MageRenderer::new);
        });
    }
    static final class State extends HumanoidRenderState {
        int skin,school;
        boolean casting;
    }
    private static final class Model extends HumanoidModel<State> {
        Model(ModelPart root) { super(root); }
        @Override public void setupAnim(State state) {
            super.setupAnim(state);
            if (state.casting) {
                var arm=getArm(state.mainArm);
                arm.xRot=head.xRot-1.45f+(float)Math.sin(state.ageInTicks*.35)*.055f;
                arm.yRot=head.yRot;
            }
        }
    }
    MageRenderer(EntityRendererProvider.Context context) {
        super(context,new Model(context.bakeLayer(FACE)),.5f);
        var robe=new Model(context.bakeLayer(ROBE));
        var legs=new Model(context.bakeLayer(LEGS));
        addLayer(new RenderLayer<State,HumanoidModel<State>>(this) {
            @Override public void submit(PoseStack poses,SubmitNodeCollector collector,int light,State s,float yaw,float pitch) {
                coloredCutoutModelCopyLayerRender(legs,BOOTS[s.school],poses,collector,light,s,-1,1);
                coloredCutoutModelCopyLayerRender(robe,ROBES[s.school],poses,collector,light,s,-1,2);
            }
        });
    }
    @Override public State createRenderState() { return new State(); }
    @Override public Identifier getTextureLocation(State state) { return SKINS[state.skin]; }
    @Override public void extractRenderState(Mage mage,State s,float partial) {
        super.extractRenderState(mage,s,partial);
        s.skin=mage.skin()+(mage instanceof Mage.Evil ? 6:0);
        s.school=mage.school().ordinal();
        s.casting=mage.casting();
    }
    private static LayerDefinition face() {
        var mesh=HumanoidModel.createMesh(CubeDeformation.NONE,0);
        var head=mesh.getRoot().getChild("head");
        head.clearChild("hat");
        head.addOrReplaceChild("beard",CubeListBuilder.create().texOffs(32,0).addBox(-4,0,-4,8,5,0),PartPose.ZERO);
        return LayerDefinition.create(mesh,64,32);
    }
    private static LayerDefinition legs() {
        var mesh=HumanoidModel.createMesh(new CubeDeformation(.25f),0);
        var root=mesh.getRoot();
        for (String key:new String[]{"body","right_arm","left_arm"}) root.clearChild(key);
        root.clearChild("head").clearChild("hat");
        return LayerDefinition.create(mesh,64,32);
    }
    // Original ModelWizardArmour UVs, dimensions and head-relative offsets.
    private static LayerDefinition robe() {
        var mesh=HumanoidModel.createMesh(new CubeDeformation(.5f),0);
        var root=mesh.getRoot();
        var head=root.getChild("head");
        head.clearChild("hat");
        head.addOrReplaceChild("brim",CubeListBuilder.create().texOffs(0,47).addBox(-8,-6.85f,-8,16,1,16,new CubeDeformation(.6f)),PartPose.ZERO);
        tip(head,1,0,32,6,2,6,.2f,-3,-10.6f,-3,-.1396263f);
        tip(head,2,0,40,5,2,5,.1f,-2.5f,-12.13333f,-2,-.2443461f);
        tip(head,3,24,32,4,2,4,0,-2,-13.6f,-1,-.4014257f);
        tip(head,4,24,38,3,2,3,0,-1.5f,-14.6f,0,-.5759587f);
        tip(head,5,20,43,2,2,2,0,-1,-14.6f,0,.3316126f);
        tip(head,6,28,43,1,1,3,0,-.5f,-15.1f,2,-.5585054f);
        var body=root.addOrReplaceChild("body",CubeListBuilder.create().texOffs(16,16)
            .addBox(-4,0,-2,8,11,4,new CubeDeformation(.5f)),PartPose.ZERO);
        body.addOrReplaceChild("hem",CubeListBuilder.create().texOffs(40,32)
            .addBox(-4,0,-2,8,7,4,new CubeDeformation(.5f)),PartPose.offset(0,12,0));
        return LayerDefinition.create(mesh,64,64);
    }
    private static void tip(PartDefinition head,int index,int u,int v,int w,int h,int d,float extra,
                            float x,float y,float z,float pitch) {
        head.addOrReplaceChild("tip"+index,CubeListBuilder.create().texOffs(u,v).addBox(0,0,0,w,h,d,new CubeDeformation(extra)),
            PartPose.offsetAndRotation(x,y,z,pitch,0,0));
    }
}
