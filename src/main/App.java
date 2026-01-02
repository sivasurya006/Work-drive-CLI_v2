package main;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.InputMismatchException;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;
import java.util.Scanner;
import java.util.Set;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import app.exception.DuplicateResourceException;
import app.exception.UserNotFoundException;
import io.FileManager;
import util.DriveFile;
import util.DriveFolder;
import util.Resource;
import util.ResourcePermission;
import util.ResourceType;
import util.SharedResource;
import util.Tab;
import util.UI;
import util.User;
import util.action.CreateResorcesAction;
import util.action.FileAction;
import util.action.HomeAction;
import util.action.MyFolderTabAction;
import util.action.SharedByMeAction;
import util.action.SharedWithMeAction;

public class App {

	private static final Logger logger;
	private static final Scanner scan;

	static {
		logger = LogManager.getLogger();
		scan = new Scanner(System.in);
	}

	private final User CURRENT_USER;
	private final StringBuilder currentPathVerbose; // Used for show path to user

	// the specific directory for this user.
	private final String USER_SPACE;

	// To navigate which view user see (Helpful for lookup database tables)
	private Tab currentTab;
	
	// CurrentParent Id Integer to create file from any folder
	private Integer curren_parent_id = null;
	// To have a cache of child resources
	private DriveFolder cachedFolder = null;
	private Integer cachedParentId = null; // cache key

	private LinkedList<SharedResource> sharedByMeCache = null;

	private final FileManager fileManager;

	// Constructor
	public App(User user, String userSapce) {
		this.CURRENT_USER = user;
		this.USER_SPACE = userSapce;

		this.fileManager = new FileManager();

		this.currentPathVerbose = new StringBuilder();
		currentPathVerbose.append(user.getName()).append("~$/");

		logger.info("App created successfully for user " + user.getId());

	}

	public void starApp() {
		
		logger.info("App started successfully");

		while (true) {
			UI.home();
			System.out.print("Enter your option : ");
			int opt = 0;
			try {
				opt = scan.nextInt();
			} catch (InputMismatchException e) {
				System.out.println("Invalid option.\nPlease Try again!");
				continue;
			} finally {
				scan.nextLine();
			}

			var action = HomeAction.getAction(opt);

			switch (action) {
			case MY_FOLDER: {
				switchTab(Tab.MY_FOLDER);
				logger.trace("Opening my folder tab");
				myFolder(); // FIXME : Currently worked on here // Folder sharing is pending // fix path on
							// direct root
				break;
			}
			// TODO : Implement from Here
			case SHARED_WITH_ME: {
				switchTab(Tab.SHARED_WITH_ME);
				sharedWithMe();
				break;
			}

			case SHARED_BY_ME: {
				switchTab(Tab.SHARED_BY_ME);
				openSharedByMe();
				break;
			}
			case LOGOUT: {
				logger.info("Loged out user : " + CURRENT_USER.getEmail());
				System.out.print("Loging out.....");
				return;
			}
			case EXIT: {
				logger.info("App Closed");
				System.out.println("Exiting.....");
				System.exit(0);
			}
			default:
				System.out.println("\nInvalid option.\nPlease try again!");
			}
		}
	}

	private void openSharedByMe() {
		while (true) {
			UI.sharedBanner();
			System.out.printf("---- %s ----\n", currentPathVerbose.toString());
			UI.sharedByMe();
			System.out.print("Enter your option : ");
			int opt = 0;
			try {
				opt = scan.nextInt();
			} catch (InputMismatchException e) {
				System.out.println("Invalid option.\nPlease Try again!");
				continue;
			} finally {
				scan.nextLine();
			}

			var action = SharedByMeAction.getAction(opt);

			switch (action) {
			case OPEN: {
				openSharedByMeResource();
				break;
			}
			case SHOW_ALL_FILES: {
				showAllSharedFiles();
				break;
			}
			case VIEW_ALL_SHARED_MEMBERS: {
				viewAllSharedMembers();
				break;
			}
			case UPDATE_PERMISSION: {
				updateSharedPermission();
				break;
			}
			case STOP_SHARE: {
				stopSharingResource();
				break;
			}
			case BACK: {
				return;
			}
			case INVALID_OPTION: {
				System.out.println("Invalid option. Please try again.");
				break;
			}
			}

		}
	}

