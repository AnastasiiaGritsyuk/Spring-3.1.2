package ru.itmentor.spring.boot_security.demo.dao;

import ru.itmentor.spring.boot_security.demo.model.Role;
import java.util.Set;

public interface RoleDao {
    Set<Role> getAllRoles();
}
