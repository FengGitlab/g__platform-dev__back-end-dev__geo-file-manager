package cloud.chenh.bacman.security.api.admin;

import cloud.chenh.bacman.data.base.BaseAdminApi;
import cloud.chenh.bacman.data.base.BaseService;
import cloud.chenh.bacman.data.view.JsonViews;
import cloud.chenh.bacman.data.view.OperationResult;
import cloud.chenh.bacman.security.entity.Permission;
import cloud.chenh.bacman.security.service.PermissionService;
import com.fasterxml.jackson.annotation.JsonView;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

@RequiresPermissions("[Permission]")
@RestController
@RequestMapping("api/admin/permission")
public class PermissionAdminApi extends BaseAdminApi<Permission> {

    @Autowired
    private PermissionService permissionService;

    @Override
    public PermissionService getService() {
        return permissionService;
    }

    @ModelAttribute
    public Permission initPostEntity(HttpServletRequest request, Model model, @RequestParam(required = false) Long id) {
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
    public OperationResult<?> post(@ModelAttribute Permission entity) {
        return super.post(entity);
    }

    @JsonView(JsonViews.Admin.class)
    @DeleteMapping
    public OperationResult<?> delete(@RequestParam Long[] ids) {
        return super.delete(ids);
    }

}
