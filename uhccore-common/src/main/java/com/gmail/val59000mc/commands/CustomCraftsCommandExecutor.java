package com.gmail.val59000mc.commands;

import com.gmail.val59000mc.customitems.Craft;
import com.gmail.val59000mc.customitems.CraftsManager;
import com.gmail.val59000mc.languages.Lang;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class CustomCraftsCommandExecutor implements CommandExecutor{

	private final Map<UUID, Craft.Builder> craftCreators;

	public CustomCraftsCommandExecutor(){
		craftCreators = new HashMap<>();
	}

	@Override
	public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
		if (!(sender instanceof Player)){
			sender.sendMessage(Lang.COMMAND_ONLY_PLAYERS_PERIOD);
			return true;
		}

		Player player = (Player) sender;

		if (args.length == 0){
			if (!CraftsManager.isAtLeastOneCraft()){
				// no crafts
				player.sendMessage(Lang.COMMAND_RECIPES_ERROR);
				return true;
			}

			CraftsManager.openCraftBookInventory(player);
			return true;
		}

		if (!player.hasPermission("uhc-core.commands.craft.create")){
			player.sendMessage(Lang.COMMAND_CRAFT_NO_PERMISSION);
			return true;
		}

		if (args[0].equalsIgnoreCase("name")){
			if (args.length != 2){
				player.sendMessage(Lang.COMMAND_CRAFT_NAME_USAGE);
				return true;
			}

			getCraftCreator(player).setCraftName(args[1]);
			player.sendMessage(Lang.COMMAND_CRAFT_NAME_CHANGED.replace("%name%", args[1]));
			return true;
		}

		if (args[0].equalsIgnoreCase("item")){
			if (args.length != 2){
				player.sendMessage(Lang.COMMAND_CRAFT_ITEM_USAGE);
				return true;
			}

			int number;
			ItemStack item = player.getItemInHand();

			try {
				number = Integer.parseInt(args[1]);
				if (number < 1 || number > 9) throw new IllegalArgumentException();
			}catch (IllegalArgumentException ex){
				player.sendMessage(Lang.COMMAND_CRAFT_ITEM_USAGE);
				return true;
			}

			getCraftCreator(player).setRecipeItem(number-1, item);
			player.sendMessage(Lang.COMMAND_CRAFT_ITEM_SET.replace("%number%", String.valueOf(number)).replace("%item%", String.valueOf(item.getType())));
			return true;
		}

		if (args[0].equalsIgnoreCase("craft")){
			getCraftCreator(player).setCraft(player.getItemInHand());
			player.sendMessage(Lang.COMMAND_CRAFT_CRAFT_SET.replace("%item%", String.valueOf(player.getItemInHand().getType())));
			return true;
		}

		// limit
		if (args[0].equalsIgnoreCase("limit")){
			if (args.length != 2){
				player.sendMessage(Lang.COMMAND_CRAFT_LIMIT_USAGE);
				return true;
			}

			int number;

			try {
				number = Integer.parseInt(args[1]);
			}catch (IllegalArgumentException ex){
				player.sendMessage(Lang.COMMAND_CRAFT_LIMIT_USAGE);
				return true;
			}

			getCraftCreator(player).setCraftLimit(number);
			player.sendMessage(Lang.COMMAND_CRAFT_LIMIT_SET.replace("%limit%", String.valueOf(number)));
			return true;
		}

		// default name
		if (args[0].equalsIgnoreCase("default-name")){
			if (args.length != 2){
				player.sendMessage(Lang.COMMAND_CRAFT_DEFAULT_NAME_USAGE);
				return true;
			}

			boolean value;

			try {
				value = Boolean.parseBoolean(args[1]);
			}catch (IllegalArgumentException ex){
				player.sendMessage(Lang.COMMAND_CRAFT_DEFAULT_NAME_USAGE);
				return true;
			}

			getCraftCreator(player).useDefaultName(value);
			player.sendMessage(Lang.COMMAND_CRAFT_DEFAULT_NAME_SET.replace("%value%", String.valueOf(value)));
			return true;
		}

		if (args[0].equalsIgnoreCase("create")){
			Craft craft;

			try {
				craft = getCraftCreator(player).create();
				craftCreators.remove(player.getUniqueId());
			}catch (IllegalArgumentException ex){
				player.sendMessage(Lang.COMMAND_CRAFT_CREATE_ERROR.replace("%error%", String.valueOf(ex.getMessage())));
				return true;
			}

			CraftsManager.getCrafts().add(craft);

			CraftsManager.saveCraft(craft);

			CraftsManager.openCraftInventory(player, craft);
			return true;
		}

		player.sendMessage(Lang.COMMAND_CRAFT_HELP_HEADER);
		player.sendMessage(Lang.COMMAND_CRAFT_HELP_NAME);
		player.sendMessage(Lang.COMMAND_CRAFT_HELP_ITEM);
		player.sendMessage(Lang.COMMAND_CRAFT_HELP_CRAFT);
		player.sendMessage(Lang.COMMAND_CRAFT_HELP_LIMIT);
		player.sendMessage(Lang.COMMAND_CRAFT_HELP_DEFAULT_NAME);
		player.sendMessage(Lang.COMMAND_CRAFT_HELP_CREATE);
		return true;
	}

	private Craft.Builder getCraftCreator(Player player){
		if (!craftCreators.containsKey(player.getUniqueId())){
			craftCreators.put(player.getUniqueId(), new Craft.Builder());
		}
		return craftCreators.get(player.getUniqueId());
	}

}
