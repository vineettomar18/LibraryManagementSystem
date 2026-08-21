package com.lms.serviceImpl;

import java.util.List;

import com.lms.dao.UserDao;
import com.lms.daoImpl.UserDaoImpl;
import com.lms.pojo.User;
import com.lms.service.UserService;


public class UserServiceImpl implements UserService {

    UserDao userDao = new UserDaoImpl();

    @Override
    public User CheckLogin(String username, String password) {


        return userDao.CheckLogin(username, password);
    }
    public boolean addUser(User user) {

        UserDao userDao = new UserDaoImpl();

        return userDao.addUser(user);
    }
    
    public List<User>getAllUserList(){
    	return userDao.getAllUserList();
    }
    
    public User getUserById(long userId) {
    	return userDao.getUserById(userId);
    }

    public boolean updateUser(User user) {
    	return userDao.updateUser(user) ;
    	}
    
    @Override
    public boolean deleteUser(long userId) {
        return userDao.deleteUser(userId);
    }
}
