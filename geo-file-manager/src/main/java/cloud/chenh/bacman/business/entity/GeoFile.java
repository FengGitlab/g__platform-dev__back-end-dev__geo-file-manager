package cloud.chenh.bacman.business.entity;

import cloud.chenh.bacman.data.annotation.DataInfo;
import cloud.chenh.bacman.data.view.JsonViews;
import com.fasterxml.jackson.annotation.JsonView;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.List;

@Getter
@Setter
@DataInfo("GeoServer文件路径")
public class GeoFile implements Serializable {

    @DataInfo("id")
    @JsonView(JsonViews.Admin.class)
    private String id;

    @DataInfo("文件名")
    @JsonView(JsonViews.Admin.class)
    private String name;

    @DataInfo("绝对路径")
    @JsonView(JsonViews.Admin.class)
    private String absolutePath;

    @DataInfo("是否文件夹")
    @JsonView(JsonViews.Admin.class)
    private Boolean isDir;

    @DataInfo("子节点")
    @JsonView(JsonViews.Admin.class)
    private List<GeoFile> children;

}
