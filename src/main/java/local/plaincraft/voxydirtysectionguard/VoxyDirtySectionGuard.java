package local.plaincraft.voxydirtysectionguard;

import java.util.concurrent.atomic.AtomicLong;

public final class VoxyDirtySectionGuard {
   private static final AtomicLong DEFERRED_RELEASES = new AtomicLong();
   private static volatile long nextLogAtMs;

   private VoxyDirtySectionGuard() {
   }

   public static void recordDeferred(long var0, boolean var2, boolean var3, String var4) {
      long var5 = DEFERRED_RELEASES.incrementAndGet();
      long var7 = System.currentTimeMillis();
      if (var5 <= 3L || var7 >= nextLogAtMs) {
         synchronized (VoxyDirtySectionGuard.class) {
            var7 = System.currentTimeMillis();
            if (var5 <= 3L || var7 >= nextLogAtMs) {
               nextLogAtMs = var7 + 30000L;
               System.out
                  .println(
                     "[PlainCraft Voxy DirtySection Guard] Deferred Voxy section release phase="
                        + var4
                        + " key="
                        + var0
                        + " dirty="
                        + var2
                        + " inSaveQueue="
                        + var3
                        + " total="
                        + var5
                  );
            }
         }
      }
   }
}
