package wizardry;

import java.util.*;
import net.minecraft.sounds.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

final class Magic {
    private static final Map<ServerLevel,Deque<Bolt>> shots = new IdentityHashMap<>();
    private static final Map<ServerPlayer,Long> lastUse = new WeakHashMap<>();

    static void install() {
        NeoForge.EVENT_BUS.addListener((LevelTickEvent.Post event) -> {
            if (event.getLevel() instanceof ServerLevel level) {
                var active = shots.get(level);
                if (active == null) return;
                // Process only shots that existed at tick start. A burst can enqueue shards.
                for (int n=active.size(); n>0; n--) {
                    Bolt shot=active.removeFirst();
                    if (!shot.advance(level)) active.addLast(shot);
                }
            }
        });
        NeoForge.EVENT_BUS.addListener((LevelEvent.Unload event) -> {
            if (event.getLevel() instanceof ServerLevel level) shots.remove(level);
        });
    }

    static boolean request(ServerPlayer p) {
        long now = p.level().getGameTime();
        if (lastUse.getOrDefault(p, Long.MIN_VALUE) == now) return false;
        lastUse.put(p, now);
        return true;
    }

    static Identifier id(String name) {
        Identifier key = Identifier.tryParse(name.contains(":") ? name : "ebwizardry:" + name);
        return key == null ? Identifier.parse("ebwizardry:none") : key;
    }

    static Spell lookup(ServerPlayer p, String name) {
        return p.registryAccess().lookupOrThrow(Spell.KEY).getValue(id(name));
    }

