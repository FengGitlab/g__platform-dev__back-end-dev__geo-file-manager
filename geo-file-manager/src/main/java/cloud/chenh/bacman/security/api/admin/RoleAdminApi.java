package cloud.chenh.bacman.security.api.admin;

import cloud.chenh.bacman.data.base.BaseAdminApi;
import cloud.chenh.bacman.data.base.BaseService;
import cloud.chenh.bacman.data.view.JsonViews;
import cloud.chenh.bacman.data.view.OperationResult;
import cloud.chenh.bacman.security.entity.Permission;
import cloud.chenh.bacman.security.entity.Role;
import cloud.chenh.bacman.security.service.PermissionService;
import cloud.chenh.bacman.security.service.RoleService;
import com.fasterxml.jackson.annotation.JsonView;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@RequiresPermissions("[Role]")
@RestController
@RequestMapping("api/admin/role")
public class RoleAdminApi extends BaseAdminApi<Role> {

    @Autowired
    private RoleService roleService;

    @Autowired
    private PermissionService permissionService;

    @Override
    public RoleService getService() {
        return roleService;
    }

    @ModelAttribute
    public Role initPostEntity(HttpServletRequest request, Model model, @RequestParam(required = false) Long id) {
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
    public OperationResult<?> post(@ModelAttribute Role entity, @RequestParam Long[] permissionIds) {
        Set<Permission> permissions = permissionService.findAllByIdIn(permissionIds);
        entity.setPermissions(permissions);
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
        options.put("permissions", permissionService.findAllSortedEnabled());
        return OperationResult.ok(options);
    }

}
