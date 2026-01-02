package util;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public class Resource {
	    
	    protected int id;
	    protected Integer parentId;    // Wrapper class (stores null);
	    protected  int ownerId; 
	    
	    private Instant createdDate;
	    private int lastModifierId;   
	    private ResourceType type;
	    private String name;
	    
	    private String ownerName;
	    private String lastModifierName;
	    


	    public Resource(int id,String name,int ownerId,Instant createdDate,ResourceType type){
	        this.id = id;
	        this.ownerId = ownerId;
	        this.createdDate = createdDate;
	        this.lastModifierId = ownerId;
	        this.type = type;
	        this.parentId = null;
	        this.name = name;
	    }

	    public String getOwnerName() {
			return ownerName;
		}

		public void setOwnerName(String ownerName) {
			this.ownerName = ownerName;
		}

		public String getLastModifierName() {
			return lastModifierName;
		}

		public void setLastModifierName(String lastModifierName) {
			this.lastModifierName = lastModifierName;
		}


	    // ==== Getters ===== //
	    public Integer getParentId(){
	        return parentId;
	    }

	    public ResourceType getType(){
	        return type;
	    }

	    public int getId(){
	        return id;
	    }

	    public  Instant getCreatedDate(){
	        return createdDate;
	    }

	    public int getOwnerId(){
	        return ownerId;
	    }

	    public int getLastModifierId(){
	        return lastModifierId;
	    }

	    public Resource getResource(){
	        return this;
	    }

	    public String getName(){
	        return name;
	    }


	    // == =setters ==== //

	    public void setParentId(Integer parentId){
	        this.parentId = parentId;
	    }

	    public void setLastModifierId(int userId){
	         this.lastModifierId = userId;
	    }

	    public void setName(String name){
	        if(name != null){
	            this.name = name;
	        }
	    }

	    protected void setType(ResourceType type){
	        this.type = type;
	    }

	    protected void setCreatedDate(Instant date){
	        this.createdDate = date;
	    }

	    // FIXME : Need to implement 
	    public boolean rename(String name){
	        this.name = name;
	        return true;
	    }


	    public void displayInfo(){
	    	ZoneId zoneId = ZoneId.systemDefault(); 
	    	LocalDateTime localDateTime = LocalDateTime.ofInstant(createdDate, zoneId);
	        System.out.println("\n====== Info ======");
	        System.out.println("\nName : "+name);
	        System.out.println("Type : "+type);
	        System.out.println("Created Date : "+localDateTime.format(DateTimeFormatter.ofPattern("dd-MM-yyyy hh:mm:ss")));
	        System.out.println("Created By : "+ ownerName);
	        System.out.println("Last Modified By : "+ lastModifierName);
	    }

	    public String toString(){
	        return id+","+createdDate+","+ownerId+","+lastModifierId+","+type.name()+","+parentId;
	    }

		public void setId(int id) {
			this.id = id;
		} 
}
