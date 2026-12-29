package cloud.chenh.bacman.data.base;

import cloud.chenh.bacman.common.exception.InvalidDateFormatException;
import cloud.chenh.bacman.data.view.OperationResult;
import org.springframework.dao.InvalidDataAccessApiUsageException;
import org.springframework.data.domain.Sort;
import org.springframework.ui.Model;

import javax.servlet.http.HttpServletRequest;
import java.lang.reflect.ParameterizedType;
import java.util.Arrays;

public abstract class BaseAdminApi<T extends BaseEntity> {

    public abstract BaseService<T> getService();

    @SuppressWarnings("unchecked")
    public Class<T> getEntityClass() {
        return (Class<T>) ((ParameterizedType) this.getClass().getGenericSuperclass()).getActualTypeArguments()[0];
    }

    public T initPostEntity(HttpServletRequest request, Model model, Long id) {
        T entity = null;
        if (id != null) {
            if (request.getMethod().equalsIgnoreCase("POST")) {
                entity = getService().findById(id);
            }
        }
        if (entity == null) {
            try {
                entity = getEntityClass().newInstance();
            } catch (Exception ignored) {
            }
        }
        return entity;
    }

    public OperationResult<?> page(
            Integer pageNumber,
            Integer pageSize,
            String searchField,
            String searchVal,
            BaseService.MatchType matchType,
            String sortField,
            Sort.Direction direction) {

        try {
            return OperationResult.ok(
                    getService().searchPage(
                            pageNumber,
                            pageSize,
                            searchField,
                            searchVal,
                            matchType,
                            sortField,
                            direction
                    )
            );
        } catch (InvalidDateFormatException e) {
            return OperationResult.error("不正确的时间格式（yyyy-MM-dd）");
        } catch (ClassCastException | InvalidDataAccessApiUsageException e) {
            return OperationResult.error("不正确的查询类型");
        } catch (Exception e) {
            e.printStackTrace();
            return OperationResult.error(e.getMessage());
        }
    }

    public OperationResult<?> get(Long id) {
        return OperationResult.ok(getService().findById(id));
    }

    public OperationResult<?> post(T entity) {
        return OperationResult.ok(getService().save(entity));
    }

    public OperationResult<?> delete(Long[] ids) {
        getService().deleteById(Arrays.asList(ids));
        return OperationResult.ok();
    }

}
