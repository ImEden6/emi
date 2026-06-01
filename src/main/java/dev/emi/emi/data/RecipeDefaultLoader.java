package dev.emi.emi.data;

import java.io.InputStreamReader;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;

import dev.emi.emi.EmiPort;
import dev.emi.emi.bom.BoM;
import dev.emi.emi.runtime.EmiLog;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.resources.Identifier;
import dev.emi.emi.EmiGsonHelper;
import net.minecraft.util.profiling.ProfilerFiller;

public class RecipeDefaultLoader extends SimplePreparableReloadListener<RecipeDefaults>
		implements EmiResourceReloadListener {
	private static final Gson GSON = new Gson();
	public static final Identifier ID = EmiPort.id("emi:recipe_defaults");

	@Override
	protected RecipeDefaults prepare(ResourceManager manager, ProfilerFiller profiler) {
		RecipeDefaults defaults = new RecipeDefaults();
		for (Identifier id : EmiPort.findResources(manager, "recipe/defaults", i -> i.endsWith(".json"))) {
			if (!id.getNamespace().equals("emi")) {
				continue;
			}
			try {
				for (Resource resource : manager.getResourceStack(id)) {
					InputStreamReader reader = new InputStreamReader(EmiPort.getInputStream(resource));
					JsonObject json = EmiGsonHelper.deserialize(GSON, reader, JsonObject.class);
					loadDefaults(defaults, json);
				}
			} catch (Exception e) {
				EmiLog.error("Error loading recipe default file " + id, e);
			}
		}
		return defaults;
	}

	@Override
	protected void apply(RecipeDefaults prepared, ResourceManager manager, ProfilerFiller profiler) {
		BoM.setDefaults(prepared);
	}
	
	@Override
	public Identifier getEmiId() {
		return ID;
	}

	public static void loadDefaults(RecipeDefaults defaults, JsonObject json) {
		if (EmiGsonHelper.getBoolean(json, "replace", false)) {
			defaults.clear();
		}
		JsonArray disabled = EmiGsonHelper.getArray(json, "disabled", new JsonArray());
		for (JsonElement el : disabled) {
			Identifier id = EmiPort.id(el.getAsString());
			defaults.remove(id);
		}
		JsonArray added = EmiGsonHelper.getArray(json, "added", new JsonArray());
		if (EmiGsonHelper.hasArray(json, "recipes")) {
			added.addAll(EmiGsonHelper.getArray(json, "recipes"));
		}
		for (JsonElement el : added) {
			Identifier id = EmiPort.id(el.getAsString());
			defaults.add(id);
		}
		JsonObject resolutions = EmiGsonHelper.getObject(json, "resolutions", new JsonObject());
		for (String key : resolutions.keySet()) {
			Identifier id = EmiPort.id(key);
			if ((resolutions.has(key) && resolutions.get(key).isJsonArray())) {
				defaults.add(id, resolutions.getAsJsonArray(key));
			}
		}
		JsonObject addedTags = EmiGsonHelper.getObject(json, "tags", new JsonObject());
		for (String key : addedTags.keySet()) {
			defaults.addTag(new JsonPrimitive(key), addedTags.get(key));
		}
	}
}
