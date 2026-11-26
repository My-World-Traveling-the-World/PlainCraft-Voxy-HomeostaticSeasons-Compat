package local.plaincraft.voxydimensiontransition.mixin;

import java.util.concurrent.atomic.AtomicBoolean;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(
   targets = {"me.cortex.voxy.client.core.VoxyRenderSystem"},
   remap = false
)
public abstract class VoxyRenderSystemMixin {
   private static final Logger PLAINCRAFT_LOGGER = LoggerFactory.getLogger("PlainCraft Voxy Dimension Transition");
   private static final AtomicBoolean PLAINCRAFT_LOGGED = new AtomicBoolean();

   @Redirect(
      method = {"<init>"},
      at = @At(
         value = "INVOKE",
         target = "Ljava/lang/System;gc()V"
      ),
      remap = false
   )
   private void plaincraft$skipForcedFullGc() {
      if (PLAINCRAFT_LOGGED.compareAndSet(false, true)) {
         PLAINCRAFT_LOGGER.info("Voxy renderer forced System.gc() disabled; normal JVM memory management remains active.");
      }
   }
}
