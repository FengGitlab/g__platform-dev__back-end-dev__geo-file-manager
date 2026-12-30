package cloud.chenh.bacman.security.init;

import cloud.chenh.bacman.common.util.CryptoUtils;
import cloud.chenh.bacman.security.entity.User;
import cloud.chenh.bacman.security.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class UserInit implements ApplicationRunner {

    @Value("${security.auth.user.root.preset:root}")
    private String[] rootUsers;

    @Value("${security.auth.user.root.password:REDACTED_CREDENTIAL}")
    private String rootPassword;

    @Autowired
    private UserService userService;

    @Override
    public void run(ApplicationArguments args) {
        List<User> users = userService.findByUsernames(rootUsers);
        for (String rootUser : rootUsers) {
            User user = users.stream().filter(u -> u.getUsername().equals(rootUser)).findAny().orElse(null);
            if (user == null) {
                user = new User();
                user.setUsername(rootUser);
                user.setPassword(CryptoUtils.encode(rootPassword, user.getSalt()));
            }
            user.setRoot(true);
            userService.save(user);
        }
    }

}
