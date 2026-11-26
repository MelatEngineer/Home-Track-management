package com.hemotrack.service;

import com.hemotrack.model.HemoTrackException;
import com.hemotrack.model.User;
import com.hemotrack.storage.DataStorage;
import com.hemotrack.storage.FileManager;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * Handles demonstration user login and account loading/saving.
 */
public class AuthService {
    private static final String FILE_NAME = "users.csv";
    private static final String HEADER = "username,password,role,fullName,staffId";

    private final DataStorage storage;
    private final HashMap<String, User> userMap = new HashMap<>();
    private final ArrayList<User> users = new ArrayList<>();

    public AuthService(DataStorage storage) {
        this.storage = storage;
    }

    public void loadUsers() throws HemoTrackException {
        users.clear();
        userMap.clear();

        ArrayList<String> lines = storage.loadLines(FILE_NAME);
        for (String line : lines) {
            if (line.equalsIgnoreCase(HEADER)) {
                continue;
            }
            ArrayList<String> cols = FileManager.parseCsvLine(line);
            if (cols.size() >= 5) {
                User user = new User(cols.get(0), cols.get(1), cols.get(2), cols.get(3), cols.get(4));
                users.add(user);
                userMap.put(user.getUsername().toLowerCase(), user);
            }
        }

        if (users.isEmpty()) {
            seedDemoUsers();
        }
    }

    private void seedDemoUsers() throws HemoTrackException {
        User demoAdmin = new User(
                "admin", "admin123", "Administrator (Demo)",
                "Demo Blood Bank Admin", "STF-1001");
        User demoStaff = new User(
                "staff", "staff123", "Staff Coordinator (Demo)",
                "Demo Inventory Officer", "STF-1002");

        users.add(demoAdmin);
        users.add(demoStaff);
        userMap.put(demoAdmin.getUsername().toLowerCase(), demoAdmin);
        userMap.put(demoStaff.getUsername().toLowerCase(), demoStaff);
        saveUsers();
    }

    public void saveUsers() throws HemoTrackException {
        ArrayList<String> lines = new ArrayList<>();
        lines.add(HEADER);
        for (User user : users) {
            lines.add(FileManager.toCsvRow(
                    user.getUsername(),
                    user.getPassword(),
                    user.getRole(),
                    user.getFullName(),
                    user.getStaffId()
            ));
        }
        storage.saveLines(FILE_NAME, lines);
    }

    public User authenticate(String username, String password) throws HemoTrackException {
        String cleanUsername = ValidationUtil.requireNonEmpty(username, "Username");
        if (password == null || password.isEmpty()) {
            throw new HemoTrackException("Password cannot be empty.");
        }
        User user = userMap.get(cleanUsername.toLowerCase());
        if (user == null || !user.getPassword().equals(password)) {
            throw new HemoTrackException("Invalid demonstration username or password.");
        }
        return user;
    }

    public ArrayList<User> getAllUsers() {
        return new ArrayList<>(users);
    }
}
