package com.lms.dao;

import java.util.List;

import com.lms.pojo.User;

public interface UserDao {

    public User CheckLogin(String username,String password);
    
    public boolean addUser(User  user);
    
    public List<User>getAllUserList();
    
    User getUserById(long userId);

	public boolean updateUser(User user);
	
	public boolean deleteUser(long userId);
}