	private void openSharedByMeResource() {
		boolean available = listSharedByMe(true, true);
		if (!available) {
			System.out.println("No shared resources found.");
			return;
		}

		System.out.print("Enter resource name : ");
		String name = scan.nextLine();

		SharedResource sharedResource = getSharedByMeResource(name);

		if (sharedResource == null) {
			System.out.println("No resource found.");
			return;
		}

		Resource res = sharedResource.getResource();

		if (res instanceof DriveFile df) {
			openFile(df, true, true, true); // owner → all permissions
		} else {
			System.out.println("This resource is not a file.");
		}
	}
	private boolean listSharedByMe(boolean listFiles, boolean listFolders) {

		boolean available = false;

		boolean needReload = sharedByMeCache == null;

		if (needReload) {
			System.out.println("Shared by me Loaded");
			sharedByMeCache = fileManager.getSharedByMeResources(CURRENT_USER.getId());
		}

		System.out.printf("%-25s %-10s %-15s%n", "Name", "Type", "Shared With");
		System.out.printf("%-25s %-10s %-15s%n",
				"-------------------------", "----------", "---------------");

		Set<Integer> printed = new HashSet<>();

		for (SharedResource r : sharedByMeCache) {

			int resId = r.getResource().getId();

			if (printed.contains(resId))
				continue;

			Resource res = r.getResource();

			// count users for this resource
			int count = 0;
			for (SharedResource sr : sharedByMeCache) {
				if (sr.getResource().getId() == resId)
					count++;
			}

			if (listFiles && res.getType() == ResourceType.FILE) {
				System.out.printf("%-25s %-10s %-15s%n",
						res.getName(), "file", count + " users");
				printed.add(resId);
				available = true;
			}

			if (listFolders && res.getType() == ResourceType.FOLDER) {
				System.out.printf("%-25s %-10s %-15s%n",
						res.getName(), "folder", count + " users");
				printed.add(resId);
				available = true;
			}
		}
		return available;
	}
	
	private SharedResource getSharedByMeResource(String name) {
		for (SharedResource r : sharedByMeCache) {
			if (r.getResource().getName().equals(name)) {
				return r;
			}
		}
		return null;
	}


	private void showAllSharedFiles() {
		boolean available = listSharedByMe(true, false);
		if (!available) {
			System.out.println("No shared files available.");
		}
	}

	private void viewAllSharedMembers() {

		boolean available = listSharedByMe(true, true);
		if (!available)
			return;

		System.out.print("Enter resource name : ");
		String name = scan.nextLine();

		Integer resId = null;

		for (SharedResource sr : sharedByMeCache) {
			if (sr.getResource().getName().equals(name)) {
				resId = sr.getResource().getId();
				break;
			}
		}

		if (resId == null) {
			System.out.println("No resource found.");
			return;
		}

		System.out.printf("%-20s %-30s %-10s%n",
				"Name", "Email", "Permission");
		System.out.printf("%-20s %-30s %-10s%n",
				"--------------------", "------------------------------", "----------");

		boolean found = false;

		for (SharedResource sr : sharedByMeCache) {
			if (sr.getResource().getId() == resId) {
				User u = sr.getSharedWith();
				System.out.printf("%-20s %-30s %-10s%n",
						u.getName(),
						u.getEmail(),
						sr.getResourcePermission().name());
				found = true;
			}
		}

		if (!found) {
			System.out.println("No users shared.");
		}
	}


	private void updateSharedPermission() {

		boolean available = listSharedByMe(true, true);
		if (!available)
			return;

		System.out.print("Enter resource name : ");
		String resName = scan.nextLine();

		SharedResource r = getSharedByMeResource(resName);
		if (r == null) {
			System.out.println("No resource found.");
			return;
		}
		
		List<User> users = fileManager.getSharedUsers(r.getResource().getId());

		if (users.isEmpty()) {
			System.out.println("No users shared.");
			return;
		}

		System.out.printf("%-20s %-30s%n", "Name", "Email");
		System.out.printf("%-20s %-30s%n", "--------------------", "------------------------------");

		for (User u : users) {
			System.out.printf("%-20s %-30s%n", u.getName(), u.getEmail());
		}

		System.out.print("Enter user email : ");
		String email = scan.nextLine();

		System.out.println("1.View\n2.Write\n3.Share");
		System.out.print("Enter new permission : ");

		int opt;
		try {
			opt = scan.nextInt();
			scan.nextLine();
		} catch (InputMismatchException e) {
			scan.nextLine();
			System.out.println("Invalid option.");
			return;
		}

		ResourcePermission permission = ResourcePermission.getAction(opt);

		boolean updated = fileManager.updateSharedPermission(r.getResource().getId(), email, permission);

		if (updated) {
			System.out.println("Permission updated successfully.");
			sharedByMeCache = null; // force reload
		} else {
			System.out.println("Permission update failed.");
		}
	}
	