    static boolean cast(ServerPlayer p, ItemStack wand, int tick) {
        if (p.hasEffect(Battle.GHOST) || p.hasEffect(Battle.JAM) || !p.isAlive() || p.isSpectator() || p.getMainHandItem() != wand || !(wand.getItem() instanceof Wand item)) return false;
        String name = Wand.selected(wand);
        boolean ray = Channel.NAMES.contains(name);

        Spell original = lookup(p, name);
        if (original==null) return false;
        Spell spell=WandUpgrade.modify(wand,original);
        if (spell.tier() > item.tier || !spell.supported(name) || (ray ? tick < spell.charge() : tick != spell.charge())) return false;
        if (ray) tick -= spell.charge();
        float potency = item.potency(spell.element())*Battle.power(p);
        int cost = WizardArmour.cost(p,spell,ray,tick);
        if (Wand.mana(wand) < cost || p.getCooldowns().isOnCooldown(wand)) return false;
        boolean success = switch (name) {
            case "curse_of_soulbinding","curse_of_enfeeblement","curse_of_undeath","mark_sacrifice","transience","remove_curse","poison","wither","freeze","ignite","whirlwind","banish","mind_trick","containment","arcane_jammer","reversal","plague_of_darkness","forests_curse","shockwave","enrage","intimidate","invigorating_presence","empowering_presence","font_of_mana","fireskin","ice_shroud" -> Battle.cast(p,spell,potency,name);
            case "levitation","glide","flight","shield","shadow_ward" -> Travel.channel(p,spell,potency,name,tick);
            case "pocket_workbench","pocket_furnace","phase_step" -> Travel.cast(p,spell,potency,name);
            case "ring_of_fire","healing_aura","blizzard","radiant_totem","withering_totem","arrow_rain","hailstorm","combustion_rune","snare","forcefield","zombie_apocalypse","tornado","boulder","decay","fangs","celestial_smite","detonate" -> Zone.cast(p,spell,potency,name);
            case "light","conjure_block","spectral_pathway","cobwebs","forest_of_thorns","frost_barrier","wall_of_frost","permafrost","arcane_lock","mine","telekinesis","growth_aura","divination","vanishing_box","speed_time" -> Terrain.cast(p,spell,name,tick);
            case "dragon_fireball","wither_skull","shulker_bullet","greater_fireball","earthquake","firestorm","ice_age","ice_spikes","disintegration","meteor" -> Cataclysm.cast(p,spell,potency,name);
            case "black_hole" -> Zone.cast(p,spell,potency,name);
            case "conjure_armour","conjure_bow","conjure_sword","conjure_pickaxe","frost_axe","flaming_axe","flamecatcher","imbue_weapon","freezing_weapon","flaming_weapon" -> Gear.cast(p,spell,potency,name);
            case "summon_phoenix","summon_shadow_wraith","summon_spirit_wolf","summon_spirit_horse" -> Summons.cast(p,spell,potency,name);
            case "metamorphosis","decoy" -> Spirits.cast(p,spell,potency,name);
            case "bubble","entrapment","slime","ice_statue","petrify","possession","mind_control","muffle","mirage","frost_step","slow_time","sixth_sense" -> Control.cast(p,spell,potency,name);
            case "grapple","greater_telekinesis","transportation","clairvoyance","resurrection" -> Routes.cast(p,spell,potency,name);
            case "snowball" -> {
                var ball=new net.minecraft.world.entity.projectile.throwableitemprojectile.Snowball(
                    p.level(),p,new ItemStack(net.minecraft.world.item.Items.SNOWBALL));
                float speed=(float)(spell.range()/Math.sqrt(2*Math.max(.1,p.getEyeHeight()-.1)/.03));
                ball.setData(Summons.DATA,new Summons.Bond(p.getUUID(),Long.MAX_VALUE));
                ball.shootFromRotation(p,p.getXRot(),p.getYRot(),0,speed,1);
                yield p.level().addFreshEntity(ball);
            }
            case "summon_zombie","summon_skeleton","summon_wither_skeleton","summon_skeleton_legion","spider_swarm","silverfish_swarm","vex_swarm","summon_iron_golem","summon_ice_giant",
                "summon_snow_golem","summon_blaze","summon_ice_wraith","summon_lightning_wraith","summon_storm_elemental" ->
                Summons.cast(p,spell,potency,name);
            case "invoke_weather" -> Weather.toggle(p,spell);
            case "thunderstorm" -> Weather.storm(p,spell,potency);
            case "fire_sigil","frost_sigil","lightning_sigil","stormcloud" -> Field.cast(p,spell,potency,name);
            case "lightning_hammer" -> Hammer.cast(p,spell,potency);
            case "charge" -> Charge.start(p,spell,potency);
            case "paralysis" -> Lightning.paralyze(p,spell,potency);
            case "arc" -> Lightning.single(p,spell,potency);
            case "blinding_flash" -> Lightning.flash(p,spell);
            case "lightning_bolt" -> Lightning.strike(p,spell,potency);
            case "lightning_web" -> tick%10!=0 || spell.chain().orElseThrow().cast(p,spell,potency,true);
            case "chain_lightning" -> spell.chain().orElseThrow().cast(p,spell,potency,false);
            case "lightning_pulse" -> Lightning.pulse(p,spell,potency);
            case "heal","greater_heal" -> Utility.heal(p,p,spell.health()*potency);
            case "group_heal" -> spell.utility().group(p,spell.health()*potency);
            case "heal_ally" -> Utility.ally(p,spell.range(),spell.health()*potency);
            case "leap","evade" -> spell.utility().move(p,potency,name.equals("evade"));
            case "cure_effects" -> p.removeAllEffects();
            case "satiety","replenish_hunger" -> spell.utility().eat(p,potency);
            case "blink" -> blink(p, spell.range());
            case "guardian_beam","fire_breath","frost_ray","flame_ray","lightning_ray","life_drain","ray_of_purification" -> {
                if (tick % 2 == 0) trace(p, spell, p.getEyePosition(), p.getLookAngle().scale(spell.range()), tick, potency, null);
                yield true;
            }
            default -> {
                if (spell.projectile().isEmpty()) {
                    for (Boon effect : spell.effects()) p.addEffect(effect.instance(potency));
                    p.level().sendParticles(ParticleTypes.ENCHANT, p.getX(), p.getY()+1, p.getZ(), 20,.6,.6,.6,.2);
                    yield true;
                }
                var active = shots.computeIfAbsent(p.level(), ignored -> new ArrayDeque<>());
                if (active.size() >= 256) yield false;
                active.add(new Bolt(p, spell, potency));
                yield true;
            }
        };
        if (!success) return false;
        if (!ray || tick % 20 == 0) Study.recordCast(p,wand,spell,name);
        if ((tick == 0 || !ray) && !name.equals("lightning_bolt")) {
            SoundEvent sound = switch (name) {
                case "homing_spark" -> Wizardry.SPARK.get();
                case "lightning_disc" -> Wizardry.DISC.get();
                case "fire_sigil" -> SoundEvents.FLINTANDSTEEL_USE;
                case "frost_sigil" -> Wizardry.ICE.get();
                case "lightning_sigil" -> Wizardry.SIGIL.get();
                case "snowball" -> SoundEvents.SNOWBALL_THROW;
                case "summon_zombie","summon_skeleton","summon_wither_skeleton" -> Wizardry.UNDEAD.get();
                case "summon_skeleton_legion","vex_swarm","summon_ice_giant" -> SoundEvents.EVOKER_PREPARE_SUMMON;
                case "spider_swarm","silverfish_swarm" -> SoundEvents.FIRE_EXTINGUISH;
                case "summon_iron_golem" -> SoundEvents.WITHER_SPAWN;
                case "summon_snow_golem" -> Wizardry.ICE.get();
                case "summon_blaze","summon_ice_wraith","summon_lightning_wraith","summon_storm_elemental" -> SoundEvents.WITHER_AMBIENT;
                case "thunderstorm" -> Wizardry.STORM.get();
                case "invoke_weather","stormcloud" -> SoundEvents.LIGHTNING_BOLT_THUNDER;
                case "lightning_hammer" -> SoundEvents.ILLUSIONER_PREPARE_BLINDNESS;
                case "static_aura" -> Wizardry.AURA_SOUND.get();
                case "charge" -> Wizardry.CHARGE.get();
                case "paralysis" -> Wizardry.STUN.get();
                case "arc" -> Wizardry.ARC.get();
                case "blinding_flash" -> Wizardry.FLASH.get();
                case "chain_lightning" -> Wizardry.CHAIN.get();
                case "lightning_pulse" -> Wizardry.PULSE.get();
                case "magic_missile" -> Wizardry.MISSILE.get();
                case "fireball","firebolt" -> SoundEvents.GHAST_SHOOT;
                case "ice_charge" -> Wizardry.WHOOSH.get();
                case "dart","firebomb","spark_bomb","smoke_bomb","poison_bomb","force_orb" -> SoundEvents.ARROW_SHOOT;
                case "thunderbolt","lightning_arrow" -> SoundEvents.EVOKER_CAST_SPELL;
                case "darkness_orb" -> SoundEvents.WITHER_SHOOT;
                case "ice_shard","ice_lance" -> Wizardry.ICE.get();
                case "grapple","greater_telekinesis","wall_of_frost","permafrost","speed_time","levitation","glide","flight","shield","shadow_ward","guardian_beam","fire_breath","frost_ray","flame_ray","lightning_ray","life_drain","ray_of_purification","lightning_web" -> Wizardry.RAY_SOUNDS.get(name+".start").get();
                case "heal","heal_ally","group_heal","cure_effects","replenish_hunger" -> Wizardry.HEAL.get();
                case "greater_heal","satiety" -> Wizardry.LARGE.get();
                case "leap" -> SoundEvents.ENDER_DRAGON_FLAP;
                case "evade" -> SoundEvents.ARROW_SHOOT;
                case "blink" -> SoundEvents.ENDERMAN_TELEPORT;
                case "agility","darkvision" -> Wizardry.HEAL.get();
                case "font_of_vitality","greater_ward" -> Wizardry.LARGE.get();
                default -> Wizardry.BUFF.get();
            };
            boolean electricArc = name.equals("chain_lightning") || name.equals("arc");
            boolean spark=name.equals("homing_spark"), disc=name.equals("lightning_disc");
            p.level().playSound(null, p.blockPosition(), sound, SoundSource.PLAYERS,
                name.equals("snowball") ? .5f : name.startsWith("summon_") ? 1f :
                name.equals("lightning_hammer") ? 3f : name.equals("static_aura") ? 1f :
                name.equals("charge") ? .6f : name.equals("lightning_pulse") ? 2f : (electricArc || spark || disc) ? 1f : .7f,
                name.equals("snowball") ? .4f+(p.getRandom().nextFloat()-.5f)*.2f :
                name.equals("summon_snow_golem") ? 1f+(p.getRandom().nextFloat()-.5f)*.4f :
                name.startsWith("summon_") ? 1.1f+(p.getRandom().nextFloat()-.5f)*.2f :
                name.equals("static_aura") ? 1.6f+(p.getRandom().nextFloat()-.5f)*.4f :
                spark ? .4f + (p.getRandom().nextFloat()-.5f)*.2f :
                disc ? .95f + (p.getRandom().nextFloat()-.5f)*.3f :
                electricArc ? 1.7f + (p.getRandom().nextFloat()-.5f)*.2f :
                name.equals("magic_missile") ? 1.4f : 1f);
        }
        if (cost > 0) wand.set(Wand.MANA.get(), Wand.mana(wand) - cost);
        if (!ray && spell.cooldown() > 0) p.getCooldowns().addCooldown(wand, spell.cooldown());
        return true;
    }

