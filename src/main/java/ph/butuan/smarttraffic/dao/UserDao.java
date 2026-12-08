package ph.butuan.smarttraffic.dao;

import ph.butuan.smarttraffic.model.SystemUser;
import ph.butuan.smarttraffic.model.UserProfile;
import ph.butuan.smarttraffic.model.enums.UserRole;

import java.util.List;
import java.util.Optional;

public interface UserDao {
    Optional<SystemUser> findByUsername(String username);

    List<UserProfile> findAll();

    long countUsers();

    long countActiveAdministrators();

    UserProfile create(String username, String passwordHash, String fullName, UserRole role);

    void updateAccount(long id, String fullName, UserRole role, boolean active);
}
