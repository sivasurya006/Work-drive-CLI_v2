package database;

public class Queries {
	
	// Resource queries
	
	public static final String insertResource = "INSERT INTO resources (name,type,owner_id,last_modifier_id,created_at,parent_id) values  (?,?,?,?,?,?)";
	public static final String selectName_ParentId_By_Owner_resourceId = "SELECT name , parent_id FROM resources WHERE owner_id = ? AND resource_id = ?";
	public static final String selectResource = "SELECT * FROM resources WHERE owner_id = ? AND resource_id = ?";
	public static final String selectChildResources= "SELECT * FROM resources WHERE owner_id = ? AND parent_id = ?";
	public static final String selectResourcesParentIsNull = "SELECT * FROM resources WHERE owner_id = ? AND parent_id is null";
	public static final String insertSharedResource = "INSERT INTO shared_resources (resource_id,shared_with,shared_by,permission) VALUES (? , ? ,?, ?)";
	public static final String selectSharedResource =
		    "SELECT " +
		    "sr.resource_id AS sr_resource_id, " +
		    "sr.shared_with, " +
		    "sr.shared_by, " +
		    "sr.permission, " +

		    "r.name AS resource_name, " +
		    "r.type AS resource_type, " +
		    "r.owner_id, " +
		    "r.last_modifier_id, " +
		    "r.created_at, " +
		    "r.parent_id, " +

		    "owner.user_id AS owner_user_id, " +
		    "owner.name AS owner_name, " +
		    "owner.email AS owner_email " +

		    "FROM shared_resources sr " +
		    "JOIN resources r ON sr.resource_id = r.resource_id " +
		    "JOIN users owner ON r.owner_id = owner.user_id " +
		    "WHERE sr.shared_with = ?";

	public static final String updateLastModifierId = "UPDATE resources SET last_modifier_id = ? WHERE resource_id = ?";
    public static final String updateSharedPermission = "UPDATE shared_resources SET permission = ? WHERE resource_id = ? AND shared_with = ?";
    public static final String removeShared = "DELETE FROM shared_resources WHERE resource_id = ? AND shared_with = ?";
    public static final String getSharedUsers = "SELECT u.user_id, u.name, u.email FROM shared_resources sr JOIN users u ON sr.shared_with = u.user_id WHERE sr.resource_id = ?";
    public static final String getSharedByMeResources = "SELECT sr.resource_id, sr.permission, sr.shared_with, r.name AS resource_name, r.type AS resource_type, r.owner_id, r.last_modifier_id, "
    		+ "r.created_at, r.parent_id, u.name AS shared_user_name, u.email AS shared_user_email FROM shared_resources sr JOIN"
    		+ " resources r ON sr.resource_id = r.resource_id JOIN users u ON sr.shared_with = u.user_id WHERE "
    		+ "sr.shared_by = ?";

    
    
    // User queries
	public static final String selectByEmailAndPassWord = "SELECT * FROM users WHERE email = ? AND password_hash = ?";
	public static final String insertNewUser = "INSERT INTO users (name,email,password_hash) VALUES (?,?,?)";
	public static final String selectUserNameEmail = "SELECT name,email FROM users WHERE user_id = ?";
	public static final String selectUserId = "SELECT user_id FROM users WHERE email = ?";
	public static final String selectUserById = "SELECT user_id, name, email FROM users WHERE user_id = ?";


}
