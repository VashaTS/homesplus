package com.sethome.test;

import com.mojang.brigadier.CommandDispatcher;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.world.flag.FeatureFlags;

/**
 * 26.4 no longer exposes the server's brigadier dispatcher (Commands.getDispatcher() was removed).
 * The tests need the int result of a command, so they run mod commands on a dispatcher that holds
 * everything registered through Fabric's CommandRegistrationCallback (that is where Homes+ registers).
 */
final class TestCommands {
	private static CommandDispatcher<CommandSourceStack> dispatcher;

	private TestCommands() {
	}

	static synchronized CommandDispatcher<CommandSourceStack> dispatcher() {
		if (dispatcher == null) {
			CommandDispatcher<CommandSourceStack> d = new CommandDispatcher<>();
			CommandRegistrationCallback.EVENT.invoker().register(d, CommandBuildContext.simple(FeatureFlags.DEFAULT_FLAGS), Commands.CommandSelection.DEDICATED);
			dispatcher = d;
		}
		return dispatcher;
	}
}
