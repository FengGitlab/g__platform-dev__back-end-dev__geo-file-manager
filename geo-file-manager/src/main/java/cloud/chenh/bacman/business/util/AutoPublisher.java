package cloud.chenh.bacman.business.util;

import org.apache.commons.io.FileUtils;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.lang3.RandomUtils;
import org.apache.commons.lang3.StringUtils;
import org.geotools.data.shapefile.ShapefileDataStore;
import org.geotools.gce.geotiff.GeoTiffReader;
import org.geotools.geometry.Envelope2D;
import org.geotools.geometry.jts.JTS;
import org.geotools.geometry.jts.ReferencedEnvelope;
import org.geotools.referencing.CRS;
import org.locationtech.jts.geom.Coordinate;
import org.opengis.referencing.FactoryException;
import org.opengis.referencing.crs.CoordinateReferenceSystem;
import org.opengis.referencing.operation.MathTransform;
import org.opengis.referencing.operation.TransformException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.util.StreamUtils;

import java.io.File;
import java.io.IOException;
import java.nio.charset.Charset;
import java.util.*;

@Component
public class AutoPublisher {

    @Value("${geo.geoserver.data_dir}")
    private String geoserverDataDir;

    public static final String DATASTORE_TEMPLATE = "geo-template/shp/datastore.xml";
    public static final String FEATURETYPE_TEMPLATE = "geo-template/shp/featuretype.xml";
    public static final String SHP_LAYER_TEMPLATE = "geo-template/shp/layer.xml";

    public static final String COVERAGESTORE_TEMPLATE = "geo-template/tif/coveragestore.xml";
    public static final String COVERAGE_TEMPLATE = "geo-template/tif/coverage.xml";
    public static final String TIF_LAYER_TEMPLATE = "geo-template/tif/layer.xml";

    public static final String CHINESE_PATTERN = "[\u3002\uff1b\uff0c\uff1a\u201c\u201d\uff08\uff09\u3001\uff1f\u300a\u300b\u4e00-\u9fa5]";
    public static final String[] IGNORE_EXTENSIONS = {"pdf", "jpg", "png", "doc", "docx", "xls", "xlsx", "txt"};

    public void publishShp(String workspace, String shpPath) throws IOException {
        Map<String, String> params = new HashMap<>();
        params.put("shpPath", shpPath);

        String layername = FilenameUtils.getBaseName(shpPath);
        params.put("layername", layername);

        if (new File(String.format("%s/workspaces/%s/%s", geoserverDataDir, workspace, layername)).exists()) {
            return;
        }

        Double[] box = readShpBox(shpPath);
        params.put("minx", String.valueOf(box[0]));
        params.put("miny", String.valueOf(box[1]));
        params.put("maxx", String.valueOf(box[2]));
        params.put("maxy", String.valueOf(box[3]));

        String wkt = readShpWkt(shpPath).replace("\"", "&quot;");
        params.put("wkt", wkt);

        // 获取 workspace id
        String workspaceXml = String.format("%s/workspaces/%s/workspace.xml", geoserverDataDir, workspace);
        String workspaceXmlContent = FileUtils.readFileToString(new File(workspaceXml), Charset.defaultCharset());
        String workspaceId = workspaceXmlContent.substring(
                workspaceXmlContent.indexOf("<id>") + 4, workspaceXmlContent.indexOf("</id>")
        );
        params.put("workspaceId", workspaceId);

        // 获取 namespace id
        String namespaceXml = String.format("%s/workspaces/%s/namespace.xml", geoserverDataDir, workspace);
        String namespaceXmlContent = FileUtils.readFileToString(new File(namespaceXml), Charset.defaultCharset());
        String namespaceId = namespaceXmlContent.substring(
                namespaceXmlContent.indexOf("<id>") + 4, namespaceXmlContent.indexOf("</id>")
        );
        params.put("namespaceId", namespaceId);

        // 获取 style id
        String styleXml = String.format("%s/styles/polygon.xml", geoserverDataDir);
        String styleXmlContent = FileUtils.readFileToString(new File(styleXml), Charset.defaultCharset());
        String styleId = styleXmlContent.substring(
                styleXmlContent.indexOf("<id>") + 4, styleXmlContent.indexOf("</id>")
        );
        params.put("styleId", styleId);

        // 创建 datastore xml
        params.put("datastoreId", generateId("DataStoreInfoImpl"));
        String datastoreXml = String.format("%s/workspaces/%s/%s/datastore.xml", geoserverDataDir, workspace, layername);
        String datastoreTemplateContent = readResource(DATASTORE_TEMPLATE);
        datastoreTemplateContent = replace(datastoreTemplateContent, params);
        FileUtils.writeStringToFile(new File(datastoreXml), datastoreTemplateContent, Charset.defaultCharset());

        // 创建 featuretype xml
        params.put("featuretypeId", generateId("FeatureTypeInfoImpl"));
        String featuretypeXml = String.format("%s/workspaces/%s/%s/%s/featuretype.xml", geoserverDataDir, workspace, layername, layername);
        String featuretypeTemplateContent = readResource(FEATURETYPE_TEMPLATE);
        featuretypeTemplateContent = replace(featuretypeTemplateContent, params);
        FileUtils.writeStringToFile(new File(featuretypeXml), featuretypeTemplateContent, Charset.defaultCharset());

        // 创建 layer xml
        params.put("layerId", generateId("LayerInfoImpl"));
        String layerXml = String.format("%s/workspaces/%s/%s/%s/layer.xml", geoserverDataDir, workspace, layername, layername);
        String layerTemplateContent = readResource(SHP_LAYER_TEMPLATE);
        layerTemplateContent = replace(layerTemplateContent, params);
        FileUtils.writeStringToFile(new File(layerXml), layerTemplateContent, Charset.defaultCharset());
    }

