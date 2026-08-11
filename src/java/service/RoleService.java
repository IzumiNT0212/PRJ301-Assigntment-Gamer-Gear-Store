package service;

import entity.Role;
import java.util.List;
import repository.RoleRepository;

public class RoleService {

    private final RoleRepository roleRepository
            = new RoleRepository();

    public List<Role> all() {
        return roleRepository.findAllActive();
    }

    public Role get(int roleID) {
        return roleRepository.find(roleID);
    }

    public void save(Role role) {
        validate(role);

        Role duplicate = roleRepository.findByNameIgnoreCase(
                role.getRoleName()
        );

        if (role.getRoleID() == null) {
            if (duplicate != null) {
                if (Boolean.FALSE.equals(duplicate.getIsActive())) {
                    duplicate.setRoleName(role.getRoleName());
                    duplicate.setDescription(role.getDescription());
                    duplicate.setIsActive(true);
                    roleRepository.save(duplicate);
                    return;
                }

                throw new IllegalArgumentException(
                        "Role name already exists."
                );
            }

            role.setIsActive(true);
            roleRepository.create(role);
            return;
        }

        if (duplicate != null
                && !duplicate.getRoleID().equals(role.getRoleID())) {
            throw new IllegalArgumentException(
                    "Role name already exists."
            );
        }

        role.setIsActive(true);
        roleRepository.save(role);
    }

    public void deactivate(int roleID) {
        Role role = roleRepository.find(roleID);

        if (role == null) {
            throw new IllegalArgumentException(
                    "Role does not exist."
            );
        }

        if (isSystemRole(role.getRoleName())) {
            throw new IllegalArgumentException(
                    "Admin, Staff and Customer roles cannot be deleted."
            );
        }

        long assignedUsers
                = roleRepository.countUsersByRole(roleID);

        if (assignedUsers > 0) {
            throw new IllegalArgumentException(
                    "This role is assigned to "
                    + assignedUsers
                    + " user(s). Reassign them before deleting the role."
            );
        }

        role.setIsActive(false);
        roleRepository.save(role);
    }

    private void validate(Role role) {
        if (role == null) {
            throw new IllegalArgumentException(
                    "Role data is required."
            );
        }

        String roleName = role.getRoleName();

        if (roleName == null
                || roleName.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Role name is required."
            );
        }

        role.setRoleName(roleName.trim());

        String description = role.getDescription();

        role.setDescription(
                description == null
                        ? ""
                        : description.trim()
        );
    }

    private boolean isSystemRole(String roleName) {
        return "Admin".equalsIgnoreCase(roleName)
                || "Staff".equalsIgnoreCase(roleName)
                || "Customer".equalsIgnoreCase(roleName);
    }
}
