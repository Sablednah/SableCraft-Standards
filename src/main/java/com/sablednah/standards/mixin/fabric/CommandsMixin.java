package com.sablednah.standards.mixin.fabric;

import com.mojang.brigadier.ParseResults;
import com.sablednah.standards.platform.FabricHooks;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * FABRIC LINE ONLY: NeoForge's {@code CommandEvent}. {@code performCommand} is where every typed
 * and every function-run command passes, which is the whole point of {@code CommandTrace}: a
 * teleport made by any mod during a command is labelled on the /back trail without that mod
 * having heard of us.
 */
@Mixin(Commands.class)
public abstract class CommandsMixin {

    // 1.20.1: performCommand returns the command's int result (void from 1.20.3), so the callback
    // is the Returnable form. A plain CallbackInfo is an "Invalid descriptor" that only a real
    // (production) server reports - the dev run with defaultRequire would too, but only if run.
    @Inject(method = "performCommand", at = @At("HEAD"))
    private void standards$commandStarting(ParseResults<CommandSourceStack> parse, String line,
            CallbackInfoReturnable<Integer> ci) {
        FabricHooks.commandStarting.accept(parse.getContext().getSource(), line);
    }
}
