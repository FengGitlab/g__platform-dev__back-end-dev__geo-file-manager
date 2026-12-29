package cloud.chenh.bacman.security.api.rest;

import cloud.chenh.bacman.common.util.CryptoUtils;
import cloud.chenh.bacman.data.view.JsonViews;
import cloud.chenh.bacman.data.view.OperationResult;
import cloud.chenh.bacman.security.entity.User;
import cloud.chenh.bacman.security.service.UserService;
import cloud.chenh.bacman.security.util.JwtUtils;
import com.fasterxml.jackson.annotation.JsonView;
import org.apache.shiro.SecurityUtils;
import org.apache.shiro.authz.AuthorizationException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestControllerAdvice
@RequestMapping("api/security")
public class SecurityApi {

    public static final Integer MAX_LOGIN_FAIL_TIMES = 3;

    @Autowired
    private UserService userService;

    @JsonView(JsonViews.Public.class)
    @PostMapping("login")
    public OperationResult<?> login(@RequestParam String username, @RequestParam String password) {
        User user = userService.findByUsername(username);
        if (user == null) {
            return OperationResult.no("用户名或密码错误");
        }
        if (user.getDisabled()) {
            return OperationResult.no("用户已被锁定");
        }
        if (user.getLoginFailTimes() >= MAX_LOGIN_FAIL_TIMES) {
            return OperationResult.no("尝试次数过多，用户已被锁定");
        }
        if (!user.getPassword().equals(CryptoUtils.encode(password, user.getSalt()))) {
            user.setLoginFailTimes(user.getLoginFailTimes() + 1);
            userService.save(user);
            return OperationResult.no("用户名或密码错误");
        }
        user.setLoginFailTimes(0);
        userService.save(user);
        return OperationResult.ok(JwtUtils.build(username, user.getPassword()));
    }

    @JsonView(JsonViews.User.class)
    @GetMapping("user")
    public OperationResult<?> getUser() {
        String token = SecurityUtils.getSubject().getPrincipal().toString();
        String username = JwtUtils.getUsername(token);
        User user = userService.findEnabledByUsername(username);
        return OperationResult.ok(user);
    }

    @JsonView(JsonViews.Public.class)
    @ExceptionHandler(AuthorizationException.class)
    @RequestMapping("unauth")
    public OperationResult<?> unauth() {
        return OperationResult.unauth("无权访问此功能");
    }

    @JsonView(JsonViews.Public.class)
    @RequestMapping("stranger")
    public OperationResult<?> stranger() {
        return OperationResult.stranger("请先登录");
    }

}
