package cloud.chenh.bacman.security.service;

import cloud.chenh.bacman.data.base.BaseService;
import cloud.chenh.bacman.security.entity.User;
import cloud.chenh.bacman.security.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService extends BaseService<User> {

    @Autowired
    private UserRepository userRepository;

    @Override
    public UserRepository getRepository() {
        return userRepository;
    }

    public User findByUsername(String username) {
        return getRepository().findFirstByUsername(username);
    }

    public List<User> findByUsernames(String[] usernames) {
        return getRepository().findAllByUsernameIn(usernames);
    }

    public User findEnabledByUsername(String username) {
        return getRepository().findFirstByUsernameAndDisabled(username, false);
    }

}
