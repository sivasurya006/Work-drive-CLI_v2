package database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import app.exception.DuplicateResourceException;
import util.DriveFile;
import util.DriveFolder;
import util.Resource;
import util.ResourcePermission;
import util.ResourceType;
import util.SharedResource;
import util.User;


public class ResourceManager {
	
	private final Connection dbConnection;
	private static final Logger logger;
    private final UserManager userManager;
 // a common parent directory for all users
    private final static String ROOT_SPACE = "/home/siva-zstk432/eclipse-workspace/workdrive_v2/s/workdrive_v2/storage/user/users_spce/";
    
	static {
		logger = LogManager.getLogger("ResourceManager");
	}
	
	public ResourceManager() {		
		this.dbConnection = DataBaseManager.getInstance().getConnection();
		logger.info("DB Connection maked By ResourceManager");
		userManager = new UserManager();
	}
	
	public Resource createResource(String name,int ownerId,Integer parentId,ResourceType type) throws DuplicateResourceException{
		
		try(PreparedStatement preStatement = dbConnection.prepareStatement(Queries.insertResource,Statement.RETURN_GENERATED_KEYS)){
			
			preStatement.setString(1, name);
			preStatement.setString(2, type.name().toLowerCase());
			preStatement.setInt(3, ownerId);
			preStatement.setInt(4, ownerId);  // Last Modifier Id 
			Instant created_at = Instant.now();
			preStatement.setTimestamp(5, Timestamp.from(created_at));
			if(parentId == null || parentId == -1) {
				preStatement.setObject(6, null);
			}else {
				preStatement.setInt(6, parentId);
			}
			
			
			preStatement.executeUpdate();
			
			try(ResultSet rs = preStatement.getGeneratedKeys()){
				if(rs.next()) {
					logger.info("New Resource Created "+rs.getInt(1));
					return constructResource(rs.getInt(1), name, ownerId, created_at, parentId, type);
				}else {
					throw new SQLException("No resource id created.");
				}
			}
		} catch (SQLException e) {
			if(e.getErrorCode() == 1062) {
				logger.info("Creating resorce failed duplicate resource name",e);
				throw new DuplicateResourceException("Resource already exists");
			}
			logger.error("Creating resorce failed",e);
			return null;
		}
	}
	
	
	public Resource constructResource(int r_id,String name,int ownerId,Instant created_at,Integer parentId,ResourceType type) {
		Resource resource;
		if(type == ResourceType.FILE) {
			resource =  new DriveFile(r_id,name, ownerId, created_at, type);
			resource.setParentId(parentId);
		}else {
			resource =  new DriveFolder(r_id, name, ownerId, created_at, type);
			resource.setParentId(parentId);
		}
		return resource;
	}
	
	public String buildPath(String base,String name, int owner_id ,Integer parentId) {
		StringBuffer path = new StringBuffer(ROOT_SPACE).append(base);
		
		ArrayList<String> pathNames = new ArrayList<>();
		Integer curr_ParentId = parentId;
		
		while(curr_ParentId != null) {
			try(PreparedStatement preStatement = dbConnection.prepareStatement(Queries.selectName_ParentId_By_Owner_resourceId)){
				
				preStatement.setInt(1, owner_id);
				preStatement.setInt(2, curr_ParentId);   
				
				ResultSet  rs = preStatement.executeQuery();
				
				if(rs.next()) {
					pathNames.add(rs.getString("name"));
					curr_ParentId = rs.getObject("parent_id", Integer.class);
				}else {
					logger.error("Can't get name and parent_id from result set");
					return null;
				}
				
			} catch (SQLException e) {
				logger.error("Can't get Resource Name By Owner And Parent Id",e);
				return null;
			}
		}
		
		for(int i = pathNames.size()-1;i>=0;i--) {
			path.append("/").append(pathNames.get(i));
		}
		path.append("/").append(name);
		return path.toString();
	}

