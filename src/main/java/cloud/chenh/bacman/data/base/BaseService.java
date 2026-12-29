package cloud.chenh.bacman.data.base;

import cloud.chenh.bacman.common.constant.DateConstants;
import cloud.chenh.bacman.common.exception.InvalidDateFormatException;
import cloud.chenh.bacman.data.annotation.DataInfo;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.criteria.Path;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;
import java.text.ParseException;
import java.util.Collection;
import java.util.Date;
import java.util.List;

@DataInfo("基础服务类")
public abstract class BaseService<T extends BaseEntity> {

    public abstract BaseRepository<T> getRepository();

    @DataInfo("匹配类型")
    public enum MatchType {
        @DataInfo("!=")
        NE,
        @DataInfo("==")
        EQ,
        @DataInfo("null")
        NU,
        @DataInfo("like")
        LK,
        @DataInfo("not like")
        NL,
        @DataInfo("<")
        LT,
        @DataInfo(">")
        GT,
        @DataInfo("<=")
        LE,
        @DataInfo(">=")
        GE,
        @DataInfo("boolean")
        BL,
        @DataInfo("when")
        WN,
        @DataInfo("before")
        BF,
        @DataInfo("after")
        AF,
        @DataInfo("before or equal")
        BE,
        @DataInfo("after or equal")
        AE
    }

    @Transactional
    public T save(T entity) {
        entity.setUpdateTime(new Date());
        return getRepository().save(entity);
    }

    @Transactional
    public List<T> save(Collection<T> entitys) {
        entitys.parallelStream().forEach(entity -> entity.setUpdateTime(new Date()));
        return getRepository().saveAll(entitys);
    }

    @Transactional
    public void delete(T entity) {
        getRepository().delete(entity);
    }

    @Transactional
    public void delete(Collection<T> entitys) {
        getRepository().deleteAll(entitys);
    }

    @Transactional
    public void deleteById(Collection<Long> ids) {
        for (Long id : ids) {
            getRepository().deleteById(id);
        }
    }

    public T findById(Long id) {
        return getRepository().findById(id).orElse(null);
    }

    public List<T> findAll() {
        return getRepository().findAll();
    }

    public List<T> findAllSorted() {
        return getRepository().findAll(Sort.by(Sort.Order.asc("sort"), Sort.Order.desc("id")));
    }

    public List<T> findAllEnabled() {
        return getRepository().findAll((Specification<T>) (root, criteriaQuery, criteriaBuilder) ->
                criteriaQuery.where(criteriaBuilder.notEqual(root.get("disabled"), true)).getRestriction()
        );
    }

    public List<T> findAllSortedEnabled() {
        return getRepository().findAll((Specification<T>) (root, criteriaQuery, criteriaBuilder) ->
                criteriaQuery
                        .where(criteriaBuilder.equal(root.get("disabled"), false))
                        .orderBy(criteriaBuilder.asc(root.get("sort")), criteriaBuilder.desc(root.get("id")))
                        .getRestriction()
        );
    }

    private Date parseDate(String str) {
        try {
            return DateUtils.parseDate(str, DateConstants.DATE_PATTERN, DateConstants.DATETIME_PATTERN);
        } catch (ParseException e) {
            throw new InvalidDateFormatException();
        }
    }

    private <Y> Path<Y> parsePath(Root<T> root, String searchField) {
        String[] fields = searchField.split("\\.");
        Path<Y> path = root.get(fields[0]);
        for (int i = 1; i < fields.length; i++) {
            path = path.get(fields[i]);
        }
        return path;
    }

    public Page<T> searchPage(
            Integer pageNumber,
            Integer pageSize,
            String searchField,
            String searchVal,
            MatchType matchType,
            String sortField,
            Sort.Direction direction
    ) {
        Pageable pageable;
        if (StringUtils.isBlank(sortField) || direction == null) {
            pageable = PageRequest.of(pageNumber, pageSize);
        } else {
            pageable = PageRequest.of(pageNumber, pageSize, Sort.by(direction, sortField));
        }
        return getRepository().findAll((Specification<T>) (root, criteriaQuery, criteriaBuilder) -> {
            if (StringUtils.isBlank(searchVal) || matchType == null) {
                return criteriaQuery.getRestriction();
            }
            Predicate predicate = null;
            switch (matchType) {
                case NE:
                    predicate = criteriaBuilder.notEqual(parsePath(root, searchField), searchVal);
                    break;
                case EQ:
                    predicate = criteriaBuilder.equal(parsePath(root, searchField),  searchVal);
                    break;
                case NU:
                    boolean isNull = Boolean.parseBoolean(searchVal);
                    if (isNull) {
                        predicate = criteriaBuilder.isNull(parsePath(root, searchField));
                    } else {
                        predicate = criteriaBuilder.isNotNull(parsePath(root, searchField));
                    }
                    break;
                case LK:
                    predicate = criteriaBuilder.like(parsePath(root, searchField), "%" + searchVal.replaceAll("\\s+", "%") + "%");
                    break;
                case NL:
                    predicate = criteriaBuilder.notLike(parsePath(root, searchField), "%" + searchVal.replaceAll("\\s+", "%") + "%");
                    break;
                case LT:
                    predicate = criteriaBuilder.lt(parsePath(root, searchField), Double.parseDouble(searchVal));
                    break;
                case GT:
                    predicate = criteriaBuilder.gt(parsePath(root, searchField), Double.parseDouble(searchVal));
                    break;
                case LE:
                    predicate = criteriaBuilder.le(parsePath(root, searchField), Double.parseDouble(searchVal));
                    break;
                case GE:
                    predicate = criteriaBuilder.ge(parsePath(root, searchField), Double.parseDouble(searchVal));
                    break;
                case BL:
                    predicate = criteriaBuilder.equal(parsePath(root, searchField), Boolean.parseBoolean(searchVal));
                    break;
                case WN:
                    Date start = parseDate(searchVal);
                    Date end = DateUtils.addDays(start, 1);
                    predicate = criteriaBuilder.between(parsePath(root, searchField), start, end);
                    break;
                case BF:
                    predicate = criteriaBuilder.lessThan(parsePath(root, searchField), parseDate(searchVal));
                    break;
                case AF:
                    predicate = criteriaBuilder.greaterThan(parsePath(root, searchField), parseDate(searchVal));
                    break;
                case BE:
                    predicate = criteriaBuilder.lessThanOrEqualTo(parsePath(root, searchField), parseDate(searchVal));
                    break;
                case AE:
                    predicate = criteriaBuilder.greaterThanOrEqualTo(parsePath(root, searchField), parseDate(searchVal));
                    break;
            }

            if (predicate != null) {
                criteriaQuery.where(predicate);
            }

            return criteriaQuery.getRestriction();
        }, pageable);
    }

}
