package database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import app.exception.DuplicateUserException;
import util.User;

public class UserManager {
	
	private final Connection dbConnection;
	private static final Logger logger = LogManager.getLogger("UserManager");
	
	public UserManager() {
		dbConnection = DataBaseManager.getInstance().getConnection();
		logger.info("DB Connection maked By UserManager class");
	}
	
	
	public User getUser(String email,String password_hash) {
		
		try(PreparedStatement preStatement = dbConnection.prepareStatement(Queries.selectByEmailAndPassWord)){
			
			preStatement.setString(1, email);
			preStatement.setString(2, password_hash);
			
			try(ResultSet rs = preStatement.executeQuery()){
				if(rs.next()) {	
					return construtUser(rs);
				}else {
					return null;
				}
			}
			
		} catch (SQLException e) {
			logger.error("getting User failed",e);
			return null;
		}
		
	}
	
	
	public User addUser(String name,String email,String password_hash) throws DuplicateUserException {
		
		try(PreparedStatement preStatement = dbConnection.prepareStatement(Queries.insertNewUser,Statement.RETURN_GENERATED_KEYS)){
			
			preStatement.setString(1, name);
			preStatement.setString(2, email);
			preStatement.setString(3, password_hash);
			
			preStatement.executeUpdate();
			
			try(ResultSet rs = preStatement.getGeneratedKeys()){
				if(rs.next()) {
					logger.info("New User registered "+rs.getInt(1));
					return constructUser(rs.getInt(1),name,email);
				}else {
					throw new SQLException("No id created.");
				}
			}
			
		} catch (SQLException e) {
			logger.error("Creating user failed",e);
			if(e.getErrorCode() == 1062) {
				throw new DuplicateUserException("User already exists");
			}
			return null;
		}
		
	}
	
	
	// Create new User Object Using the Result set.
	
	private User construtUser(ResultSet rs) throws SQLException {
		
		int userId = rs.getInt("user_id");
		String name = rs.getString("name");
		String email = rs.getString("email");
		
		return new User(userId,name,email);
	}
	
	private User constructUser(int user_id,String name,String email) {
		return new User(user_id, name, email);
	}


	public String getNameAndEmailById(int id) {
		try(PreparedStatement preStatement = dbConnection.prepareStatement(Queries.selectUserNameEmail)){
			preStatement.setInt(1, id);
			try(ResultSet rs = preStatement.executeQuery()){
				if(rs.next()) {	
					return rs.getString("name")+ " [ "+ rs.getString("email") +" ]";
				}else {
					return null;
				}
			}
		} catch (SQLException e) {
			logger.error("getting User name failed",e);
			return null;
		}
	}


	public int getUserId(String email) {
		try(PreparedStatement preStatement = dbConnection.prepareStatement(Queries.selectUserId)){
			preStatement.setString(1, email);
			try(ResultSet rs = preStatement.executeQuery()){
				if(rs.next()) {	
					return rs.getInt("user_id");
				}else {
					return -1;
				}
			}
		} catch (SQLException e) {
			logger.error("getting User name failed",e);
			return -1;
		}
	}


	public User getUserById(int id) {

		try (PreparedStatement preStatement = dbConnection.prepareStatement(Queries.selectUserById)) {

			preStatement.setInt(1, id);

			try (ResultSet rs = preStatement.executeQuery()) {

				if (rs.next()) {
					return construtUser(rs);
				} else {
					return null;
				}
			}

		} catch (SQLException e) {
			logger.error("getting User by id failed", e);
			return null;
		}
	}

	
	

}
