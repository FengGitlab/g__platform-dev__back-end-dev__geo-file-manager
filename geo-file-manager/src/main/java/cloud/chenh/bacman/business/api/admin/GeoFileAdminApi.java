package cloud.chenh.bacman.business.api.admin;

import cloud.chenh.bacman.business.service.GeoFileService;
import cloud.chenh.bacman.data.view.JsonViews;
import cloud.chenh.bacman.data.view.OperationResult;
import com.fasterxml.jackson.annotation.JsonView;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RequiresPermissions("[GeoFile]")
@RestController
@RequestMapping("api/admin/geo-file")
public class GeoFileAdminApi {

    @Autowired
    private GeoFileService geoFileService;

    public GeoFileService getService() {
        return geoFileService;
    }

    @JsonView(JsonViews.Admin.class)
    @GetMapping()
    public OperationResult<?> get(
    ) {
        return OperationResult.ok(getService().get());
    }

    @JsonView(JsonViews.Admin.class)
    @GetMapping("workspace")
    public OperationResult<?> workspace(
    ) {
        return OperationResult.ok(getService().getAllWorkspaces());
    }

    @JsonView(JsonViews.Admin.class)
    @PostMapping("clean")
    public OperationResult<?> clean(@RequestParam String[] dirs) {
        return getService().cleanDirs(dirs) ? OperationResult.ok() : OperationResult.no("清理失败，请重试");
    }

    @JsonView(JsonViews.Admin.class)
    @PostMapping("publish")
    public OperationResult<?> publish(@RequestParam String workspace, @RequestParam String[] dirs) {
        return getService().publishDirs(workspace, dirs) ? OperationResult.ok() : OperationResult.no("发布失败，请重试");
    }

}
