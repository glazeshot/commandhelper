package com.kip.commandhelper.mixin;

import com.kip.commandhelper.CommandHelperScreen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChatScreen.class)
public abstract class ChatScreenMixin extends Screen {
    @Shadow protected EditBox input;

    protected ChatScreenMixin(Component title) {
        super(title);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void commandhelper$addButton(CallbackInfo ci) {
        this.addRenderableWidget(Button.builder(Component.literal("Command Helper"),
                        b -> CommandHelperScreen.open(this, text -> CommandHelperScreen.fill(this.input, text, true)))
                .bounds(this.width - 112, this.height - 40, 108, 20)
                .build());
    }
}
