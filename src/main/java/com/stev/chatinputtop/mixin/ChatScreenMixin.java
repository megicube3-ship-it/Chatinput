package com.stev.chatinputtop.mixin;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Memindahkan HANYA kolom ketik chat ke atas layar.
 * Daftar pesan chat (ChatComponent) tidak disentuh sama sekali.
 */
@Mixin(ChatScreen.class)
public abstract class ChatScreenMixin extends Screen {

	private static final int TOP_Y = 2;

	@Shadow
	protected EditBox input;

	protected ChatScreenMixin(Component title) {
		super(title);
	}

	// Setelah init (dan setiap resize), pindahkan kolom ketik ke atas.
	@Inject(method = "init", at = @At("TAIL"))
	private void chatinputtop$moveField(CallbackInfo ci) {
		this.input.setY(TOP_Y);
	}

	// Latar gelap di belakang kolom ketik ikut dipindah ke atas.
	// require = 0: kalau bagian ini gagal cocok, mod tetap jalan (hanya latar yang tertinggal).
	@Redirect(
		method = "render",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;fill(IIIII)V"),
		require = 0
	)
	private void chatinputtop$moveBackground(GuiGraphics g, int x1, int y1, int x2, int y2, int color) {
		if (y1 == this.height - 14) {
			g.fill(x1, TOP_Y, x2, TOP_Y + 12, color);
		} else {
			g.fill(x1, y1, x2, y2, color);
		}
	}

	// Daftar saran command: jangan "menempel ke bawah" (muncul di atas kolom),
	// tapi menjalar ke bawah dari kolom ketik. Argumen ke-9 konstruktor
	// CommandSuggestions = anchorToBottom -> dibuat false.
	@ModifyArg(
		method = "init",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/gui/components/CommandSuggestions;<init>(Lnet/minecraft/client/Minecraft;Lnet/minecraft/client/gui/screens/Screen;Lnet/minecraft/client/gui/components/EditBox;Lnet/minecraft/client/gui/Font;ZZIIZI)V"
		),
		index = 8,
		require = 0
	)
	private boolean chatinputtop$suggestionsDownward(boolean anchorToBottom) {
		return false;
	}
}
