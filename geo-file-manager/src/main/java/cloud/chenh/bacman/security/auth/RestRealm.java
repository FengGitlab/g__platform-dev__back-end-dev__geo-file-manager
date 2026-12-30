package cloud.chenh.bacman.security.auth;

import cloud.chenh.bacman.security.entity.Permission;
import cloud.chenh.bacman.security.entity.Role;
import cloud.chenh.bacman.security.entity.User;
import cloud.chenh.bacman.security.service.UserService;
import cloud.chenh.bacman.security.util.JwtUtils;
import org.apache.shiro.authc.AuthenticationException;
import org.apache.shiro.authc.AuthenticationInfo;
import org.apache.shiro.authc.AuthenticationToken;
import org.apache.shiro.authc.SimpleAuthenticationInfo;
import org.apache.shiro.authz.AuthorizationInfo;
import org.apache.shiro.authz.SimpleAuthorizationInfo;
import org.apache.shiro.realm.AuthorizingRealm;
import org.apache.shiro.subject.PrincipalCollection;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.stream.Collectors;

@Component
public class RestRealm extends AuthorizingRealm {

    @Autowired
    private UserService userService;

    /**
     * 判断是不是走这个 Realm
     */
    @Override
    public boolean supports(AuthenticationToken token) {
        return token instanceof RestToken;
    }

    /**
     * 获取权限
     */
    @Override
    protected AuthorizationInfo doGetAuthorizationInfo(PrincipalCollection principals) {
        String username = JwtUtils.getUsername(principals.toString());
        User user = userService.findEnabledByUsername(username);
        Set<String> roles = user
                .getRoles()
                .stream()
                .filter(role -> !role.getDisabled())
                .map(Role::getName)
                .collect(Collectors.toSet());
        Set<String> permissions = user
                .getRoles()
                .stream()
                .filter(role -> !role.getDisabled())
                .map(Role::getPermissions)
                .flatMap(Set::stream)
                .filter(permission -> !permission.getDisabled())
                .map(Permission::getName)
                .collect(Collectors.toSet());
        if (user.getRoot()) {
            roles.add("*");
            permissions.add("*");
        }
        SimpleAuthorizationInfo simpleAuthorizationInfo = new SimpleAuthorizationInfo();
        simpleAuthorizationInfo.addRoles(roles);
        simpleAuthorizationInfo.addStringPermissions(permissions);
        return simpleAuthorizationInfo;
    }

    /**
     * 使用 Token 登录
     */
    @Override
    protected AuthenticationInfo doGetAuthenticationInfo(AuthenticationToken authToken) throws AuthenticationException {
        String token = (String) authToken.getCredentials();
        if (token == null) {
            throw new AuthenticationException();
        }

        String username = JwtUtils.getUsername(token);
        if (username == null) {
            throw new AuthenticationException();
        }

        User user = userService.findEnabledByUsername(username);
        if (user == null) {
            throw new AuthenticationException();
        }

        if (!JwtUtils.verify(token, username, user.getPassword())) {
            throw new AuthenticationException();
        }

        return new SimpleAuthenticationInfo(token, token, "restRealm");
    }

}
