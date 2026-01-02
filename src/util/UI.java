package util;

public class UI {
    public static void appBanner(){
        System.out.println("\n===============================");
        System.out.println("=====   Workdrive Manager =====");
        System.out.println("===============================\n");
        System.out.println("\nManage your files, create folders, and share documents securely within your domain");
    }
    public static void authenticationMenu(){
        System.out.println("\n1. Login");
        System.out.println("2. Sign up");
    }

    public static void homeBanner(){
        System.out.println("\n=======================");
        System.out.println("========  Home  =======");
        System.out.println("=======================");
        System.out.println("---- Current Path ----");
    }

    public static void sharedBanner(){
        System.out.println("\n=======================");
        System.out.println("=======  Shared  ======");
        System.out.println("=======================");
        System.out.println("---- Current Path ----");
    }


    public static void sharedWithMeBanner(){
        System.out.println("\n=======================");
        System.out.println("===  Shared With Me ===");
        System.out.println("=======================");
        System.out.println("---- Current Path ----");
    }

    public static void home(){
        System.out.println("\n==================");
        System.out.println("=== Work Drive ===");
        System.out.println("==================");
        System.out.println("1. My folder");
        System.out.println("2. Shared With me");
        System.out.println("3. Shared By me");
        System.out.println("4. Logout");
        System.out.println("5. Exit\n");
    }

    public static void myFolderMenu(){
        System.out.println("\n1. Create");
        System.out.println("2. Open");
        System.out.println("3. Change Folder");
        System.out.println("4. Back\n");
    }

    public static void  homeMenu(){
        System.out.println("\n1. Open files");
        System.out.println("2. Create");
        System.out.println("3. Change directory");
        System.out.println("4. Shared with me");
        System.out.println("5. Shared by me");
        System.out.println("6. Show all Resources");
        System.out.println("7. Logout");
        System.out.println("8. Exit\n");
    }

    public static void sharedWithMeMenu(){
        System.out.println("1. Open files");
        System.out.println("2. Show all files");
        System.out.println("3. My Space");
        System.out.println("4. Shared by me");
        System.out.println("5. Back to home\n");
    }

    public static void sharedMenu(){
        System.out.println("1. Open files");
        System.out.println("2. Show all files");
        System.out.println("3. View all shared members");
        System.out.println("4. Update permission");
        System.out.println("5. Stop share");
        System.out.println("6. My Space");
        System.out.println("7. Shared with me");
        System.out.println("8. Back to home\n");
    }

    public static void sharedByMe(){
        System.out.println("\n1. Open");
        System.out.println("2. Show all files");
        System.out.println("3. View all Shared members");
        System.out.println("4. Update permission");
        System.out.println("5. Stop share");
        System.out.println("6. Back\n");
    }

    public static void sharedWithMe(){
        System.out.println("\n1. Open");
        System.out.println("2. Back\n");
    }


    public static void createResorcesMenu(){
        System.out.println("\n1. New File");
        System.out.println("2. New Folder");
        System.out.println("3. Go Back\n");
    } 


    public static void fileOperations(boolean read,boolean write,boolean share){
        int count = 1;
        if(read){
            System.out.println("\n"+(count++) +". View");
        }
        if(write){
            System.out.println((count++) +". Write");
        }
        if(share){
            System.out.println((count++) +". Share");
        }
        System.out.println((count++) +". Info");
        System.out.println((count++) +". Back\n");
    }
}
