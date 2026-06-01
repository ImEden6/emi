package dev.emi.emi.runtime;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

import org.jetbrains.annotations.Nullable;

import com.google.common.collect.Maps;

import dev.emi.emi.EmiPort;
import dev.emi.emi.registry.EmiTags;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.core.Registry;
import net.minecraft.core.Holder;
import net.minecraft.tags.TagKey;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

// Wrapper around TagKeys
public class EmiTagKey<T> {
	public static final Map<TagKey<?>, EmiTagKey<?>> CACHE = Maps.newHashMap();
	private final TagKey<T> raw;
	private List<T> cached;
	
	private EmiTagKey(TagKey<T> raw) {
		this.raw = raw;
		recalculate();
	}

	public void recalculate() {
		cached = stream().toList();
	}

	public TagKey<T> raw() {
		return raw;
	}

	public boolean isOf(Registry<?> registry) {
		return raw.isFor(registry.key());
	}

	public Identifier id() {
		return raw.location();
	}

	public Registry<T> registry() {
		Minecraft client = Minecraft.getInstance();
		return client.level.registryAccess().lookupOrThrow(raw.registry());
	}

	public Stream<T> stream() {
		Registry<T> registry = registry();
		Stream<T> stream = StreamSupport.stream(registry.getTagOrEmpty(raw).spliterator(), false).map(Holder::value);
		if (registry == EmiPort.getFluidRegistry()) {
			return stream.filter(o -> {
				Fluid f = (Fluid) o;
				return f.defaultFluidState().isSource();
			});
		}
		return stream;
	}

	public List<T> getList() {
		return cached;
	}

	public Set<T> getSet() {
		return stream().collect(Collectors.toSet());
	}

	public Component getTagName() {
		String s = getTagTranslationKey();
		if (s == null) {
			return EmiPort.literal("#" + this.id());
		} else {
			return EmiPort.translatable(s);
		}
	}

	public boolean hasTranslation() {
		return getTagTranslationKey() != null;
	}

	public boolean hasCustomModel() {
		return EmiTags.MODELED_TAGS.containsKey(raw);
	}

	private @Nullable String getTagTranslationKey() {
		Identifier registry = raw.registry().identifier();
		if (registry.getNamespace().equals("minecraft")) {
			String s = translatePrefix("tag." + registry.getPath().replace("/", ".") + ".", this.id());
			if (s != null) {
				return s;
			}
		} else {
			String s = translatePrefix("tag." + registry.getNamespace() + "." + registry.getPath().replace("/", ".") + ".", this.id());
			if (s != null) {
				return s;
			}
		}
		return translatePrefix("tag.", this.id());
	}

	private @Nullable String translatePrefix(String prefix, Identifier id) {
		String key = prefix + id.getPath().replace("/", ".");
		if (I18n.exists(key)) {
			return key;
		}
		return null;
	}

	@Override
	public int hashCode() {
		return raw().hashCode();
	}

	@Override
	public boolean equals(Object obj) {
		return obj instanceof EmiTagKey other && raw().equals(other.raw());
	}

	@SuppressWarnings("unchecked")
	public static <T> EmiTagKey<T> of(TagKey<T> raw) {
		return (EmiTagKey<T>) CACHE.computeIfAbsent(raw, k -> new EmiTagKey<>(k));
	}

	public static <T> EmiTagKey<T> of(Registry<T> registry, Identifier id) {
		return of(TagKey.create(registry.key(), id));
	}

	public static <T> Stream<EmiTagKey<T>> fromRegistry(Registry<T> registry) {
		return registry.getTags().map(named -> of(named.key()));
	}

	public static void reload() {
		for (EmiTagKey<?> key : CACHE.values()) {
			key.recalculate();
		}
	}
}
