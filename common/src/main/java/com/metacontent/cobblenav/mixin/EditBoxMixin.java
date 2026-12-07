package com.metacontent.cobblenav.mixin;

import com.metacontent.cobblenav.client.gui.pokefinder.PokefinderScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(EditBox.class)
public abstract class EditBoxMixin {

	@ModifyArg(method = "renderWidget", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;fill(Lnet/minecraft/client/renderer/RenderType;IIIII)V"), index = 5)
	private int drawPokefinderCaret(int color) {
		return Minecraft.getInstance().screen instanceof PokefinderScreen screen ? screen.getColor() : color;
	}
}
