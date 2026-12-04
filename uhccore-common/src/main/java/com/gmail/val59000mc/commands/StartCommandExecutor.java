package com.gmail.val59000mc.commands;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

import com.gmail.val59000mc.languages.Lang;
import com.gmail.val59000mc.tasks.PreStartTask;

public class StartCommandExecutor implements CommandExecutor{

	@Override
	public boolean onCommand(CommandSender sender, Command command, String s, String[] args) {
		sender.sendMessage(Lang.COMMAND_START_TOGGLED);
		PreStartTask.toggleForce();
		return true;
	}

}