	private void stopSharingResource() {

	    boolean available = listSharedByMe(true, true);
	    if (!available)
	        return;

	    System.out.print("Enter resource name: ");
	    String resName = scan.nextLine();

	    SharedResource r = getSharedByMeResource(resName);
	    if (r == null) {
	        System.out.println("No resource found.");
	        return;
	    }

	    List<User> sharedUsers = fileManager.getSharedUsers(r.getResource().getId());
	    if (sharedUsers.isEmpty()) {
	        System.out.println("This resource is not shared with anyone.");
	        return;
	    }

	    System.out.println("Currently shared with:");
	    for (User u : sharedUsers) {
	        System.out.println(" --- "+u.getEmail());
	    }

	    System.out.print("Enter user email to stop sharing: ");
	    String email = scan.nextLine();
	    
	    if (sharedUsers.stream().noneMatch(u -> u.getEmail().equals(email))) {
	        System.out.println("Email not found in shared list.");
	        return;
	    }

	    boolean removed = fileManager.removeShare(r.getResource().getId(), email);

	    if (removed) {
	        System.out.println("Sharing stopped successfully.");
	        sharedByMeCache = null;
	    } else {
	        System.out.println("Failed to stop sharing.");
	    }
	}


	private void sharedWithMe() {
		while (true) {
			UI.sharedWithMeBanner();
			System.out.printf("---- %s ----\n", currentPathVerbose.toString());
			UI.sharedWithMe();
			System.out.print("Enter your option : ");
			int opt = 0;
			try {
				opt = scan.nextInt();
			} catch (InputMismatchException e) {
				System.out.println("Invalid option.\nPlease Try again!");
				continue;
			} finally {
				scan.nextLine();
			}

			var action = SharedWithMeAction.getAction(opt);

			switch (action) {
			case OPEN:
				openSharedWithMe();
				break;
			case BACK:
				return;
			default:
				System.out.println("Invalid choice!");
			}
		}
	}

	private LinkedList<SharedResource> sharedWithMeCatch = null;

	private void openSharedWithMe() {
		boolean available = listSharedWithMe(true, true);
		if (available) {
			System.out.print("Enter resource name : ");
			String name = scan.nextLine();
			SharedResource sharedResource = getSharedResource(name);
			openSharedResource(sharedResource);
		} else {
			System.out.println("No resources available....!");
		}
	}

	@SuppressWarnings("incomplete-switch")
	private void openSharedResource(SharedResource sharedResource) {

		Resource resource = sharedResource.getResource();

		if (!(resource instanceof DriveFile driveFile)) {
			logger.error("This resource is not a file, cannot open id : " + resource.getId());
			System.out.println("This resource is not a file, cannot open.");
			return;
		}
		if (resource.getType() != ResourceType.FILE) {
			logger.error("Resource type mismatch, id : " + resource.getId());
			return;
		}
		boolean canView = false;
		boolean canWrite = false;
		boolean canShare = false;

		switch (sharedResource.getResourcePermission()) {
		case SHARE: {
			canShare = true;
		}
		case WRITE: {
			canWrite = true;
		}
		case VIEW: {
			canView = true;
		}
		}
		openFile(driveFile, canView, canWrite, canShare);
	}

	private SharedResource getSharedResource(String name) {
		for (SharedResource r : sharedWithMeCatch) {
			if (r.getResource().getName().equals(name)) {
				return r;
			}
		}
		return null;
	}

