package cloud.chenh.bacman.data.base;

import cloud.chenh.bacman.common.constant.DateConstants;
import cloud.chenh.bacman.data.annotation.DataInfo;
import cloud.chenh.bacman.data.view.JsonViews;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.annotation.JSONField;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonView;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.GenericGenerator;
import org.springframework.format.annotation.DateTimeFormat;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@DataInfo("基础实体类")
@Getter
@Setter
@MappedSuperclass
@JsonIgnoreProperties(
        value = {"hibernateLazyInitializer", "javassistLazyInitializer", "revisionEntity", "handler"},
        ignoreUnknown = true
)
public abstract class BaseEntity implements Serializable {

    @DataInfo("id")
    @JsonView(JsonViews.Public.class)
    @Id
    @GeneratedValue(generator = "idGenerator")
    @GenericGenerator(name = "idGenerator", strategy = "native")
    private Long id;

    @DataInfo("创建时间")
    @JsonView(JsonViews.Admin.class)
    @DateTimeFormat(pattern = DateConstants.DATETIME_PATTERN)
    @JsonFormat(pattern = DateConstants.DATETIME_PATTERN)
    @JSONField(format = DateConstants.DATETIME_PATTERN)
    private Date createTime = new Date();

    @DataInfo("更新时间")
    @JsonView(JsonViews.Admin.class)
    @DateTimeFormat(pattern = DateConstants.DATETIME_PATTERN)
    @JsonFormat(pattern = DateConstants.DATETIME_PATTERN)
    @JSONField(format = DateConstants.DATETIME_PATTERN)
    private Date updateTime = new Date();

    @DataInfo("版本锁")
    @JsonView(JsonViews.Admin.class)
    @Version
    @Column(nullable = false)
    private Integer optlock = 0;

    @DataInfo("排序号")
    @JsonView(JsonViews.Admin.class)
    private Double sort = 100.0;

    @DataInfo("禁用标识")
    @JsonView(JsonViews.Admin.class)
    @Column(nullable = false)
    private Boolean disabled = false;

    @Override
    public String toString() {
        return JSONObject.toJSONString(this);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        BaseEntity that = (BaseEntity) o;
        return id.equals(that.id);
    }

}
