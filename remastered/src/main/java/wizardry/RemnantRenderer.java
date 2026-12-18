package wizardry;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.*;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;

// Electroblob's ModelRemnant uses two nested cubes with a tilted rotation axis.
final class RemnantRenderer extends MobRenderer<Remnant,RemnantRenderer.State,RemnantRenderer.Cubes> {
    static final ModelLayerLocation LAYER=new ModelLayerLocation(Magic.id("remnant"),"main");
    static final Identifier TEXTURE=Magic.id("textures/entity/remnant.png");
    static LayerDefinition layer() {
        var mesh=new MeshDefinition();
        var pivot=mesh.getRoot().addOrReplaceChild("pivot",CubeListBuilder.create(),PartPose.offset(0,17.6f,0));
        for (String name:new String[]{"outer","inner"}) {
            var tilt=pivot.addOrReplaceChild("tilt",CubeListBuilder.create(),PartPose.offsetAndRotation(0,0,0,.886f,-.25f,.886f));
            pivot=tilt.addOrReplaceChild(name,CubeListBuilder.create().texOffs(0,0).addBox(-4,-4,-4,8,8,8),PartPose.ZERO);
        }
        return LayerDefinition.create(mesh,64,32);
    }
    static final class State extends LivingEntityRenderState { boolean charging; float hurt; }
    static final class Cubes extends EntityModel<State> {
        private final ModelPart pivot,outer,inner;
        Cubes(ModelPart root) {
            super(root);
            pivot=root.getChild("pivot");
            outer=pivot.getChild("tilt").getChild("outer");
            inner=outer.getChild("tilt").getChild("inner");
        }
        @Override public void setupAnim(State state) {
            super.setupAnim(state);
            float rotation=(float)Math.toRadians(state.ageInTicks*(state.charging ? 10:3));
            pivot.yRot=rotation*.5f;
            outer.yRot=inner.yRot=rotation;
            float size=.9f+.06f*(float)Math.sin(state.ageInTicks*.1);
            if (state.deathTime>0) size-=.75f*(1-1/(1+state.deathTime*.25f));
            else size+=.2f*(float)Math.sin(Math.pow(state.hurt,4)*Math.PI);
            pivot.xScale=pivot.yScale=pivot.zScale=size;
            inner.xScale=inner.yScale=inner.zScale=.875f;
        }
    }
    RemnantRenderer(EntityRendererProvider.Context context) { super(context,new Cubes(context.bakeLayer(LAYER)),0); }
    @Override public State createRenderState() { return new State(); }
    @Override public Identifier getTextureLocation(State state) { return TEXTURE; }
    @Override public void extractRenderState(Remnant entity,State state,float partial) {
        super.extractRenderState(entity,state,partial);
        state.charging=entity.isCharging();
        state.hurt=Math.max(0,entity.hurtTime-partial)/Math.max(1,entity.hurtDuration);
    }
}
