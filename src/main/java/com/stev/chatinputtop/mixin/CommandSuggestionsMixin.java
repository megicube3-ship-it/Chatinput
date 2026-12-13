package com.stev.chatinputtop.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.CommandSuggestions;
import net.minecraft.client.gui.screens.ChatScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/**
 * Saat anchorToBottom = false, vanilla menaruh daftar saran di y = 72 (untuk command block).
 * Khusus layar chat, ganti jadi tepat di bawah kolom ketik (y = 2 + 12).
 */
@Mixin(CommandSuggestions.class)
public abstract class CommandSuggestionsMixin {

	@ModifyConstant(method = "showSuggestions", constant = @Constant(intValue = 72), require = 0)
	private int chatinputtop$suggestionY(int original) {
		return Minecraft.getInstance().screen instanceof ChatScreen ? 14 : original;
	}
}
