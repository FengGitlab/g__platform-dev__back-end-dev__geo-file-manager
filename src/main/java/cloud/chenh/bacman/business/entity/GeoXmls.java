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
@DataInfo("GeoServer XML 信息")
public class GeoXmls implements Serializable {

    @DataInfo("文件路径")
    @JsonView(JsonViews.Admin.class)
    private String dataPath;

    @DataInfo("XML")
    @JsonView(JsonViews.Admin.class)
    private List<String> xmls;

}
