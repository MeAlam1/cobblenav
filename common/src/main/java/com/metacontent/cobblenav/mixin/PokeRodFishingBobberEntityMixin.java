package com.metacontent.cobblenav.mixin;

import com.cobblemon.mod.common.entity.fishing.PokeRodFishingBobberEntity;
import com.metacontent.cobblenav.duck.PokeRodFishingBobberEntityDuck;
import com.metacontent.cobblenav.event.CobblenavEvents;
import com.metacontent.cobblenav.event.FishTravelStartedEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PokeRodFishingBobberEntity.class)
public abstract class PokeRodFishingBobberEntityMixin implements PokeRodFishingBobberEntityDuck {

	@Shadow
	private int fishTravelCountdown;

	@Unique
	private int cobblenav$travelCountdownBeforeTick;

	@Inject(method = "tickFishingLogic", at = @At("HEAD"))
	protected void rememberTravelCountdown(BlockPos pos, CallbackInfo ci) {
		cobblenav$travelCountdownBeforeTick = fishTravelCountdown;
	}

	@Inject(method = "tickFishingLogic", at = @At("RETURN"))
	protected void detectTravelStart(BlockPos pos, CallbackInfo ci) {
		if (cobblenav$travelCountdownBeforeTick > 0 || fishTravelCountdown <= 0) return;
		if (((PokeRodFishingBobberEntity) (Object) this).getPlayerOwner() instanceof ServerPlayer player) {
			CobblenavEvents.INSTANCE.getFISH_TRAVEL_STARTED().emit(new FishTravelStartedEvent(player));
		}
	}

	@Override
	public boolean cobblenav$isTraveling() {
		return fishTravelCountdown > 0;
	}
}