	private boolean listSharedWithMe(boolean listFiles, boolean listFolders) {
		boolean available = false;

		// To avoid frequent requests from database
		boolean needReload = sharedWithMeCatch == null;

		if (needReload) {
			System.out.println(" Shared with me Loaded");
			sharedWithMeCatch = fileManager.getSharedWithMeResources(CURRENT_USER.getId());
		}

		System.out.printf("%-25s %-10s%n", "Name", "Type");
		System.out.printf("%-25s %-10s%n", "-------------------------", "----------");

		for (SharedResource r : sharedWithMeCatch) {
			if (listFiles && r.getResource().getType() == ResourceType.FILE) {
				System.out.printf("%-25s %-10s%n", r.getResource().getName(), "file");
				available = true;
			}
			if (listFolders && r.getResource().getType() == ResourceType.FOLDER) {
				System.out.printf("%-25s %-10s%n", r.getResource().getName(), "folder");
				available = true;
			}
		}
		return available;
	}

	/* ============= Switching tabs ============= */
	private void switchTab(Tab tab) {
		if (currentTab == tab)
			return;
		currentTab = tab;
		logger.trace("Switched to " + tab.name());
		currentPathVerbose.setLength(0);

		switch (tab) {
		case MY_FOLDER: {
			currentPathVerbose.append("~$/mySpace");
			break;
		}
		case SHARED_WITH_ME: {
			currentPathVerbose.append("~$/shared_with_me");
			break;
		}
		case SHARED_BY_ME: {
			currentPathVerbose.append("~$/shared");
			break;
		}
		}

		System.out.println("Current Path ====> " + currentPathVerbose + "\n");
	}

	// Helper function for MY_FOLDER tab
	private void myFolder() {
		while (true) {
			UI.homeBanner();
			System.out.printf("---- %s ----\n", currentPathVerbose.toString());
			UI.myFolderMenu();
			System.out.print("Enter your option : ");
			int opt = 0;
			try {
				opt = scan.nextInt();
			} catch (InputMismatchException e) {
				System.out.println("Invalid option.\nPlease Try again!");
				continue;
			} finally {
				scan.nextLine();
			}

			var action = MyFolderTabAction.getAction(opt);

			switch (action) {
			case CREATE: {
				Resource resource = createResorces();
				if (resource != null && cachedFolder != null) {
					cachedFolder.addResource(resource);
				}
				if (resource != null) {
					if (resource.getType() == ResourceType.FILE) {
						System.out.println("File Created successfully..!");
					} else {
						System.out.println("Folder Created successfully..!");
					}
					break;
				}
				break;
			}
			case OPEN: { // TODO : current implementation
				open();
				break;
			}
			case CHANGE_FOLDER: {
				boolean available = listCurrentResorces(CURRENT_USER.getId(), curren_parent_id, false, true);
				if (!available) {
					System.out.println("No Folders Available in current Folder!");
				}
				System.out.println();
				System.out.println("Current Path ====> " + currentPathVerbose.toString() + "\n");
				System.out.print("Enter folder name (use ..  [to previous folder]) : ");
				String path = scan.nextLine();
				changeDirectory(path, CURRENT_USER.getId());
				break;
			}
			case BACK: {
				return;
			}
			default:
				throw new IllegalArgumentException("Unexpected value: " + action);
			}

		}
	}

	// Create File Or Folder
	private Resource createResorces() {
		logger.info("Create Resource Menu opened");
		while (true) {
			UI.createResorcesMenu();
			System.out.print("Enter your option : ");
			int opt = 0;
			try {
				opt = scan.nextInt();
			} catch (InputMismatchException e) {
				System.out.println("Enter valid option...");
			} finally {
				scan.nextLine();
			}

			var action = CreateResorcesAction.getAction(opt);

			switch (action) {
			case CREATE_FILE: {
				System.out.print("Enter file name : ");
				String name = scan.nextLine();
				try {
					return fileManager.createFile(CURRENT_USER.getId(), USER_SPACE, curren_parent_id, name);
				} catch (IOException | DuplicateResourceException e) {
					System.out.println(e.getMessage());
				}

				break;
			}
			case CREATE_FOLDER: {
				System.out.print("Enter folder name : ");
				String name = scan.nextLine();
				try {
					return fileManager.createFolder(CURRENT_USER.getId(), USER_SPACE, curren_parent_id, name);
				} catch (IOException | DuplicateResourceException e) {
					System.out.println(e.getMessage());
				}
				break;
			}
			case BACK: {
				return null;
			}
			default:
				System.out.println("Invalid option try again..!");
			}

		}
	}

