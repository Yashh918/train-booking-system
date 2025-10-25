package ticket.booking.data;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import ticket.booking.entities.User;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UserRepository {
    private static final String USERS_PATH = "app/src/main/java/ticket/booking/localDb/users.json";
    private final ObjectMapper objectMapper;

    public UserRepository() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.findAndRegisterModules();
    }

    public List<User> loadUsers() throws IOException {
        File usersFile = new File(USERS_PATH);
        if(!usersFile.exists()){
            return new ArrayList<>();
        }
        return objectMapper.readValue(usersFile, new TypeReference<List<User>>() {});
    }

    public void saveUsers(List<User> users) throws IOException {
        File usersFile = new File(USERS_PATH);
        usersFile.getParentFile().mkdirs();
        objectMapper.writeValue(usersFile, users);
    }

    public Optional<User> findUserById(String userId) throws IOException{
        List<User> users = loadUsers();
        return users.stream()
                .filter(user -> user.getUserId().equals(userId))
                .findFirst();
    }

    public Optional<User> findUserByName(String name) throws IOException {
        List<User> users = loadUsers();
        return users.stream()
                .filter(user -> user.getName().equals(name))
                .findFirst();
    }
}