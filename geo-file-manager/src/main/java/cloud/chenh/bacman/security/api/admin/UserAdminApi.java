package cloud.chenh.bacman.security.api.admin;

import cloud.chenh.bacman.common.util.CryptoUtils;
import cloud.chenh.bacman.data.base.BaseAdminApi;
import cloud.chenh.bacman.data.base.BaseService;
import cloud.chenh.bacman.data.view.JsonViews;
import cloud.chenh.bacman.data.view.OperationResult;
import cloud.chenh.bacman.security.entity.Role;
import cloud.chenh.bacman.security.entity.User;
import cloud.chenh.bacman.security.service.RoleService;
import cloud.chenh.bacman.security.service.UserService;
import com.fasterxml.jackson.annotation.JsonView;
import org.apache.commons.lang3.StringUtils;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@RequiresPermissions("[User]")
@RestController
@RequestMapping("api/admin/user")
public class UserAdminApi extends BaseAdminApi<User> {

    @Autowired
    private UserService userService;

    @Autowired
    private RoleService roleService;

    @Override
    public UserService getService() {
        return userService;
    }

    @ModelAttribute
    public User initPostEntity(HttpServletRequest request, Model model, @RequestParam(required = false) Long id) {
        return super.initPostEntity(request, model, id);
    }

    @JsonView(JsonViews.Admin.class)
    @GetMapping("page")
    public OperationResult<?> page(
            @RequestParam(required = false, defaultValue = "0") Integer pageNumber,
            @RequestParam(required = false, defaultValue = "20") Integer pageSize,
            @RequestParam(required = false) String searchField,
            @RequestParam(required = false) String searchVal,
            @RequestParam(required = false) BaseService.MatchType matchType,
            @RequestParam(required = false, defaultValue = "id") String sortField,
            @RequestParam(required = false, defaultValue = "DESC") Sort.Direction direction
    ) {
        return super.page(pageNumber, pageSize, searchField, searchVal, matchType, sortField, direction);
    }

    @JsonView(JsonViews.Admin.class)
    @GetMapping
    public OperationResult<?> get(@RequestParam Long id) {
        return super.get(id);
    }

    @JsonView(JsonViews.Admin.class)
    @PostMapping
    public OperationResult<?> post(@ModelAttribute User entity, @RequestParam Long[] roleIds) {
        if (StringUtils.isNotBlank(entity.getPassword())) {
            entity.setPassword(CryptoUtils.encode(entity.getPassword(), entity.getSalt()));
        } else {
            User stored = getService().findByUsername(entity.getUsername());
            if (stored != null) {
                entity.setPassword(stored.getPassword());
            }
        }
        Set<Role> roles = roleService.findAllByIdIn(roleIds);
        entity.setRoles(roles);
        return super.post(entity);
    }

    @JsonView(JsonViews.Admin.class)
    @DeleteMapping
    public OperationResult<?> delete(@RequestParam Long[] ids) {
        return super.delete(ids);
    }

    @JsonView(JsonViews.Admin.class)
    @GetMapping("options")
    public OperationResult<?> options() {
        Map<String, Object> options = new HashMap<>();
        options.put("roles", roleService.findAllSortedEnabled());
        return OperationResult.ok(options);
    }

}