    static BlockHitResult clip(LivingEntity p, Vec3 start, Vec3 end) {
        if (!p.level().hasChunksAt(BlockPos.containing(start), BlockPos.containing(end))) return null;
        return p.level().clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
    }

    private static boolean blink(ServerPlayer p, int range) {
        var level = p.level();
        var hit = clip(p, p.getEyePosition(), p.getEyePosition().add(p.getLookAngle().scale(range)));
        if (hit == null || hit.getType() != HitResult.Type.BLOCK || p.isPassenger()) return false;
        BlockPos target = hit.getBlockPos().relative(hit.getDirection());
        if (!level.isInWorldBounds(target) || !level.isInWorldBounds(target.above()) || !level.hasChunkAt(target)) return false;
        Vec3 feet = Vec3.atBottomCenterOf(target);
        AABB box = p.getBoundingBox().move(feet.subtract(p.position()));
        if (!level.getWorldBorder().isWithinBounds(box) || !level.noCollision(p, box)) return false;
        p.teleportTo(feet.x, feet.y, feet.z);
        p.resetFallDistance();
        level.sendParticles(ParticleTypes.PORTAL, feet.x, feet.y+1, feet.z, 24,.3,.5,.3,.25);
        return true;
    }

    private static boolean trace(ServerPlayer p, Spell spell, Vec3 start, Vec3 delta, int tick, float potency, Bolt bolt) {
        var level = p.level();
        var wall = clip(p, start, start.add(delta));
        if (wall == null) return true;
        Vec3 end = wall.getLocation();
        boolean stop = wall.getType()!=HitResult.Type.MISS;
        var bounds = new AABB(start,end).inflate(1);
        Burst burst = bolt==null ? null : bolt.flight.burst().orElse(null);
        LivingEntity direct = null;
        Guidance guide=bolt==null ? null : bolt.guidance;
        // Each pass either ends the shot or excludes one more target. The codec caps hits at 16.
        while (true) {
            var hit = guide!=null && guide.disc ? guide.collision(p,start,end,bounds,bolt.previous)
                : ProjectileUtil.getEntityHitResult(level,p,start,end,bounds,
                e -> e instanceof LivingEntity living && e.isPickable() && Burst.canHit(p,living)
                    && (guide==null || e.getType()!=EntityTypes.ARMOR_STAND)
                    && (bolt == null || !bolt.previous.contains(e.getId())), .15f);
            if (hit == null) break;
            LivingEntity victim = (LivingEntity)hit.getEntity();
            if (guide!=null) guide.impact(p,hit.getLocation());
            if (burst!=null) {
                direct = victim;
                end = hit.getLocation();
                stop = true;
                break;
            }
            if (bolt == null) {
                Channel.hit(p,victim,Wand.selected(p.getMainHandItem()),spell,potency,tick);
            } else {
                if (spell.element().equals("ice") && Burst.frostImmune(victim)) return true;
                if (victim.hurtServer(level,level.damageSources().indirectMagic(p,p),spell.damage()*potency)) {
                    if (spell.burn()>0 && !victim.fireImmune()) victim.igniteForSeconds(spell.burn());
                    Flight flight = bolt.flight;
                    if (flight.push()>0) victim.push(delta.x*flight.push(),delta.y*flight.push(),delta.z*flight.push());
                    flight.impact().ifPresent(effect -> victim.addEffect(
                        new MobEffectInstance(effect,spell.duration(),flight.strength())));
                }
            }
            if (bolt == null || bolt.flight.maxHits()==1 || bolt.previous.size()+1 >= bolt.flight.maxHits()) {
                end = hit.getLocation();
                stop = true;
                break;
            }
            bolt.previous.add(victim.getId());
        }
        if (guide!=null && wall.getType()==HitResult.Type.BLOCK && end.equals(wall.getLocation()))
            guide.impact(p,end);
        if (stop && burst!=null) burst.detonate(p,spell,potency,end,direct);
        var particle = switch (spell.element()) {
            case "ice" -> ParticleTypes.SNOWFLAKE;
            case "fire" -> ParticleTypes.FLAME;
            case "lightning" -> ParticleTypes.ELECTRIC_SPARK;
            case "necromancy" -> ParticleTypes.WITCH;
            case "earth" -> ParticleTypes.CRIT;
            default -> ParticleTypes.END_ROD;
        };
        int count = bolt == null ? 10 : 2;
        for (int i=1; i<=count; i++) {
            Vec3 pos = start.lerp(end, (double)i/count);
            level.sendParticles(particle,pos.x,pos.y,pos.z,1,.02,.02,.02,0);
        }
        return stop;
    }

