package com.moratan251.psitweaks.client.particles;

import com.moratan251.psitweaks.common.particles.PsitweaksParticles;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.eventbus.api.IEventBus;

/** Psitweaks の粒の見た目（クライアント側だけ）。 */
public final class PsitweaksParticleProviders {
    private PsitweaksParticleProviders() {
    }

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(PsitweaksParticleProviders::onRegisterParticleProviders);
    }

    private static void onRegisterParticleProviders(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(PsitweaksParticles.TINTED_CLOUD.get(),
                sprites -> (options, level, x, y, z, xSpeed, ySpeed, zSpeed) -> new TintedCloudParticle(level, x, y, z,
                        xSpeed, ySpeed, zSpeed, sprites, options.getRed(), options.getGreen(), options.getBlue()));
    }

    /**
     * バニラの雲（{@code PlayerCloudParticle}）と同じ見た目と動きで、色だけ変えた粒（明るさに少しむらを付ける）。バニラの
     * コンストラクターは外から呼べないので、同じ処理をここに持つ。
     */
    private static final class TintedCloudParticle extends TextureSheetParticle {
        private final SpriteSet sprites;

        TintedCloudParticle(ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed,
                            SpriteSet sprites, float red, float green, float blue) {
            super(level, x, y, z, 0.0, 0.0, 0.0);
            this.friction = 0.96F;
            this.sprites = sprites;
            this.xd = this.xd * 0.1F + xSpeed;
            this.yd = this.yd * 0.1F + ySpeed;
            this.zd = this.zd * 0.1F + zSpeed;
            this.quadSize *= 1.875F;
            int life = (int) (8.0 / (Math.random() * 0.8 + 0.3));
            this.lifetime = (int) Math.max(life * 2.5F, 1.0F);
            this.hasPhysics = false;
            setSpriteFromAge(sprites);
            float shade = (1.0F - (float) (Math.random() * 0.3F)) * (0.85F + 0.15F * random.nextFloat());
            setColor(red * shade, green * shade, blue * shade);
        }

        @Override
        public ParticleRenderType getRenderType() {
            return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
        }

        @Override
        public float getQuadSize(float partialTick) {
            return quadSize * Mth.clamp((age + partialTick) / lifetime * 32.0F, 0.0F, 1.0F);
        }

        @Override
        public void tick() {
            super.tick();
            if (removed) {
                return;
            }
            setSpriteFromAge(sprites);
            Player player = level.getNearestPlayer(x, y, z, 2.0, false);
            if (player != null && y > player.getY()) {
                y += (player.getY() - y) * 0.2;
                yd += (player.getDeltaMovement().y - yd) * 0.2;
                setPos(x, y, z);
            }
        }
    }
}
