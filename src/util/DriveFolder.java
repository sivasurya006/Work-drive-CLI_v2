package util;

import java.time.Instant;
import java.util.ArrayList;

public class DriveFolder extends Resource{
	   
	    private ArrayList<Resource> files; 

	    public DriveFolder(int id,String name,int ownerId,Instant createdDate,ResourceType type){
	        super(id, name, ownerId, createdDate, type);
	        this.files = new ArrayList<>();
	    }

	    public ArrayList<Resource> getResources(){
	        return files;
	    }
	    
	    public boolean isEmpty() {
	    	return files.isEmpty();
	    }

	    public void addResource(Resource resource){
	        files.add(resource);
//	        resource.setParentId(id);  // NOTE : I Use this Drive Folder for Catch in APP 
	        // If we set parent id the original resource parent Id changed
	    }
}
