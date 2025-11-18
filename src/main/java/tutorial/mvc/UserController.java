package tutorial.mvc;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import tutorial.entities.User;

import java.util.HashMap;
import java.util.Map;

/**
 * Controller for user management operations
 */
@Controller
public class UserController {

    // In-memory storage for demo purposes
    private Map<String, User> users = new HashMap<>();

    /**
     * Display the create user form
     */
    @RequestMapping(value = "/users/create", method = RequestMethod.GET)
    public String showCreateUserForm() {
        return "createUser";
    }

    /**
     * Create a new user (accessible by both USER and ADMIN roles)
     */
    @RequestMapping(value = "/api/users/create", method = RequestMethod.POST)
    @ResponseBody
    public ResponseEntity<Map<String, Object>> createUser(@RequestBody User user) {
        Map<String, Object> response = new HashMap<>();

        try {
            // Validate input
            if (user == null || user.getUsername() == null || user.getUsername().trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "Username is required");
                return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
            }

            if (user.getEmail() == null || user.getEmail().trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "Email is required");
                return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
            }

            if (user.getPassword() == null || user.getPassword().trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "Password is required");
                return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
            }

            if (user.getRole() == null || user.getRole().trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "Role is required");
                return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
            }

            // Check if user already exists
            if (users.containsKey(user.getUsername())) {
                response.put("success", false);
                response.put("message", "User already exists");
                return new ResponseEntity<>(response, HttpStatus.CONFLICT);
            }

            // Validate role
            if (!user.getRole().equals("USER") && !user.getRole().equals("ADMIN")) {
                response.put("success", false);
                response.put("message", "Invalid role. Must be USER or ADMIN");
                return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
            }

            // Store the user
            users.put(user.getUsername(), user);

            response.put("success", true);
            response.put("message", "User created successfully");
            response.put("user", user);
            return new ResponseEntity<>(response, HttpStatus.CREATED);

        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error creating user: " + e.getMessage());
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