    static void scatter(ServerPlayer caster, Vec3 center, float potency, int count) {
        var active = shots.get(caster.level());
        var shard = lookup(caster,"ice_shard");
        // Datapacks may override ice_shard. Never allow recursive bursts.
        if (active==null || shard==null || shard.projectile().isEmpty()
                || shard.projectile().get().burst().isPresent()) return;
        var rng=caster.getRandom();
        for (int i=0; i<count && active.size()<256; i++) {
            Vec3 offset = new Vec3(rng.nextDouble()-.5,rng.nextDouble()-.5,rng.nextDouble()-.5);
            var bolt = new Bolt(caster,shard,potency);
            bolt.position=center;
            bolt.velocity=offset.scale(1.5);
            active.addLast(bolt);
        }
    }

    static void rain(ServerPlayer p,Vec3 from,Vec3 velocity,float power,boolean hail) {
        var active=shots.computeIfAbsent(p.level(),ignored->new ArrayDeque<>());
        var spell=lookup(p,hail ? "ice_shard" : "force_arrow");
        if (active.size()>=256 || spell==null || spell.projectile().isEmpty()) return;
        var bolt=new Bolt(p,spell,power);
        bolt.position=from;
        bolt.velocity=velocity;
        active.add(bolt);
    }

    static void launchMinionShot(ServerPlayer p,LivingEntity caster,LivingEntity target,boolean disc) {
        launchMinionShot(p,caster,target,lookup(p,disc ? "lightning_disc" : "ice_shard"),disc);
    }