    public void publishTif(String workspace, String tifPath) throws IOException {
        Map<String, String> params = new HashMap<>();
        params.put("tifPath", tifPath);

        String layername = FilenameUtils.getBaseName(tifPath);
        params.put("layername", layername);

        if (new File(String.format("%s/workspaces/%s/%s", geoserverDataDir, workspace, layername)).exists()) {
            return;
        }

        Double[] box = readTifBox(tifPath);
        params.put("minx", String.valueOf(box[0]));
        params.put("miny", String.valueOf(box[1]));
        params.put("maxx", String.valueOf(box[2]));
        params.put("maxy", String.valueOf(box[3]));

        String wkt = readTifWkt(tifPath).replace("\"", "&quot;");
        params.put("wkt", wkt);

        // 获取 workspace id
        String workspaceXml = String.format("%s/workspaces/%s/workspace.xml", geoserverDataDir, workspace);
        String workspaceXmlContent = FileUtils.readFileToString(new File(workspaceXml), Charset.defaultCharset());
        String workspaceId = workspaceXmlContent.substring(
                workspaceXmlContent.indexOf("<id>") + 4, workspaceXmlContent.indexOf("</id>")
        );
        params.put("workspaceId", workspaceId);

        // 获取 namespace id
        String namespaceXml = String.format("%s/workspaces/%s/namespace.xml", geoserverDataDir, workspace);
        String namespaceXmlContent = FileUtils.readFileToString(new File(namespaceXml), Charset.defaultCharset());
        String namespaceId = namespaceXmlContent.substring(
                namespaceXmlContent.indexOf("<id>") + 4, namespaceXmlContent.indexOf("</id>")
        );
        params.put("namespaceId", namespaceId);

        // 获取 style id
        String styleXml = String.format("%s/styles/raster.xml", geoserverDataDir);
        String styleXmlContent = FileUtils.readFileToString(new File(styleXml), Charset.defaultCharset());
        String styleId = styleXmlContent.substring(
                styleXmlContent.indexOf("<id>") + 4, styleXmlContent.indexOf("</id>")
        );
        params.put("styleId", styleId);

        // 创建 coveragestore xml
        params.put("coveragestoreId", generateId("CoverageStoreInfoImpl"));
        String coveragestoreXml = String.format("%s/workspaces/%s/%s/coveragestore.xml", geoserverDataDir, workspace, layername);
        String coveragestoreTemplateContent = readResource(COVERAGESTORE_TEMPLATE);
        coveragestoreTemplateContent = replace(coveragestoreTemplateContent, params);
        FileUtils.writeStringToFile(new File(coveragestoreXml), coveragestoreTemplateContent, Charset.defaultCharset());

        // 创建 coverage xml
        params.put("coverageId", generateId("CoverageInfoImpl"));
        String coverageXml = String.format("%s/workspaces/%s/%s/%s/coverage.xml", geoserverDataDir, workspace, layername, layername);
        String coverageTemplateContent = readResource(COVERAGE_TEMPLATE);
        coverageTemplateContent = replace(coverageTemplateContent, params);
        FileUtils.writeStringToFile(new File(coverageXml), coverageTemplateContent, Charset.defaultCharset());

        // 创建 layer xml
        params.put("layerId", generateId("LayerInfoImpl"));
        String layerXml = String.format("%s/workspaces/%s/%s/%s/layer.xml", geoserverDataDir, workspace, layername, layername);
        String layerTemplateContent = readResource(TIF_LAYER_TEMPLATE);
        layerTemplateContent = replace(layerTemplateContent, params);
        FileUtils.writeStringToFile(new File(layerXml), layerTemplateContent, Charset.defaultCharset());
    }

    public String generateId(String prefix) {
        long first = RandomUtils.nextLong(0x11111111L, 0x99999999L);
        long second = RandomUtils.nextLong(0x11111111111L, 0x99999999999L);
        long third = RandomUtils.nextLong(0x1111L, 0x9999L);
        return String.format("%s--%s:%s:-%s", prefix, Long.toHexString(first), Long.toHexString(second), Long.toHexString(third));
    }

    public String replace(String src, Map<String, String> params) {
        for (String key : params.keySet()) {
            src = src.replace(String.format("{%s}", key), params.get(key));
        }
        return src;
    }

