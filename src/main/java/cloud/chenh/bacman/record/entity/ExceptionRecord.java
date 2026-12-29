package cloud.chenh.bacman.record.entity;

import cloud.chenh.bacman.common.constant.DateConstants;
import cloud.chenh.bacman.data.annotation.DataInfo;
import cloud.chenh.bacman.data.base.BaseEntity;
import cloud.chenh.bacman.data.view.JsonViews;
import com.alibaba.fastjson.annotation.JSONField;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonView;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Lob;
import javax.persistence.Table;
import java.util.Date;

@DataInfo("异常记录")
@Getter
@Setter
@Entity
@Table(name = "record_exception")
public class ExceptionRecord extends BaseEntity {

    @DataInfo("时间")
    @JsonView(JsonViews.Admin.class)
    @DateTimeFormat(pattern = DateConstants.DATETIME_PATTERN)
    @JsonFormat(pattern = DateConstants.DATETIME_PATTERN)
    @JSONField(format = DateConstants.DATETIME_PATTERN)
    @Column(nullable = false)
    private Date time = new Date();

    @DataInfo("名称")
    @JsonView(JsonViews.Admin.class)
    @Column(nullable = false)
    private String name;

    @DataInfo("内容")
    @JsonView(JsonViews.Admin.class)
    @Lob
    private String content;

}
