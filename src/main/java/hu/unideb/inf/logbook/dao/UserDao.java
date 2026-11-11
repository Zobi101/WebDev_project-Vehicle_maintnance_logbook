package hu.unideb.inf.logbook.dao;

import hu.unideb.inf.logbook.model.User;
import org.jdbi.v3.sqlobject.config.RegisterBeanMapper;
import org.jdbi.v3.sqlobject.customizer.Bind;
import org.jdbi.v3.sqlobject.statement.SqlQuery;

import java.util.Optional;

// Read-only data access for the users table
@RegisterBeanMapper(User.class)
public interface UserDao {

    @SqlQuery("SELECT id, username, password, role FROM users WHERE username = :username")
    Optional<User> findByUsername(@Bind("username") String username);
}
