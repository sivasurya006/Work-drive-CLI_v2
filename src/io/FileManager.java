package io;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.LinkedList;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import app.exception.DuplicateResourceException;
import app.exception.UserNotFoundException;
import database.ResourceManager;
import database.UserManager;
import util.DriveFile;
import util.DriveFolder;
import util.Resource;
import util.ResourcePermission;
import util.ResourceType;
import util.SharedResource;
import util.User;

public class FileManager {

	private static final Logger logger;

	static {
		logger = LogManager.getLogger("ResourceManager");
	}

	private final ResourceManager resourceManager;
	private final UserManager userManager;

	public FileManager() {
		resourceManager = new ResourceManager();
		userManager = new UserManager();
	}

	public DriveFile createFile(int ownerId, String baseAdress, Integer parentId, String name)
			throws IOException, DuplicateResourceException {

		if (parentId != null && parentId == -1)
			parentId = null;

		String path = resourceManager.buildPath(baseAdress, name, ownerId, parentId);
		if (path == null) {
			throw new IOException("FileManager: file path not build.");
		}
		File file = new File(path);
		if (file.exists()) {
			throw new IOException("File already exist.");
		}
		try {
			file.createNewFile();
			logger.info("New file created on storage by " + ownerId);
			return (DriveFile) resourceManager.createResource(name, ownerId, parentId, ResourceType.FILE);
		} catch (IOException e) {
			throw new IOException("FileManager : Can't create the file." + e.getMessage());
		}
	}

	public DriveFolder createFolder(int ownerId, String baseAdress, Integer parentId, String name)
			throws IOException, DuplicateResourceException {

		if (parentId != null && parentId == -1)
			parentId = null;

		String path = resourceManager.buildPath(baseAdress, name, ownerId, parentId);
		if (path == null) {
			throw new IOException("FileManager: file path not build.");
		}
		File file = new File(path);

		if (file.exists()) {
			throw new IOException("Folde already exist.");
		}
		if (!file.mkdir()) {
			throw new IOException("FileManager : Can't create folder.");
		}
		logger.info("New folder created on storage by " + ownerId);
		return (DriveFolder) resourceManager.createResource(name, ownerId, parentId, ResourceType.FOLDER);
	}

	public DriveFolder getChildResources(int owner_id, Integer parentId) {
		return resourceManager.getChildResources(owner_id, parentId);
	}

	public String readFile(String base, DriveFile file) throws IOException {
		StringBuilder sb = new StringBuilder();
		String path = resourceManager.buildPath(base, file.getName(), file.getOwnerId(), file.getParentId());

		if (path == null) {
			throw new IOException("FileManager: file path not build.");
		}

		try (BufferedReader reader = new BufferedReader(new FileReader(path))) {
			String line;
			while ((line = reader.readLine()) != null) {
				sb.append(line).append(System.lineSeparator());
			}
		} catch (FileNotFoundException e) {
			throw new IOException("FileManager: Can't read file.", e);
		} catch (IOException e) {
			throw new IOException("FileManager: Error reading file.", e);
		}
		return sb.toString();
	}

	public void writeFile(String base, DriveFile file, String content, boolean override) throws IOException {
		String path = resourceManager.buildPath(base, file.getName(), file.getOwnerId(), file.getParentId());

		if (path == null) {
			throw new IOException("FileManager: file path not build.");
		}
		try (BufferedWriter writer = new BufferedWriter(new FileWriter(path, override))) {
			content = content.replace("\\n", "\n");
			writer.write(content);
			logger.info("New content writed on " + file.getId());
		} catch (IOException e) {
			throw new IOException("FileManager: can't write into file", e);
		}
	}

	public boolean shareFile(Resource resource, int senderId, String receiverEmail, ResourcePermission permission)
			throws UserNotFoundException, DuplicateResourceException {

		int receiverId = userManager.getUserId(receiverEmail);

		if (receiverId == -1) {
			throw new UserNotFoundException();
		}
		logger.info("A file shared by user " + senderId + " to " + receiverEmail);
		return resourceManager.share(resource, senderId, receiverId, permission);
	}

	public LinkedList<SharedResource> getSharedWithMeResources(int id) {
		return resourceManager.getSharedWithMeResources(id);
	}

	public void setLastModfifierId(DriveFile file, int id) {
		file.setLastModifierId(id);
		file.setLastModifierName(userManager.getNameAndEmailById(id));

		resourceManager.setLastModifierId(file.getId(), id);
	}

	public LinkedList<SharedResource> getSharedByMeResources(int id) {
		LinkedList<SharedResource> sharedList = new LinkedList<>();
		try {
			sharedList = resourceManager.getSharedByMeResources(id);
		} catch (Exception e) {
			logger.error("Failed to get resources shared by user: " + id, e);
		}
		return sharedList;
	}

	public List<User> getSharedUsers(int id) {
		try {
			return resourceManager.getSharedUsers(id);
		} catch (Exception e) {
			logger.error("Failed to get users for shared resource: " + id, e);
			return null;
		}
	}

	public boolean removeShare(int id, String email) {
		try {
			return resourceManager.removeShared(id, email);
		} catch (Exception e) {
			logger.error("Failed to remove share for resourceId: " + id + " email: " + email, e);
			return false;
		}
	}

	public boolean updateSharedPermission(int id, String email, ResourcePermission permission) {
		try {
			return resourceManager.updateSharedPermission(id, email, permission);
		} catch (Exception e) {
			logger.error("Failed to update shared permission for resourceId: " + id + " email: " + email, e);
			return false;
		}
	}
	

}
