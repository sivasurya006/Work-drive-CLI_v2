package util;

public class SharedResource {

	private Resource resource;
	private User sharedWith;
	private ResourcePermission resourcePermission;

	public SharedResource(Resource resource, User sharedWith, ResourcePermission resourcePermission) {
		this.resource = resource;
		this.sharedWith = sharedWith;
		this.resourcePermission = resourcePermission;
	}

	public Resource getResource() {
		return resource;
	}

	public User getSharedWith() {
		return sharedWith;
	}

	public ResourcePermission getResourcePermission() {
		return resourcePermission;
	}
}
