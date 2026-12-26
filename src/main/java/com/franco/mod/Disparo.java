package com.franco.mod;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.player.ArrowLooseEvent;
import net.minecraftforge.event.entity.player.ArrowNockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = FrancoMod.ID)
public class Disparo {
    static final double ALCANCE = 150;
    static final float DANO = 20;   // 10 corazones
    static final int RECARGA = 25;  // ticks (20 = 1 segundo)

    // Permite apuntar sin tener flechas
    @SubscribeEvent
    public static void apuntar(ArrowNockEvent e) {
        if (!e.getBow().is(Items.BOW)) return;
        e.getEntity().startUsingItem(e.getHand());
        e.setAction(InteractionResultHolder.consume(e.getBow()));
    }

    // Al soltar: cancela la flecha y dispara una bala instantanea
    @SubscribeEvent
    public static void disparar(ArrowLooseEvent e) {
        ItemStack arma = e.getBow();
        if (!arma.is(Items.BOW)) return;
        e.setCanceled(true);
        Player p = e.getEntity();
        float fuerza = BowItem.getPowerForTime(e.getCharge());
        if (!(p.level() instanceof ServerLevel nivel) || fuerza < 0.1F) return;

        Vec3 inicio = p.getEyePosition();
        Vec3 dir = p.getLookAngle();
        Vec3 fin = inicio.add(dir.scale(ALCANCE));
        HitResult pared = nivel.clip(new ClipContext(inicio, fin,
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
        if (pared.getType() != HitResult.Type.MISS) fin = pared.getLocation();

        EntityHitResult golpe = ProjectileUtil.getEntityHitResult(nivel, p, inicio, fin,
                p.getBoundingBox().expandTowards(fin.subtract(inicio)).inflate(1),
                t -> t instanceof LivingEntity && t.isAlive() && !t.isSpectator());
        if (golpe != null) {
            golpe.getEntity().hurt(nivel.damageSources().playerAttack(p), DANO * fuerza);
            fin = golpe.getLocation();
        }

        double largo = inicio.distanceTo(fin);
        for (double d = 2; d < largo; d += 1.5) {
            Vec3 punto = inicio.add(dir.scale(d));
            nivel.sendParticles(ParticleTypes.SMOKE, punto.x, punto.y, punto.z, 1, 0, 0, 0, 0);
        }
        nivel.playSound(null, p.getX(), p.getY(), p.getZ(),
                SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 0.7F, 1.8F);
        p.getCooldowns().addCooldown(Items.BOW, RECARGA);
        arma.hurtAndBreak(1, p, x -> x.broadcastBreakEvent(x.getUsedItemHand()));
    }
}
