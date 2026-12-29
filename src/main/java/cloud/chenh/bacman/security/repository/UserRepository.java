package cloud.chenh.bacman.security.repository;

import cloud.chenh.bacman.data.base.BaseRepository;
import cloud.chenh.bacman.security.entity.User;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserRepository extends BaseRepository<User> {

    User findFirstByUsername(String username);

    List<User> findAllByUsernameIn(String[] usernames);

    User findFirstByUsernameAndDisabled(String username, Boolean disabled);

}
