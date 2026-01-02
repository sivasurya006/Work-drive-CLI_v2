### Date 2025-12-15C

 - Changed Shared Resource class 
 - Shared Resource has a Resource
 
 - Changed User Class 
 - removed String PassWord  (Handle it on MySql)
 
 ## Trade off
 -- Memory vs DB queries 
 -- Build entire Tree or SELECT * FROM resources WHERE parent_id = ? AND owner_id = ?;
 
 ## Decision
 -- I choose DB queries Because Building entire tree not suitable for high amount of resources
 
 
 ## DataBaseManager Class
 
 -- Created By SingleTon Pattern
 
 ## Loggers (log4j2) are added
 
 ## In util package **Action** enum class added for Readability in switch cases 
 
 ## Create UserManager Class Inside database package for only Access user table.
 
 ### Storage files are removed in Storage Manager 
 -- Only space folder created
 
 ### WorkDrive Class Name changed to App
 
 ### util.action
 	-- maintain enums for switch case actions
 	
 
 ### Maintain history stack inside APP
 	-- Stack of folder IDs (NOT StringBuilder previous version)
 	-- Folder names can change so IDs are stable
 	
 	-- buildFilePath() : App class
 	
 ```
 	I think rebuild it every move is okay. Because If the owner change any one name of the parent folder the receiver who have virtual view gets affected. If the file not found we try to build the path again for fall back situations again the file Not found we confirm the file is deleted by someone who have permission
 ```
 	
 	## maintain parenId as Integer Wrapper class Because root folders have null parent id
 	
 	## Remove File Object from Resource class 
 	-- because 
 The File object in FolderA gets updated (if you rename it via Java File.renameTo()), but
 -- All child File objects (FolderB, File.txt) still point to the old paths, because Java File objects are      immutable     --   path—they don’t automatically track parent renames.
 
 Store only name and parentId in your Resource object (or in DB).
 
  ```
  	LocalDateTime is a date–time value without any time-zone or offset information. It represents “a calendar date and a clock time as humans write it”, nothing more.
  	LocalDateTime represents “what date and time did the user see on the clock”, not “when did it happen globally”.
  	
  	It uses the system clock,
  	But drops the time-zone information immediately.
  	
  	So:
     Do NOT use LocalDateTime for timestamps, logging, or distributed systems.
  	
  ```
