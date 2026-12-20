package xyz.daikirai.mixin;

import net.minecraftforge.fml.client.SplashProgress;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import xyz.daikirai.gui.onyx.menu.StartupAnimation;

/** Preserve Forge's splash on desktop while avoiding its GL worker on Android. */
@Mixin(value = SplashProgress.class, remap = false)
public final class MixinSplashProgress {
    @Inject(method = "getBool", at = @At("HEAD"), cancellable = true, remap = false)
    private static void neoraven$animateSplash(String key, boolean fallback,
                                                CallbackInfoReturnable<Boolean> cir) {
        if ("enabled".equals(key)) {
            // Forge's splash worker calls FontRenderer from a second GL thread, which crashes
            // Android's GL4ES backend during startup.
            cir.setReturnValue(Boolean.valueOf(!neoraven$isAndroidRuntime()));
        }
    }

    private static boolean neoraven$isAndroidRuntime() {
        String osVersion = System.getProperty("os.version", "").toLowerCase(java.util.Locale.ROOT);
        String lwjglLib = System.getProperty("org.lwjgl.opengl.libname", "").toLowerCase(java.util.Locale.ROOT);
        String renderer = System.getProperty("POJAV_RENDERER", "").toLowerCase(java.util.Locale.ROOT);
        String launcher = System.getProperty("minecraft.launcher.brand", "").toLowerCase(java.util.Locale.ROOT);
        return osVersion.contains("android")
                || lwjglLib.contains("gl4es")
                || renderer.contains("opengles")
                || launcher.contains("fold craft");
    }

    @Inject(method = "getString", at = @At("HEAD"), cancellable = true, remap = false)
    private static void neoraven$splashBrand(String key, String fallback,
                                               CallbackInfoReturnable<String> cir) {
        if ("logoTexture".equals(key)) {
            cir.setReturnValue("textures/gui/title/mojang.png");
        } else if ("forgeTexture".equals(key)) {
            cir.setReturnValue("fml:textures/gui/forge.gif");
        }
    }

    @Inject(method = "finish", at = @At("RETURN"))
    private static void neoraven$finished(CallbackInfo ci) { StartupAnimation.finish(); }
}
