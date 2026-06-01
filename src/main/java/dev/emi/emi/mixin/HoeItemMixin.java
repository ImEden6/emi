package dev.emi.emi.mixin;

import java.util.List;
import java.util.function.Consumer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import dev.emi.emi.platform.EmiClient;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.context.UseOnContext;

@Mixin(HoeItem.class)
public class HoeItemMixin {

	@Inject(at = @At("RETURN"), method = "changeIntoState(Lnet/minecraft/world/level/block/state/BlockState;)Ljava/util/function/Consumer;")
	private static void changeIntoState(BlockState result, CallbackInfoReturnable<Consumer<UseOnContext>> info) {
		EmiClient.HOE_ACTIONS.put(info.getReturnValue(), List.of(result.getBlock()));
	}

	@Inject(at = @At("RETURN"), method = "changeIntoStateAndDropItem(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/ItemLike;)Ljava/util/function/Consumer;")
	private static void changeIntoStateAndDropItem(BlockState result, ItemLike droppedItem,
			CallbackInfoReturnable<Consumer<UseOnContext>> info) {
		EmiClient.HOE_ACTIONS.put(info.getReturnValue(), List.of(droppedItem, result.getBlock()));
	}
}
