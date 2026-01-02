package main;

import database.UserManager;
import io.StorageManager;
import util.UI;
import util.User;
import util.action.AuthenticationAction;

import java.io.File;
import java.util.InputMismatchException;
import java.util.Scanner;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import app.exception.DuplicateUserException;

public class Main {

	private static final Scanner scan;
	private static final Logger logger;
	private static final UserManager userManager;

	static {
		userManager = new UserManager();
		logger = LogManager.getLogger("Main");
		scan = new Scanner(System.in);
	}

	public static void main(String[] args) {
		logger.trace("Main method started");
		UI.appBanner();
		while (true) {

			UI.authenticationMenu();
			logger.info("Authentication menu opened");
			System.out.print("Enter your option : ");

			int opt = 0;
			try {
				opt = scan.nextInt();
				scan.nextLine();
			} catch (InputMismatchException e) {
				scan.nextLine();
				System.out.println("enter valid option...");
				continue;
			}

			// Mapping action
			
			var action = AuthenticationAction.getAction(opt);

			switch (action) {
				case SIGNIN: {
	
					logger.info("SignIn page loaded");
	
					System.out.print("Enter email : ");
					String email = scan.nextLine().toLowerCase().trim();
	
					if (!validEmail(email)) {
						System.out.println("Enter valid email..!");
						continue;
					}
	
					System.out.print("Enter password : ");
					String password = scan.nextLine().trim();
	
					User user = userManager.getUser(email, password);
	
					if (user == null) {
						  System.out.println("\nEmail or Password is incorrect. Try again..\n");
					} else {
						logger.info("User signin sucessfully, email : "+email);
						
						File userSpace = StorageManager.getUserSpace(user);
						
						if(userSpace != null) {
							 App workdrive = new App(user,userSpace.getParentFile().getName());
	                		 workdrive.starApp();
	                		 workdrive = null;
	                		 user = null;
						}else {
							System.out.println("Can't get space!. Please Try again");
						}
					}
	
					break;
				}
	
				case SIGNUP: {
						
					logger.info("SignUp page loaded");
					
					 String name = null;
					 do {
						 System.out.print("Enter name : ");
		                 name = scan.nextLine().trim();
					 }while(name.length() == 0);
					 
	                 System.out.print("Enter email : ");
	                 String email = scan.nextLine().toLowerCase().trim();
	                  
	                 if(!validEmail(email)){
	                     System.out.println("Enter valid email..!");
	                     continue;
	                 }
	                 
	                 String password = null;
	                 do { 
	                     System.out.println("\nPasword must contain, 8+ characters, and the combination of UpperCase and SmallerCase letters, Special characters and numbers.\n");
	                     System.out.print("Enter password : ");
	                     password = scan.nextLine().trim();
	                 } while (!isStrongPassword(password));
	                 
	                 User user = null;
	                 
	                 try {
						user = userManager.addUser(name, email, password);
	                 }catch (DuplicateUserException e) {
						  System.out.println("\nUser already exists. Try again...\n");
	                      continue;
	                 }
	                 
	                 if(user != null) {
	                	 logger.info("User signup sucessfully, email : "+email);
	                	 File userSpace = StorageManager.createUserSpace(user);
	                	 if( userSpace != null) {
	                		 App workdrive = new App(user,userSpace.getParentFile().getName());
	                		 workdrive.starApp();
	                		 workdrive = null;
	                		 user = null;
	                	 }else {
	                		 System.out.println("Can't create space!. Please Try again");
	                    	 continue;
	                	 }
	                 }else{
	                	 System.out.println("Can't signup!. Please Try again");
	                	 continue;
	                 }
	                 
	                  
	                 break;
					
				}
				default :
					System.out.println("Invalid option...");
			}
	
		}

	}

	private static boolean validEmail(String email) {
		if (email == null || !email.contains("@") || !email.contains(".")) {
			return false;
		}
		if (email.indexOf("@") != email.lastIndexOf("@")) {
			return false;
		}
		int atPos = email.indexOf('@');
		int dotPos = email.lastIndexOf('.');
		return atPos > 0 && dotPos > atPos + 1 && dotPos < email.length() - 1;
	}

	private static boolean isStrongPassword(String password) {
		if (password.length() < 8) {
			return false;
		}
		boolean number = false, special = false, caps = false, small = false, space = false;
		for (int i = 0; i < password.length(); i++) {
			char ch = password.charAt(i);
			if (Character.isLowerCase(ch)) {
				small = true;
			} else if (Character.isUpperCase(ch)) {
				caps = true;
			} else if (Character.isDigit(ch)) {
				number = true;
			} else if (Character.isSpaceChar(ch)) {
				space = true;
			} else {
				special = true;
			}
		}
		return caps && small && !space && special && number;
	}

}