	public DriveFolder getChildResources(int owner_id, Integer parentId) {
		
		DriveFolder folder = null;
		
		try {
			
		if(parentId != null) {
			 try (PreparedStatement ps = dbConnection.prepareStatement(Queries.selectResource)) {
				 	ps.setInt(1, owner_id);
				 	ps.setInt(2, parentId);
	                
	                try (ResultSet rs = ps.executeQuery()) {
	                    if (rs.next()) {
	                        int r_id = rs.getInt("resource_id");
	                        String name = rs.getString("name");
	                        Instant instant = rs.getTimestamp("created_at").toInstant();
	                        Integer folderparentId = rs.getObject("parent_id", Integer.class);
	                        int folderOwnerId = rs.getInt("resource_id");
	                        int folderLastModifierId = rs.getInt("last_modifier_id");
	                        
	                        folder = new DriveFolder(r_id, name, folderOwnerId, instant, ResourceType.FOLDER);
	                        
	                        folder.setLastModifierId(folderLastModifierId);
	                        
	                        folder.setOwnerName(userManager.getNameAndEmailById(folderOwnerId));
	                        folder.setLastModifierName(userManager.getNameAndEmailById(folderLastModifierId));
	                        
	                        folder.setParentId(folderparentId);
	                    }
	                }
	            }
		}else {
			folder = new DriveFolder(-1, "cache_view", owner_id, null, ResourceType.FOLDER);
		}
		
		String query = (parentId == null) ? Queries.selectResourcesParentIsNull : Queries.selectChildResources; 
		
		try(PreparedStatement preStatement = dbConnection.prepareStatement(query)){

			preStatement.setInt(1,owner_id);
			if (parentId != null) {
				preStatement.setInt(2, parentId);
			}
			
			try(ResultSet rs = preStatement.executeQuery()){
				while(rs.next()) {
					
					int r_id = rs.getInt("resource_id");
					String name =  rs.getString("name");
					
					String ty = rs.getString("type");
					ResourceType type;
					if(ty.equals("file")) {
						type = ResourceType.FILE;
					}else {
						type = ResourceType.FOLDER;
					}
					
					int ownerId = rs.getInt("owner_id");
					int last_modifier_id = rs.getInt("last_modifier_id");
					Instant instant = rs.getTimestamp("created_at").toInstant();
					Integer parent_Id = rs.getObject("parent_id", Integer.class);
					
					Resource resource;
					
					if(type == ResourceType.FILE) {
						resource =  new DriveFile(r_id, name, ownerId, instant, type);
					}else {
						resource =  new DriveFolder(r_id, name, ownerId, instant, type);
					}
					
					resource.setLastModifierId(last_modifier_id);
					resource.setParentId(parent_Id);
					resource.setOwnerName(userManager.getNameAndEmailById(ownerId));
					resource.setLastModifierName(userManager.getNameAndEmailById(last_modifier_id));
					
					folder.addResource(resource);
				}
			}
			return folder;
			
		}
		}catch (SQLException e) {
			logger.error("Can't get Resource Name By Owner And Parent Id",e);
			return null;
		}
	}
	
	public boolean share(Resource resource, int senderId, int receiverId, ResourcePermission permission) throws DuplicateResourceException {
		try(PreparedStatement preStatement = dbConnection.prepareStatement(Queries.insertSharedResource)){
			
			preStatement.setInt(1, resource.getId());
			preStatement.setInt(2, receiverId);
			preStatement.setInt(3, senderId);
			preStatement.setString(4, permission.name().toLowerCase());
			
			preStatement.execute();
			
			return true;
			
		} catch (SQLException e) {
			if(e.getErrorCode() == 1062) {
				logger.info("Sharing resorce failed duplicate resource",e);
				throw new DuplicateResourceException("Resource already shared");
			}
			logger.error("Can't insert Shared Resource ",e);
			return false;
		}
	}

	public LinkedList<SharedResource> getSharedWithMeResources(int receiverId) {

		LinkedList<SharedResource> resources = new LinkedList<>();

		try (PreparedStatement ps = dbConnection.prepareStatement(Queries.selectSharedResource)) {

			ps.setInt(1, receiverId);

			try (ResultSet rs = ps.executeQuery()) {

				while (rs.next()) {

					int resourceId = rs.getInt("sr_resource_id");
					String perm = rs.getString("permission");

					ResourcePermission permission;
					if (perm.equals("view")) {
						permission = ResourcePermission.VIEW;
					} else if (perm.equals("write")) {
						permission = ResourcePermission.WRITE;
					} else {
						permission = ResourcePermission.SHARE;
					}

					String resourceName = rs.getString("resource_name");
					String resourceType = rs.getString("resource_type");
					int ownerId = rs.getInt("owner_id");
					Integer lastModifierId = rs.getObject("last_modifier_id", Integer.class);
					Instant createdAt = rs.getTimestamp("created_at").toInstant();

					String ownerName = rs.getString("owner_name");

					Resource resource;
					if (resourceType.equals("file")) {
						resource = new DriveFile(resourceId, resourceName, ownerId, createdAt, ResourceType.FILE);
					} else {
						resource = new DriveFolder(resourceId, resourceName, ownerId, createdAt, ResourceType.FOLDER);
					}

					resource.setOwnerName(ownerName);
					resource.setLastModifierId(lastModifierId);
					resource.setLastModifierName(userManager.getNameAndEmailById(lastModifierId));

					
					User sharedWith = userManager.getUserById(receiverId);

					resources.add(new SharedResource(resource, sharedWith, permission));
				}
			}

		} catch (SQLException e) {
			logger.error("Failed to get shared-with-me resources", e);
		}

		return resources;
	}