	// open File Or Folder
	public void open() {
		logger.trace("Open clicked");
		boolean available = listCurrentResorces(CURRENT_USER.getId(), curren_parent_id, true, true);

		if (!available)
			return;

		System.out.print("Enter resource name : ");
		String name = scan.nextLine();
		Resource res = getResource(name);
		if (res == null) {
			System.out.println("No resource found...");
		} else {
			if (res.getType() == ResourceType.FILE) {

				if (res instanceof DriveFile df) {
					openFile(df, true, true, true); // all True Because he is the owner
				} else {
					logger.error("This resource is not a file, cannot open id : " + res.getId());
					System.out.println("This resource is not a file, cannot open.");
				}

			} else {
				if (res instanceof DriveFolder df) {
					openFolder(df); // all True Because he is the owner
				} else {
					System.out.println("This resource is not a folder, cannot open id :" + res.getId());
				}
			}
		}

	}

	private void openFolder(DriveFolder folder) {
		while (true) {
			System.out.println("\n1. Open\n2. Info");
			System.out.print("\nEnter your option : ");
			int opt = 0;
			try {
				opt = scan.nextInt();
			} catch (InputMismatchException e) {
				System.out.println("Invalid option.\nPlease Try again!");
				return;
			} finally {
				scan.nextLine();
			}
			switch (opt) {
			case 1:
				changeDirectory(folder.getName(), CURRENT_USER.getId());
				System.out.println("Current Path ====> " + currentPathVerbose.toString() + "\n");
				return;
			case 2:
				folder.displayInfo();
				break;
			default:
				System.out.println("Invalid option.\nPlease Try again!");
				break;
			}
		}
	}

	private void changeDirectory(String name, int owner_id) {
		logger.trace("Changing Dir");
		if (name.equals("..")) {
			if (cachedFolder.getId() == -1) { // Note : for root cache view I use id as -1;
				System.out.println("Already in root folder");
				return;
			}
			cachedFolder = fileManager.getChildResources(owner_id, cachedFolder.getParentId());
			cachedParentId = cachedFolder.getId();
			curren_parent_id = cachedParentId;
			currentPathVerbose.delete(currentPathVerbose.lastIndexOf("/"), currentPathVerbose.length());
			return;
		}
		for (Resource res : cachedFolder.getResources()) {

			if (res.getType() == ResourceType.FOLDER && res.getName().equalsIgnoreCase(name)) {

				cachedFolder = fileManager.getChildResources(owner_id, res.getId());
				curren_parent_id = res.getId();
				cachedParentId = curren_parent_id;
				currentPathVerbose.append("/").append(res.getName());
				return;
			}
		}
		System.out.println("No such folder: " + name);
	}

	private Resource getResource(String name) {
		for (Resource r : cachedFolder.getResources()) {
			if (r.getName().equals(name)) {
				return r;
			}
		}
		return null;
	}

	private void openFile(DriveFile file, boolean read, boolean write, boolean share) {
		while (true) {
			UI.fileOperations(read, write, share);
			System.out.print("\nEnter your option : ");
			int opt = 0;
			try {
				opt = scan.nextInt();
			} catch (InputMismatchException e) {
				System.out.println("Invalid option.\nPlease Try again!");
				return;
			} finally {
				scan.nextLine();
			}
			List<FileAction> actions = fileOperations(read, write, share);
			FileAction action = (opt >= 1 && opt <= actions.size()) ? actions.get(opt - 1) : FileAction.INVALID;

			switch (action) {
			case VIEW: {
				if (read) {
					System.out.println("\n--------- Content ------\n");
					String content;
					try {
						if (currentTab == Tab.SHARED_WITH_ME) {
							String senderSpace = file.getOwnerName() + file.getOwnerId();
							content = fileManager.readFile(senderSpace, file);
						} else {
							content = fileManager.readFile(USER_SPACE, file);
						}
					} catch (IOException e) {
						logger.error(e.getMessage(), e);
						System.out.println("Can't read file! Please try Again.");
						break;
					}
					if (content != null) {
						logger.info("File " + file.getId() + " readed by " + CURRENT_USER.getId());
						System.out.println(content);
					}
				} else {
					System.out.println("You don't have a read Permission.");
				}
				break;
			}
			case WRITE: {
				if (read && write) {
					write(file);
				} else {
					System.out.println("You don't have a write Permission.");
				}
				break;
			}
			case SHARE: {
				if (read && write && share) {
					if (share(file)) {
						System.out.println("Shared Successfully...");
					} else {
						System.out.println("File not shared....");
					}
				}
				break;
			}
			case INFO: {
				file.displayInfo();
				break;
			}
			case BACK: {
				return;
			}
			default: {
				System.out.println("\nInvalid Option\n");
			}
			}
		}
	}

