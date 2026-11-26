package local.plaincraft.voxydirtysectionguard.mixin;

import java.lang.invoke.VarHandle;
import local.plaincraft.voxydirtysectionguard.VoxyDirtySectionGuard;
import me.cortex.voxy.common.world.WorldSection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(
   value = {WorldSection.class},
   remap = false
)
public abstract class WorldSectionMixin {
   @Shadow
   static VarHandle ATOMIC_STATE_HANDLE;
   @Shadow
   volatile boolean isDirty;
   @Shadow
   volatile boolean inSaveQueue;
   @Shadow
   public long key;

   @Overwrite(
      remap = false
   )
   boolean trySetFreed() {
      if (!this.isDirty && !this.inSaveQueue) {
         int var1 = (int)ATOMIC_STATE_HANDLE.compareAndExchange((WorldSection)(Object)this, (int)1, (int)0);
         if ((var1 & 1) == 0 && var1 != 0) {
            throw new IllegalStateException("Section marked as free but has refs");
         } else if (var1 != 1 || !this.isDirty && !this.inSaveQueue) {
            return var1 == 1;
         } else {
            ATOMIC_STATE_HANDLE.compareAndSet((WorldSection)(Object)this, (int)0, (int)1);
            VoxyDirtySectionGuard.recordDeferred(this.key, this.isDirty, this.inSaveQueue, "post_cas_restore");
            return false;
         }
      } else {
         VoxyDirtySectionGuard.recordDeferred(this.key, this.isDirty, this.inSaveQueue, "pre_cas");
         return false;
      }
   }
}
