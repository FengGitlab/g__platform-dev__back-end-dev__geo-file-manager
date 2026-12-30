package cloud.chenh.bacman.business.service;

import cloud.chenh.bacman.business.entity.GeoFile;
import cloud.chenh.bacman.business.util.AutoPublisher;
import org.apache.commons.io.FilenameUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Service
public class GeoFileService {

    @Value("${geo.data.dir}")
    private String geoDataDir;

    @Autowired
    private AutoPublisher autoPublisher;

    public List<GeoFile> get() {
        List<GeoFile> geoFiles = new ArrayList<>();
        scan(new File(geoDataDir), geoFiles);
        return geoFiles;
    }

    public void scan(File parent, List<GeoFile> geoFiles) {
        File[] files = parent.listFiles();
        if (files == null) {
            return;
        }
        for (File file : dirUp(files)) {
            GeoFile geoFile = new GeoFile();
            geoFile.setId(file.getAbsolutePath());
            geoFile.setAbsolutePath(file.getAbsolutePath());
            geoFile.setName(file.getName());
            geoFile.setIsDir(file.isDirectory());
            if (file.isDirectory()) {
                List<GeoFile> children = new ArrayList<>();
                scan(file, children);
                geoFile.setChildren(children);
            }
            geoFiles.add(geoFile);
        }
    }

    public File[] dirUp(File[] files) {
        List<File> ups = new ArrayList<>();
        List<File> mids = new ArrayList<>();
        List<File> downs = new ArrayList<>();

        for (File file : files) {
            if (file.isDirectory()) {
                File[] children = file.listFiles();
                if (children == null || children.length <= 0) {
                    mids.add(file);
                } else {
                    ups.add(file);
                }

            } else {
                downs.add(file);
            }
        }

        ups.addAll(mids);
        ups.addAll(downs);
        return ups.toArray(new File[0]);
    }

    public Boolean cleanDirs(String[] dirs) {
        try {
            for (String dir : dirs) {
                if (!FilenameUtils.directoryContains(geoDataDir, FilenameUtils.normalize(dir, true))) {
                    return false;
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
        for (String dir : dirs) {
            autoPublisher.cleanDir(new File(dir));
        }
        return true;
    }

    public Boolean publishDirs(String workspace, String[] dirs) {
        try {
            for (String dir : dirs) {
                if (!FilenameUtils.directoryContains(geoDataDir, FilenameUtils.normalize(dir, true))) {
                    return false;
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
        try {
            for (String dir : dirs) {
                publishDir(workspace, new File(dir));
            }
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
        return true;
    }

    private void publishDir(String workspace, File dir) throws IOException {
        if (dir.isDirectory()) {
            File[] files = dir.listFiles();
            if (files == null) {
                return;
            }
            for (File file : files) {
                publishDir(workspace, file);
            }
            return;
        }

        if ("tif".equalsIgnoreCase(FilenameUtils.getExtension(dir.getAbsolutePath()))) {
            autoPublisher.publishTif(workspace, dir.getAbsolutePath());
            return;
        }

        if ("shp".equalsIgnoreCase(FilenameUtils.getExtension(dir.getAbsolutePath()))) {
            autoPublisher.publishShp(workspace, dir.getAbsolutePath());
            return;
        }
    }

    public List<String> getAllWorkspaces() {
        return autoPublisher.getAllWorkspaces();
    }

}