    public List<String> getAllWorkspaces() {
        String workspaceDir = String.format("%s/workspaces/", geoserverDataDir);
        File[] files = new File(workspaceDir).listFiles();
        if (files == null) {
            return new ArrayList<>();
        }
        List<String> workspaces = new ArrayList<>();
        for (File file : files) {
            if (file.isDirectory() && new File(file.getAbsolutePath() + "/workspace.xml").exists()) {
                workspaces.add(file.getName());
            }
        }
        return workspaces;
    }

    public void cleanDir(File parent) {
        boolean ignore = false;
        for (String ext : IGNORE_EXTENSIONS) {
            if (ext.equalsIgnoreCase(FilenameUtils.getExtension(parent.getAbsolutePath()))) {
                ignore = true;
            }
        }
        if (!ignore) {
            String fileName = parent.getName();
            String prefix = parent.getParent();
            String next = prefix + File.separator + cleanStr(fileName);
            if (parent.isDirectory()) {
                parent.renameTo(new File(next));
            }
        }
        if (parent.isDirectory()) {
            File[] files = parent.listFiles();
            if (files == null) return;
            for (File file : files) {
                cleanDir(file);
            }
        }
    }

    public String cleanStr(String str) {
        str = str
                .replace("矢量", "shp")
                .replace("栅格", "tif")
                .replaceAll(CHINESE_PATTERN, "_")
                .replaceAll("[\\s\\-—@#%&*()\\\\/?,，。\\[\\]{}\":;+~$`^=|<>～｀＄＾＋＝｜＜＞￥×]+", "_")
                .replaceAll("[_]+", "_")
                .toLowerCase();
        if (str.startsWith("_")) {
            str = str.substring(1);
        }
        if (str.endsWith("_")) {
            str = str.substring(0, str.length() - 1);
        }
        // TODO 这里不应该用时间戳
        return StringUtils.isBlank(str) ? "data_" + new Date().getTime() : str;
    }

    public String readShpWkt(String path) {
        try {
            ShapefileDataStore dataStore = new ShapefileDataStore(new File(path).toURI().toURL());
            CoordinateReferenceSystem crs = dataStore.getFeatureSource().getBounds().getCoordinateReferenceSystem();
            return crs.toWKT();
        } catch (Exception e) {
            return "";
        }
    }

    public String readTifWkt(String path) {
        try {
            File ImageFile = new File(path);
            GeoTiffReader reader = new GeoTiffReader(ImageFile);
            Envelope2D envelope = reader.read(null).getEnvelope2D();
            CoordinateReferenceSystem crs = envelope.getCoordinateReferenceSystem();
            return crs.toWKT();
        } catch (Exception e) {
            return "";
        }
    }

    public Double[] readShpBox(String path) {
        try {
            ShapefileDataStore dataStore = new ShapefileDataStore(new File(path).toURI().toURL());
            ReferencedEnvelope envelope = dataStore.getFeatureSource().getBounds();
            double minX = envelope.getMinX();
            double minY = envelope.getMinY();
            double maxX = envelope.getMaxX();
            double maxY = envelope.getMaxY();
            CoordinateReferenceSystem srcCrs = envelope.getCoordinateReferenceSystem();
            Double[] result = boxTrans(new Double[]{minX, minY, maxX, maxY}, srcCrs);
            if (result[0].equals(result[2])) {
                result[2] = result[2] + 0.1;
            }
            if (result[1].equals(result[3])) {
                result[3] = result[3] + 0.1;
            }
            return result;
        } catch (Exception e) {
            e.printStackTrace();
            return new Double[]{-180.0, -90.0, 180.0, 90.0};
        }
    }

    public Double[] readTifBox(String path) {
        try {
            File ImageFile = new File(path);
            GeoTiffReader reader = new GeoTiffReader(ImageFile);
            Envelope2D envelope = reader.read(null).getEnvelope2D();
            double minX = envelope.getMinX();
            double minY = envelope.getMinY();
            double maxX = envelope.getMaxX();
            double maxY = envelope.getMaxY();
            CoordinateReferenceSystem srcCrs = envelope.getCoordinateReferenceSystem();
            Double[] result = boxTrans(new Double[]{minX, minY, maxX, maxY}, srcCrs);
            if (result[0].equals(result[2])) {
                result[2] = result[2] + 0.1;
            }
            if (result[1].equals(result[3])) {
                result[3] = result[3] + 0.1;
            }
            return result;
        } catch (Exception e) {
            e.printStackTrace();
            return new Double[]{-180.0, -90.0, 180.0, 90.0};
        }
    }

    public Double[] boxTrans(Double[] box, CoordinateReferenceSystem srcCrs) throws FactoryException, TransformException {
        MathTransform transform = CRS.findMathTransform(srcCrs, CRS.decode("EPSG:4326"), true);
        Coordinate min = JTS.transform(new Coordinate(box[0], box[1]), null, transform);
        Coordinate max = JTS.transform(new Coordinate(box[2], box[3]), null, transform);
        return new Double[]{min.getY(), min.getX(), max.getY(), max.getX()};
    }

    private String readResource(String relative) throws IOException {
        ClassPathResource resource = new ClassPathResource(relative);
        return StreamUtils.copyToString(resource.getInputStream(), Charset.defaultCharset());
    }

}
