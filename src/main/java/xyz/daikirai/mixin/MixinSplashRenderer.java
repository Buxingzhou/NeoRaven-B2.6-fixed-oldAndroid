package xyz.daikirai.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.lwjgl.LWJGLException;
import org.lwjgl.opengl.Display;
import xyz.daikirai.gui.onyx.menu.StartupAnimation;

/** Forge 1.8.9 render worker; drawing runs under its existing display mutex. */
@Mixin(targets = "net.minecraftforge.fml.client.SplashProgress$3", remap = false)
public abstract class MixinSplashRenderer {
    /** Swap buffers without the event poll: Krypton's Display.processMessages calls
     * glfwPollEvents, whose Android input callback re-enters the display update from the native
     * thread and overflows the stack. */
    @Redirect(
        method = "run",
        at = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/Display;update()V"))
    private void neoraven$safeUpdate() {
        StartupAnimation.draw();
        try {
            Display.swapBuffers();
        } catch (LWJGLException ignored) {
        }
    }

    @ModifyArg(method = "run", at = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/Display;sync(I)V"), index = 0)
    private int neoraven$frameLimit(int original) { return 60; }
}
