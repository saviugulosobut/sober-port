package dev.sober.compat;

import net.minecraft.block.AbstractSkullBlock;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.entity.PlayerModelPart;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.MathHelper;

/** Os campos do estado de render do jogador (versao nova) que o Sober le, tirados da entidade. */
public final class Boneco {
    public int field_53528;
    public boolean field_53333;
    public boolean field_53542;
    public boolean field_53410;
    public boolean field_53411;
    public boolean field_53412;
    public boolean field_53413;
    public boolean field_53458;
    public boolean field_53460;
    public float field_53328;
    public float field_53446;
    public float field_53447;
    public float field_53448;
    public float field_53450;
    public float field_53451;
    public double field_53325;
    public double field_53326;
    public double field_53327;
    public int field_61820;
    /** Item no peito. */
    public ItemStack field_53418;
    /** Item equipado na cabeca. */
    public ItemStack field_55309;
    /** Diferente de null quando ha uma cabeca de mob na cabeca. */
    public Object field_55315;
    /** Orelhas do deadmau5. */
    public boolean field_62758;
    /** A capa esta visivel. */
    public boolean temCapa;
    private EntityPose pose;

    public static Boneco de(AbstractClientPlayerEntity p, float delta, int luz) {
        Boneco b = new Boneco();
        b.field_53528 = p.getId();
        b.field_53333 = p.isInvisible();
        b.field_53542 = p.isSpectator();
        b.field_53410 = p.isInSneakingPose();
        b.field_53411 = p.isFallFlying();
        b.field_53412 = p.isTouchingWater();
        b.field_53413 = p.hasVehicle();
        b.field_53458 = p.isInSwimmingPose();
        b.field_53460 = p.hurtTime > 0 || p.deathTime > 0;
        b.field_53328 = p.age + delta;
        b.field_53446 = MathHelper.lerpAngleDegrees(delta, p.prevBodyYaw, p.bodyYaw);
        b.field_53447 = MathHelper.wrapDegrees(MathHelper.lerpAngleDegrees(delta, p.prevHeadYaw, p.headYaw) - b.field_53446);
        b.field_53448 = MathHelper.lerp(delta, p.prevPitch, p.getPitch());
        b.field_53450 = p.limbAnimator.getPos(delta);
        b.field_53451 = Math.min(1.0F, p.limbAnimator.getSpeed(delta));
        b.field_53325 = MathHelper.lerp(delta, p.lastRenderX, p.getX());
        b.field_53326 = MathHelper.lerp(delta, p.lastRenderY, p.getY());
        b.field_53327 = MathHelper.lerp(delta, p.lastRenderZ, p.getZ());
        b.field_61820 = luz;
        b.field_53418 = p.getEquippedStack(EquipmentSlot.CHEST);
        b.field_55309 = p.getEquippedStack(EquipmentSlot.HEAD);
        b.field_55315 = b.field_55309.getItem() instanceof BlockItem bloco && bloco.getBlock() instanceof AbstractSkullBlock ? bloco : null;
        b.field_62758 = "deadmau5".equals(p.getName().getString());
        b.temCapa = p.isPartVisible(PlayerModelPart.CAPE) && p.getSkinTextures().capeTexture() != null;
        b.pose = p.getPose();
        return b;
    }

    public boolean method_62613(EntityPose outra) {
        return this.pose == outra;
    }
}