	private boolean share(DriveFile file) {
		System.out.print("Enter email of user you want to share : ");
		String email = scan.nextLine();
		if (email.equals(CURRENT_USER.getEmail())) {
			System.out.print("\nLooks like you entered your own email!\n");
			return false;
		}

		System.out.println("Which permission you want to share? ");

		int per = 0;
		do {
			System.out.println("1.Read\n2.Read & Write\n3.Organize\n");
			System.out.print("Enter your option : ");
			try {
				per = scan.nextInt();
				scan.nextLine();
			} catch (InputMismatchException e) {
				scan.nextLine();
				System.out.println("\nEnter valid option...\n");
				continue;
			}
			if (!(per > 0 && per < 3)) {
				System.out.println("\nEnter valid option...\n");
			}
		} while (!(per > 0 && per < 4));

		var permission = ResourcePermission.getAction(per);

		try {
			return fileManager.shareFile(file, CURRENT_USER.getId(), email, permission);
		} catch (UserNotFoundException | DuplicateResourceException e) {
			System.out.println(e.getMessage());
			return false;
		}
	}

	private void write(DriveFile file) {
		System.out.println("Enter content use (\\n) for nextLine");
		String content = scan.nextLine();
		System.out.print("Do you want Override? [y - override || default - append] : ");
		char ch = 'n';
		try {
			ch = scan.nextLine().toLowerCase().charAt(0);
		} catch (StringIndexOutOfBoundsException e) {
			System.out.println("Selected append");
		}
		boolean override = ch == 'y';
		try {
			if (currentTab == Tab.SHARED_WITH_ME) {
				String senderSpace = file.getOwnerName() + file.getOwnerId();
				fileManager.writeFile(senderSpace, file, content, !override);
				fileManager.setLastModfifierId(file, CURRENT_USER.getId());
			} else {
				fileManager.writeFile(USER_SPACE, file, content, !override);
			}
			logger.info("File " + file.getId() + " writed by " + CURRENT_USER.getId());
			System.out.println("\nContent writed..\n");
		} catch (IOException e) {
			logger.error(e.getMessage(), e);
			System.out.println("Can't read file! Please try Again.");
		}

	}

	public static List<FileAction> fileOperations(boolean read, boolean write, boolean share) {
		List<FileAction> actions = new ArrayList<>();
		if (read) {
			actions.add(FileAction.VIEW);
		}
		if (write) {
			actions.add(FileAction.WRITE);
		}
		if (share) {
			actions.add(FileAction.SHARE);
		}
		actions.add(FileAction.INFO);
		actions.add(FileAction.BACK);

		return actions;
	}

	/* ======== Listing Current Folder and Files ============== */
	private boolean listCurrentResorces(int owner_id, Integer parentId, boolean listFiles, boolean listFolders) {

		// To avoid frequent requests from database
		boolean needReload = cachedFolder == null || !Objects.equals(parentId, cachedParentId);

		if (needReload) {
			System.out.println("Laoded");
			cachedFolder = fileManager.getChildResources(owner_id, parentId);
			cachedParentId = parentId;
		}

		return listResources(cachedFolder, listFiles, listFolders);
	}

	private boolean listResources(DriveFolder folder, boolean listFiles, boolean listFolders) {
		boolean available = false;
		if (folder == null || folder.isEmpty()) {
			System.out.println("\n---- No Resorces available ----\n");
		} else {
			System.out.printf("%-25s %-10s%n", "Name", "Type");
			System.out.printf("%-25s %-10s%n", "-------------------------", "----------");

			logger.trace("Listing res : " + folder.getResources());

			for (Resource r : folder.getResources()) {
				if (listFiles && r.getType() == ResourceType.FILE) {
					System.out.printf("%-25s %-10s%n", r.getName(), "file");
					available = true;
				}
				if (listFolders && r.getType() == ResourceType.FOLDER) {
					System.out.printf("%-25s %-10s%n", r.getName(), "folder");
					available = true;
				}
			}
		}
		return available;
	}

}
