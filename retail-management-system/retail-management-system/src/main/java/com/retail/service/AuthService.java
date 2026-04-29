package com.retail.service;

import com.retail.dao.UserDAO;
import com.retail.model.User;

import java.sql.SQLException;

public class AuthService {

    private final UserDAO userDAO = new UserDAO();
    private User currentUser;

    public User login(String username, String password) throws SQLException {
        User u = userDAO.authenticate(username, password);
        if (u != null) currentUser = u;
        return u;
    }

    public void logout() { currentUser = null; }

    public User currentUser() { return currentUser; }

    public boolean isAdmin()   { return currentUser != null && currentUser.getRole() == User.Role.ADMIN; }
    public boolean isManager() { return currentUser != null && currentUser.getRole() == User.Role.MANAGER; }
    public boolean isStaff()   { return currentUser != null && currentUser.getRole() == User.Role.STAFF; }
}
