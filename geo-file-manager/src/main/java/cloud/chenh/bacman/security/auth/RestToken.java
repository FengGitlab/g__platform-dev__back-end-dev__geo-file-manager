package cloud.chenh.bacman.security.auth;

import cloud.chenh.bacman.data.annotation.DataInfo;
import org.apache.shiro.authc.AuthenticationToken;

@DataInfo("Rest 接口使用的 JWT")
public class RestToken implements AuthenticationToken {

    private String token;

    public RestToken(String token) {
        this.token = token;
    }

    @Override
    public Object getPrincipal() {
        return token;
    }

    @Override
    public Object getCredentials() {
        return token;
    }

}
