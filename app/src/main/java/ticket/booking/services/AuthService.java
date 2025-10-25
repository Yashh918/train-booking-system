package ticket.booking.services;

import ticket.booking.data.UserRepository;
import ticket.booking.entities.User;
import ticket.booking.util.PasswordUtil;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class AuthService {
    private final UserRepository userRepository;
    private User currentUser;

    public AuthService(){
        userRepository = new UserRepository();
        currentUser = null;
    }

    public User login (String username, String password) throws IOException {
        Optional<User> userOpt = userRepository.findUserByName(username);
        if(userOpt.isPresent()){
            User user = userOpt.get();

            if(PasswordUtil.checkPassword(password, user.getHashedPassword())){
                currentUser = user;
                return user;
            }
        }

        throw new IllegalArgumentException("Invalid username or password");
    }

    public void logout() {
        currentUser = null;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }

    public User register (String username, String password) throws IOException {
        Optional<User> userOpt = userRepository.findUserByName(username);
        if(userOpt.isPresent()){
           throw new IllegalArgumentException("Username already exists");
        }

        User newUser = new User();
        newUser.setUserId(UUID.randomUUID().toString());
        newUser.setName(username);
        newUser.setHashedPassword(PasswordUtil.hashPassword(password));

        List<User> users = userRepository.loadUsers();
        users.add(newUser);
        userRepository.saveUsers(users);

        return newUser;
    }
}