    static void launchMinionShot(ServerPlayer p,LivingEntity caster,LivingEntity target,Spell spell,boolean disc) {
        var active=shots.computeIfAbsent(p.level(),ignored->new ArrayDeque<>());
        if (active.size()>=256 || spell==null || spell.projectile().isEmpty() || spell.projectile().get().disc()!=disc) return;
        var bolt=new Bolt(p,spell,1);
        bolt.position=caster.getBoundingBox().getCenter();
        var delta=target.getBoundingBox().getCenter().subtract(bolt.position);
        double speed=bolt.flight.speed(spell.range(),bolt.position.y-caster.getY());
        if (bolt.flight.gravity()) {
            double ticks=delta.length()/speed;
            delta=delta.add(0,.5*bolt.flight.acceleration()*ticks*Math.max(0,ticks-1),0);
        }
        bolt.velocity=delta.normalize().scale(speed);
        active.add(bolt);
    }

    static final class Bolt {
        final ServerPlayer owner;
        final Spell spell;
        final Flight flight;
        final float potency;
        final Set<Integer> previous;
        final Guidance guidance;
        Vec3 position, velocity;
        int remaining;

        Bolt(ServerPlayer owner, Spell spell, float potency) {
            this.owner = owner;
            this.spell = spell;
            this.potency = potency;
            flight = spell.projectile().orElseThrow();
            guidance=flight.seeking()>0 || flight.disc() ? new Guidance(flight.disc()) : null;
            remaining = flight.lifetime();
            previous = flight.maxHits()>1 ? new HashSet<>() : Set.of();
            position = owner.getEyePosition().add(0,-.1,0);
            velocity = owner.getLookAngle().scale(flight.speed(spell.range(),position.y-owner.getY()));
        }

        boolean advance(ServerLevel level) {
            if (owner.level()!=level || !owner.isAlive() || owner.isRemoved()) return true;
            if (trace(owner,spell,position,velocity,0,potency,this)) return true;
            position = position.add(velocity);
            if (guidance!=null) {
                guidance.trail(owner,position,flight.lifetime()-remaining);
                velocity=guidance.steer(owner,position,velocity,previous,flight.seeking());
            }
            if (flight.gravity()) velocity = velocity.scale(.99).add(0,-flight.acceleration(),0);
            return --remaining == 0;
        }
    }
}
