package cloud.chenh.bacman.record.api.admin;

import cloud.chenh.bacman.data.base.BaseAdminApi;
import cloud.chenh.bacman.data.base.BaseService;
import cloud.chenh.bacman.data.view.JsonViews;
import cloud.chenh.bacman.data.view.OperationResult;
import cloud.chenh.bacman.record.entity.ExceptionRecord;
import cloud.chenh.bacman.record.service.ExceptionRecordService;
import com.fasterxml.jackson.annotation.JsonView;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

@RequiresPermissions("[ExceptionRecord]")
@RestController
@RequestMapping("api/admin/record/exception-record")
public class ExceptionRecordAdminApi extends BaseAdminApi<ExceptionRecord> {

    @Autowired
    private ExceptionRecordService exceptionRecordService;

    @Override
    public ExceptionRecordService getService() {
        return exceptionRecordService;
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
    @DeleteMapping
    public OperationResult<?> delete(@RequestParam Long[] ids) {
        return super.delete(ids);
    }

}
