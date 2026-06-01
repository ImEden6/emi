package dev.emi.emi;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.Reader;

public final class EmiGsonHelper {
	private EmiGsonHelper() {
	}

	public static boolean hasArray(JsonObject object, String key) {
		return object.has(key) && object.get(key).isJsonArray();
	}

	public static boolean hasElement(JsonObject object, String key) {
		return object.has(key);
	}

	public static boolean hasJsonObject(JsonObject object, String key) {
		return object.has(key) && object.get(key).isJsonObject();
	}

	public static boolean hasNumber(JsonObject object, String key) {
		return object.has(key) && object.get(key).isJsonPrimitive() && object.get(key).getAsJsonPrimitive().isNumber();
	}

	public static boolean hasString(JsonObject object, String key) {
		return object.has(key) && object.get(key).isJsonPrimitive() && object.get(key).getAsJsonPrimitive().isString();
	}

	public static JsonArray getArray(JsonObject object, String key) {
		return object.getAsJsonArray(key);
	}

	public static JsonArray getArray(JsonObject object, String key, JsonArray fallback) {
		return hasArray(object, key) ? object.getAsJsonArray(key) : fallback;
	}

	public static JsonObject getObject(JsonObject object, String key) {
		return object.getAsJsonObject(key);
	}

	public static JsonObject getObject(JsonObject object, String key, JsonObject fallback) {
		return hasJsonObject(object, key) ? object.getAsJsonObject(key) : fallback;
	}

	public static String getString(JsonObject object, String key) {
		return object.get(key).getAsString();
	}

	public static String getString(JsonObject object, String key, String fallback) {
		return hasString(object, key) ? object.get(key).getAsString() : fallback;
	}

	public static boolean getBoolean(JsonObject object, String key, boolean fallback) {
		return hasElement(object, key) ? object.get(key).getAsBoolean() : fallback;
	}

	public static long getLong(JsonObject object, String key, long fallback) {
		return hasNumber(object, key) ? object.get(key).getAsLong() : fallback;
	}

	public static float getFloat(JsonObject object, String key, float fallback) {
		return hasNumber(object, key) ? object.get(key).getAsFloat() : fallback;
	}

	public static <T> T deserialize(Gson gson, Reader reader, Class<T> type) {
		return gson.fromJson(reader, type);
	}

	public static JsonObject parse(String json) {
		return JsonParser.parseString(json).getAsJsonObject();
	}
}
