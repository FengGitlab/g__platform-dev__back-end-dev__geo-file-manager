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

@DataInfo("角色")
@Getter
@Setter
@Entity
@Table(name = "security_role")
public class Role extends BaseEntity {

    @DataInfo("角色名")
    @JsonView(JsonViews.User.class)
    @Column(nullable = false, unique = true)
    private String name;

    @DataInfo("用户")
    @JsonIgnore
    @ManyToMany(cascade = CascadeType.DETACH, fetch = FetchType.EAGER)
    @JoinTable(
            name = "security_user_role",
            joinColumns = @JoinColumn(name = "role_id"),
            inverseJoinColumns = @JoinColumn(name = "user_id")
    )
    private Set<User> users = new HashSet<>();

    @DataInfo("权限")
    @JsonView(JsonViews.User.class)
    @ManyToMany(cascade = CascadeType.DETACH, fetch = FetchType.EAGER)
    @JoinTable(
            name = "security_role_permission",
            joinColumns = @JoinColumn(name = "role_id"),
            inverseJoinColumns = @JoinColumn(name = "permission_id")
    )
    private Set<Permission> permissions = new HashSet<>();

}
