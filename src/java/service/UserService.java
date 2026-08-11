package service;

import entity.User;
import java.util.List;
import repository.UserRepository;

public class UserService {

    private static final String STATUS_ACTIVE = "ACTIVE";
    private static final String STATUS_BLOCKED = "BLOCKED";
    private static final String STATUS_DELETED = "DELETED";

    private final UserRepository userRepository
            = new UserRepository();

    public List<User> all() {
        return userRepository.findAllNotDeleted();
    }

    public User get(int userID) {
        return userRepository.find(userID);
    }

    public void save(User user) {
        validate(user);
        validateUniqueFields(user);

        if (user.getUserID() == null) {
            userRepository.create(user);
        } else {
            userRepository.save(user);
        }
    }

    /**
     * Permanently deletes an account when it has no order history.
     *
     * Accounts with orders are protected to preserve transaction history.
     */
    public void deletePermanently(
            int userID,
            Integer currentUserID) {

        User user = userRepository.find(userID);

        if (user == null) {
            throw new IllegalArgumentException(
                    "User does not exist."
            );
        }

        if (currentUserID != null
                && currentUserID.equals(userID)) {
            throw new IllegalArgumentException(
                    "You cannot delete the account currently being used."
            );
        }

        if (user.getRole() != null
                && "Admin".equalsIgnoreCase(
                        user.getRole().getRoleName()
                )
                && userRepository.countActiveUsersByRoleName(
                        "Admin"
                ) <= 1L) {

            throw new IllegalArgumentException(
                    "The last active Admin account cannot be deleted."
            );
        }

        long orderCount = userRepository.countOrdersByUser(
                userID
        );

        if (orderCount > 0L) {
            throw new IllegalArgumentException(
                    "This user has order history and cannot be permanently deleted. "
                    + "Change the status to BLOCKED instead."
            );
        }

        try {
            userRepository.deletePermanently(userID);
        } catch (IllegalStateException exception) {
            throw new IllegalArgumentException(
                    exception.getMessage(),
                    exception
            );
        }
    }

    private void validate(User user) {
        if (user == null) {
            throw new IllegalArgumentException(
                    "User data is required."
            );
        }

        user.setUsername(trim(user.getUsername()));
        user.setEmail(trim(user.getEmail()));
        user.setFullName(trim(user.getFullName()));
        user.setPhone(trim(user.getPhone()));

        if (user.getUsername().isEmpty()) {
            throw new IllegalArgumentException(
                    "Username is required."
            );
        }

        if (user.getEmail().isEmpty()) {
            throw new IllegalArgumentException(
                    "Email is required."
            );
        }

        if (!user.getEmail().matches(
                "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$"
        )) {
            throw new IllegalArgumentException(
                    "Email format is invalid."
            );
        }

        if (user.getFullName().isEmpty()) {
            throw new IllegalArgumentException(
                    "Full name is required."
            );
        }

        if (user.getRole() == null) {
            throw new IllegalArgumentException(
                    "Role is required."
            );
        }

        String status = trim(user.getStatus())
                .toUpperCase();

        if (status.isEmpty()) {
            status = STATUS_ACTIVE;
        }

        if (!STATUS_ACTIVE.equals(status)
                && !STATUS_BLOCKED.equals(status)
                && !STATUS_DELETED.equals(status)) {
            throw new IllegalArgumentException(
                    "User status is invalid."
            );
        }

        user.setStatus(status);
    }

    private void validateUniqueFields(User user) {
        User sameUsername = userRepository.findByUsername(
                user.getUsername()
        );

        if (sameUsername != null
                && !sameID(
                        sameUsername.getUserID(),
                        user.getUserID()
                )) {
            throw new IllegalArgumentException(
                    "Username already exists."
            );
        }

        User sameEmail = userRepository.findByEmail(
                user.getEmail()
        );

        if (sameEmail != null
                && !sameID(
                        sameEmail.getUserID(),
                        user.getUserID()
                )) {
            throw new IllegalArgumentException(
                    "Email already exists."
            );
        }
    }

    private boolean sameID(
            Integer firstID,
            Integer secondID) {

        return firstID != null
                && firstID.equals(secondID);
    }

    private String trim(String value) {
        return value == null
                ? ""
                : value.trim();
    }
}
