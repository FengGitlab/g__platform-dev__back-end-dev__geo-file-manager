package cloud.chenh.bacman.security.entity;

import cloud.chenh.bacman.data.annotation.DataInfo;
import cloud.chenh.bacman.data.base.BaseEntity;
import cloud.chenh.bacman.data.view.JsonViews;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonView;
import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@DataInfo("用户")
@Getter
@Setter
@Entity
@Table(name = "security_user")
public class User extends BaseEntity {

    @DataInfo("用户名")
    @JsonView(JsonViews.User.class)
    @Column(nullable = false, unique = true)
    private String username;

    @DataInfo("密码")
    @JsonIgnore
    @Column(nullable = false)
    private String password;

    @DataInfo("加密盐值")
    @JsonIgnore
    @Column(nullable = false)
    private String salt = UUID.randomUUID().toString();

    @DataInfo("登录失败次数")
    @JsonView(JsonViews.Admin.class)
    @Column(nullable = false)
    private Integer loginFailTimes = 0;

    @DataInfo("是否根用户")
    @JsonView(JsonViews.User.class)
    @Column(nullable = false)
    private Boolean root = false;

    @DataInfo("角色")
    @JsonView(JsonViews.User.class)
    @ManyToMany(cascade = CascadeType.DETACH, fetch = FetchType.EAGER)
    @JoinTable(
            name = "security_user_role",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    private Set<Role> roles = new HashSet<>();

}
