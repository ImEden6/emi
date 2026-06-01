package dev.emi.emi.runtime;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;

import com.google.gson.Gson;
import com.google.gson.JsonObject;

import dev.emi.emi.bom.BoM;
import dev.emi.emi.EmiGsonHelper;

public class EmiPersistentData {
	public static final File FILE = new File("emi.json");
	public static final Gson GSON = new Gson().newBuilder().setPrettyPrinting().create();
	
	public static void save() {
		try {
			JsonObject json = new JsonObject();
			json.add("favorites", EmiFavorites.save());
			EmiSidebars.save(json);
			json.add("recipe_defaults", BoM.saveAdded());
			json.add("hidden_stacks", EmiHidden.save());
			FileWriter writer = new FileWriter(FILE);
			GSON.toJson(json, writer);
			writer.close();
		} catch (Exception e) {
			EmiLog.error("Failed to write persistent data", e);
		}
	}

	public static void load() {
		if (!FILE.exists()) {
			return;
		}
		try {
			JsonObject json = GSON.fromJson(new FileReader(FILE), JsonObject.class);
			if (EmiGsonHelper.hasArray(json, "favorites")) {
				EmiFavorites.load(EmiGsonHelper.getArray(json, "favorites"));
			}
			EmiSidebars.load(json);
			if ((json.has("recipe_defaults") && json.get("recipe_defaults").isJsonObject())) {
				BoM.loadAdded(EmiGsonHelper.getObject(json, "recipe_defaults"));
			}
			if (EmiGsonHelper.hasArray(json, "hidden_stacks")) {
				EmiHidden.load(EmiGsonHelper.getArray(json, "hidden_stacks"));
			}
		} catch (Exception e) {
			EmiLog.error("Failed to parse persistent data", e);
		}
	}
}
