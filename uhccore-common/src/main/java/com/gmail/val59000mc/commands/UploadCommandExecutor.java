package com.gmail.val59000mc.commands;

import com.gmail.val59000mc.UhcCore;
import com.gmail.val59000mc.languages.Lang;
import com.gmail.val59000mc.utils.FileUtils;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

import java.io.*;
import java.util.logging.Level;
import java.util.logging.Logger;

public class UploadCommandExecutor implements CommandExecutor{

	private static final Logger LOGGER = Logger.getLogger(UploadCommandExecutor.class.getCanonicalName());

	private enum FileType{
		LOG("logs/latest.log", false),
		SERVER("server.properties", false),
		CONFIG("config.yml", true),
		STORAGE("storage.yml", true),
		KITS("kits.yml", true),
		CRAFTS("crafts.yml", true),
		LANG("lang.yml", true),
		SCOREBOARD("scoreboard.yml", true),
		FLOWERPOWER("flowerpower.yml", true),
		SCENARIOS("scenarios.yml", true);

		private final String path;
		private final boolean dataFolder;

		FileType(String path, boolean dataFolder){
			this.path = path;
			this.dataFolder = dataFolder;
		}

		public File getFile(){
			if (dataFolder){
				return new File(UhcCore.getPlugin().getDataFolder(), path);
			}
			return new File(path);
		}
	}

	@Override
	public boolean onCommand(CommandSender sender, Command command, String label, String[] args){
		if (args.length != 1){
			sender.sendMessage(Lang.COMMAND_UPLOAD_USAGE);
			return true;
		}

		FileType fileType;

		try {
			fileType = FileType.valueOf(args[0].toUpperCase());
		}catch (IllegalArgumentException ex){
			sender.sendMessage(Lang.COMMAND_UPLOAD_INVALID_TYPE);
			for (FileType type : FileType.values()){
				sender.sendMessage(Lang.COMMAND_UPLOAD_TYPE_ENTRY.replace("%type%", type.name().toLowerCase()));
			}
			return true;
		}

		sender.sendMessage(Lang.COMMAND_UPLOAD_UPLOADING.replace("%file%", String.valueOf(fileType.getFile())));

		String url;
		try {
			url = uploadFile(fileType);
		}catch (IOException ex){
			sender.sendMessage(Lang.COMMAND_UPLOAD_FAILED);
			LOGGER.log(Level.WARNING, "Unable to upload file", ex);
			return true;
		}

		sender.sendMessage(Lang.COMMAND_UPLOAD_URL.replace("%url%", url));
		return true;
	}

	private String uploadFile(FileType fileType) throws IOException{
		File file = fileType.getFile();

		LOGGER.info("Uploading file: " + file);

		BufferedReader reader = new BufferedReader(new FileReader(file));

		StringBuilder sb = new StringBuilder();
		String line;
		while ((line = reader.readLine()) != null){
			if (fileType == FileType.LOG || fileType == FileType.SERVER){
				sb.append(line.replaceAll("([0-9]{1,3}\\.){3}[0-9]{1,3}", "**.**.**.**"));
			}else {
				sb.append(line);
			}

			sb.append('\n');
		}

		reader.close();

		String url = FileUtils.uploadTextFile(sb);
		LOGGER.info("Successfully uploaded file: " + file);
		return url;
	}

}
