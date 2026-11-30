package dev.xardas.nekorooptimization.mixin.client;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.TextureUtil;
import com.mojang.blaze3d.systems.RenderSystem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import dev.xardas.nekorooptimization.OptimizationConfig;

/**
 * Some mods drop render targets without calling destroyBuffers, so their textures and framebuffer stay in graphics
 * memory. When such a target is garbage collected, its OpenGL objects are deleted on the render thread.
 */
@Mixin(RenderTarget.class)
public abstract class RenderTargetMixin {
    @Shadow public int frameBufferId;
    @Shadow protected int colorTextureId;
    @Shadow protected int depthBufferId;

    @SuppressWarnings({"deprecation", "removal"})
    @Override
    protected void finalize() throws Throwable {
        try {
            if (!OptimizationConfig.get().freeLostRenderTargets) return;
            int frame = this.frameBufferId;
            int color = this.colorTextureId;
            int depth = this.depthBufferId;
            if (frame <= 0 && color <= 0 && depth <= 0) return;
            RenderSystem.recordRenderCall(() -> {
                if (depth > 0) TextureUtil.releaseTextureId(depth);
                if (color > 0) TextureUtil.releaseTextureId(color);
                if (frame > 0) {
                    GlStateManager._glBindFramebuffer(36160, 0);
                    GlStateManager._glDeleteFramebuffers(frame);
                }
            });
        } finally {
            super.finalize();
        }
    }
}
