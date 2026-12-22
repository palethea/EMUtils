package net.emutils.client.mixin;

import java.util.List;
import java.util.Set;
import net.fabricmc.loader.api.FabricLoader;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

public final class EMUtilsMixinPlugin implements IMixinConfigPlugin {
	/**
	 * Versions whose Sodium needs no fog hook. Every other one gets it, so a new version whose Sodium changed fails
	 * loudly in the compatibility tests instead of silently going without (#297).
	 */
	private static final Set<String> WITHOUT_SODIUM_FOG_HOOK = Set.of("1.21.11");

	private String minecraftVersion = "unknown";

	@Override
	public void onLoad(String mixinPackage) {
		minecraftVersion = FabricLoader.getInstance()
			.getModContainer("minecraft")
			.map(container -> container.getMetadata().getVersion().getFriendlyString())
			.orElse("unknown");
	}

	@Override
	public String getRefMapperConfig() {
		return null;
	}

	@Override
	public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
		if (mixinClassName.endsWith(".SodiumWorldRendererMixin")) {
			return !WITHOUT_SODIUM_FOG_HOOK.contains(minecraftVersion) && FabricLoader.getInstance().isModLoaded("sodium");
		}
		if (mixinClassName.endsWith(".IrisCommonUniformsMixin")) {
			return FabricLoader.getInstance().isModLoaded("iris");
		}
		if (mixinClassName.endsWith(".MinescriptJobMixin")) {
			return FabricLoader.getInstance().isModLoaded("minescript");
		}

		return true;
	}

	@Override
	public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
	}

	@Override
	public List<String> getMixins() {
		return null;
	}

	@Override
	public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
	}

	@Override
	public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
	}
}
