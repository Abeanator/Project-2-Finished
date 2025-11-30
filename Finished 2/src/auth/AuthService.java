package auth;

import dao.UserDao;
import dao.SecurityEventDao;
import models.User;
import utils.HashUtil;

public class AuthService {

    private final UserDao userDao;
    private final SecurityEventDao securityEventDao;

    public AuthService() {
        this.userDao = new UserDao();
        this.securityEventDao = new SecurityEventDao();
    }

    public User login(String username, String plainPassword) {
        User user = userDao.findByUsername(username);

        if (user == null) {
            System.out.println("⚠️ User not found.");
            securityEventDao.logLoginFailUnknownUser(username);
            return null;
        }

        String enteredHash = HashUtil.hashPassword(plainPassword);
        if (!enteredHash.equals(user.getPasswordHash())) {
            System.out.println("⚠️ Incorrect password.");
            securityEventDao.logLoginFailWrongPassword(user);
            return null;
        }

        System.out.println("✅ Login successful. Welcome, " + user.getUsername() + " (" + user.getRole() + ")");
        securityEventDao.logLoginSuccess(user);
        return user;
    }
}