	public void setLastModifierId(int r_id, int user_id) {
	    try (PreparedStatement preStatement = dbConnection.prepareStatement(Queries.updateLastModifierId)) {

	        preStatement.setInt(1, user_id);
	        preStatement.setInt(2, r_id);

	        int updatedRows = preStatement.executeUpdate();

	        if (updatedRows == 0) {
	            logger.warn("No resource found to update last_modifier_id, resource_id: " + r_id);
	        }

	    } catch (SQLException e) {
	        //Foreign key violation (user not exist)
	        if (e.getErrorCode() == 1452) {
	            logger.error("Invalid user_id for last_modifier_id: " + user_id, e);
	            return;
	        }

	        logger.error("Failed to update last_modifier_id for resource_id: " + r_id, e);
	    }
	}

	public boolean updateSharedPermission(int resourceId, String email, ResourcePermission permission) {
		try {
	        int userId = userManager.getUserId(email);
	        if (userId == -1) {
	            logger.warn("User not found for email: " + email);
	            return false;
	        }
	        try (PreparedStatement ps = dbConnection.prepareStatement(Queries.updateSharedPermission)) {
	            ps.setString(1, permission.name().toLowerCase());
	            ps.setInt(2, resourceId);
	            ps.setInt(3, userId);
	            int updatedRows = ps.executeUpdate();

	            if (updatedRows == 0) {
	                logger.warn("No shared resource found to update permission, resource_id: " + resourceId + ", user_id: " + userId);
	                return false;
	            }
	            return true;
	        }
	    } catch (SQLException e) {
	        logger.error("Failed to update shared permission", e);
	        return false;
	    }
	}

	public boolean removeShared(int resourceId, String email) {
		 try {
		        int userId = userManager.getUserId(email);
		        if (userId == -1) {
		            logger.warn("User not found for email: " + email);
		            return false;
		        }
		        try (PreparedStatement ps = dbConnection.prepareStatement(Queries.removeShared)) {
		            ps.setInt(1, resourceId);
		            ps.setInt(2, userId);
		            int deletedRows = ps.executeUpdate();

		            if (deletedRows == 0) {
		                logger.warn("No shared resource found to remove, resource_id: " + resourceId + ", user_id: " + userId);
		                return false;
		            }
		            return true;
		        }
		    } catch (SQLException e) {
		        logger.error("Failed to remove shared resource", e);
		        return false;
		    }
	}

	public List<User> getSharedUsers(int resourceId) {
		List<User> users = new ArrayList<>();
	    try (PreparedStatement ps = dbConnection.prepareStatement(Queries.getSharedUsers)) {
	        ps.setInt(1, resourceId);
	        try (ResultSet rs = ps.executeQuery()) {
	            while (rs.next()) {
	                int userId = rs.getInt("user_id");
	                String name = rs.getString("name");
	                String email = rs.getString("email");
	                users.add(new User(userId, name, email));
	            }
	        }
	    } catch (SQLException e) {
	        logger.error("Failed to get shared users for resource_id: " + resourceId, e);
	    }

	    return users;
	}

	public LinkedList<SharedResource> getSharedByMeResources(int senderId) {

		LinkedList<SharedResource> resources = new LinkedList<>();

		try (PreparedStatement ps = dbConnection.prepareStatement(Queries.getSharedByMeResources)) {

			ps.setInt(1, senderId);

			try (ResultSet rs = ps.executeQuery()) {

				while (rs.next()) {

					int resourceId = rs.getInt("resource_id");

					String perm = rs.getString("permission");
					ResourcePermission permission = switch (perm) {
						case "view" -> ResourcePermission.VIEW;
						case "write" -> ResourcePermission.WRITE;
						default -> ResourcePermission.SHARE;
					};

					String resourceName = rs.getString("resource_name");
					String resourceType = rs.getString("resource_type");
					int ownerId = rs.getInt("owner_id");
					Integer lastModifierId = rs.getObject("last_modifier_id", Integer.class);
					Instant createdAt = rs.getTimestamp("created_at").toInstant();
					Integer parentId = rs.getObject("parent_id", Integer.class);

					Resource resource = resourceType.equals("file")
							? new DriveFile(resourceId, resourceName, ownerId, createdAt, ResourceType.FILE)
							: new DriveFolder(resourceId, resourceName, ownerId, createdAt, ResourceType.FOLDER);

					resource.setParentId(parentId);
					resource.setLastModifierId(lastModifierId);
					resource.setOwnerName(userManager.getNameAndEmailById(ownerId));
					resource.setLastModifierName(userManager.getNameAndEmailById(lastModifierId));

					
					int sharedUserId = rs.getInt("shared_with");
					String sharedUserName = rs.getString("shared_user_name");
					String sharedUserEmail = rs.getString("shared_user_email");

					User sharedWith = new User(sharedUserId, sharedUserName, sharedUserEmail);

					resources.add(new SharedResource(resource, sharedWith, permission));
				}
			}

		} catch (SQLException e) {
			logger.error("Failed to get shared by me resources for sender_id: " + senderId, e);
		}

		return resources;
	}

}
