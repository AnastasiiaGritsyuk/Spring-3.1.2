package ru.itmentor.spring.boot_security.demo.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import ru.itmentor.spring.boot_security.demo.model.Role;
import ru.itmentor.spring.boot_security.demo.model.User;
import java.util.List;


@Repository
public class UserDaoImpl implements UserDao {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    @Transactional
    public List<User> getAllUsers() {
        try {
            return entityManager.createQuery("from User order by id", User.class)
                    .getResultList();
        } catch (Exception e) {
            throw new RuntimeException("Failed to get users", e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public User getUserById(Long id) {
        return entityManager.find(User.class, id);
    }

    @Override
    @Transactional
    public void saveUser(User user) {
        entityManager.persist(user);
        resetSequence();
    }

    @Override
    @Transactional
    public void updateUser(Long id, User updatedUser) {
        User userToBeUpdated = getUserById(id);
        if (userToBeUpdated != null) {
            userToBeUpdated.setName(updatedUser.getName());
            userToBeUpdated.setAge(updatedUser.getAge());
            userToBeUpdated.setEmail(updatedUser.getEmail());
            userToBeUpdated.setUsername(updatedUser.getUsername());
            userToBeUpdated.setPassword(updatedUser.getPassword());
            userToBeUpdated.setRoles(updatedUser.getRoles());
            entityManager.merge(userToBeUpdated);
        }
    }


    @Override
    @Transactional
    public void deleteUser(Long id) {
        User user = entityManager.find(User.class, id);
        if (user != null) {
            // Удаляем связи с ролями
            for (Role role : user.getRoles()) {
                role.getUsers().remove(user);
            }
            user.getRoles().clear();
            entityManager.flush();

            // Удаляем пользователя
            entityManager.remove(user);
            resetSequence();
        }
    }

    @Transactional
    public void resetSequence() {
        // Получаем текущий максимальный ID
        Long maxId = (Long) entityManager.createQuery("SELECT MAX(u.id) FROM User u")
                .getSingleResult();

        if (maxId == null) {
            maxId = 0L;
        }

        // Обновляем sequence для PostgreSQL
        entityManager.createNativeQuery(
                        "ALTER SEQUENCE users_id_seq RESTART WITH " + (maxId + 1))
                .executeUpdate();
    }


    @Override
    @Transactional(readOnly = true)
    public User findByUsername(String username) {
        return entityManager.createQuery("from User where username = :username", User.class)
                .setParameter("username", username)
                .getSingleResult();
    }
}