package io;

import java.io.File;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import util.User;

public class StorageManager {

	private static final Logger logger;
	private static final File USER_SPACE;

	static {
		USER_SPACE = new File("storage/user/users_spce");
		logger = LogManager.getLogger("StorageManager");

		if(USER_SPACE.mkdirs()) {
			logger.info("User Space Root Folders Created Sucessfully");
		}else {
			logger.info("User Space Root Folders alredy Created");
		}
		
	}

	public static File createUserSpace(User user) {
		File newUserSpace = new File(USER_SPACE, user.getName() + user.getId());
		if (newUserSpace.mkdir()) {
			File userArea = new File(newUserSpace, "space");
			logger.info("New user space created"+USER_SPACE + user.getName() + user.getId());
			return userArea.getAbsoluteFile();
		}
		logger.warn("Can't create User Space. Duplicate space occured", USER_SPACE + user.getName() + user.getId());
		return null;
	}

	public static File getUserSpace(User user) {
		for (String file : USER_SPACE.list()) {
			if (file.equals(user.getName() + user.getId())) {
				logger.info("User space selected"+USER_SPACE + user.getName() + user.getId());
				return new File(USER_SPACE.getPath() + "/" + file, "/space").getAbsoluteFile();
			}
		}
		logger.warn("Can't get User Space for user : "+user.getId());
		return null;
	}

}
