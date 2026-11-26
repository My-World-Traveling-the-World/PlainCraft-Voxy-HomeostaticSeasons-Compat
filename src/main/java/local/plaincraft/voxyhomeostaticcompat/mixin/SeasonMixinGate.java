package local.plaincraft.voxyhomeostaticcompat.mixin;

import java.util.List;
import java.util.Set;
import net.fabricmc.loader.api.FabricLoader;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

public final class SeasonMixinGate implements IMixinConfigPlugin {
    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        // 季节模组缺席时没有颜色解析器可注入，其他 Voxy 修复仍正常启用。
        return FabricLoader.getInstance().isModLoaded("homeostaticseasons");
    }

    @Override public void onLoad(String mixinPackage) {}
    @Override public String getRefMapperConfig() { return null; }
    @Override public void acceptTargets(Set<String> ownTargets, Set<String> otherTargets) {}
    @Override public List<String> getMixins() { return null; }
    @Override public void preApply(String target, ClassNode type, String mixin, IMixinInfo info) {}
    @Override public void postApply(String target, ClassNode type, String mixin, IMixinInfo info) {}
}
