package dev.emi.emi.jemi;


import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.stack.serializer.EmiIngredientSerializer;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.ingredients.IIngredientHelper;
import mezz.jei.api.ingredients.IIngredientType;
import mezz.jei.api.ingredients.subtypes.UidContext;
import mezz.jei.api.runtime.IIngredientManager;
import dev.emi.emi.EmiGsonHelper;

@SuppressWarnings("rawtypes")
public class JemiStackSerializer implements EmiIngredientSerializer<JemiStack> {
	private final IIngredientManager manager;

	public JemiStackSerializer(IIngredientManager manager) {
		this.manager = manager;
	}

	@Override
	public String getType() {
		return "jemi";
	}
	
	private <T> EmiStack matchUid(IIngredientType<T> type, String uid, long amount) {
		IIngredientHelper<T> helper = manager.getIngredientHelper(type);
		for (T ingredient : manager.getAllIngredients(type)) {
			if (uid.equals(String.valueOf(helper.getUid(ingredient, UidContext.Ingredient)))) {
				return JemiUtil.getStack(type, ingredient).setAmount(amount);
			}
		}
		return EmiStack.EMPTY;
	}

	public EmiStack create(String uid, long amount) {
		for (IIngredientType<?> type : manager.getRegisteredIngredientTypes()) {
			if (type == VanillaTypes.ITEM_STACK || type == JemiUtil.getFluidType()) {
				continue;
			}
			@SuppressWarnings("unchecked")
			IIngredientType<Object> casted = (IIngredientType<Object>) type;
			EmiStack found = matchUid(casted, uid, amount);
			if (!found.isEmpty()) {
				return found;
			}
		}
		return EmiStack.EMPTY;
	}

	@Override
	public EmiIngredient deserialize(JsonElement element) {
		JsonObject json = element.getAsJsonObject();
		String uid = json.get("uid").getAsString();
		long amount = (json.has("amount") ? json.get("amount").getAsLong() : 1);
		float chance = (json.has("chance") ? json.get("chance").getAsFloat() : 1);
		EmiStack remainder = EmiStack.EMPTY;
		if (EmiGsonHelper.hasElement(json, "remainder")) {
			EmiIngredient ing = EmiIngredientSerializer.getDeserialized(json.get("remainder"));
			if (ing instanceof EmiStack stack) {
				remainder = stack;
			}
		}
		EmiStack stack = create(uid, amount);
		if (chance != 1) {
			stack.setChance(chance);
		}
		if (!remainder.isEmpty()) {
			stack.setRemainder(remainder);
		}
		return stack;
	}

	@Override
	public JsonElement serialize(JemiStack stack) {
		JsonObject json = new JsonObject();
		json.addProperty("type", getType());
		json.addProperty("uid", stack.getJeiUid());
		if (stack.getAmount() != 1) {
			json.addProperty("amount", stack.getAmount());
		}
		if (stack.getChance() != 1) {
			json.addProperty("chance", stack.getChance());
		}
		if (!stack.getRemainder().isEmpty()) {
			EmiStack remainder = stack.getRemainder();
			if (!remainder.getRemainder().isEmpty()) {
				remainder = remainder.copy().setRemainder(EmiStack.EMPTY);
			}
			if (remainder.getRemainder().isEmpty()) {
				JsonElement remainderElement = EmiIngredientSerializer.getSerialized(remainder);
				if (remainderElement != null) {
					json.add("remainder", remainderElement);
				}
			}
		}
		return json;
	}
}
