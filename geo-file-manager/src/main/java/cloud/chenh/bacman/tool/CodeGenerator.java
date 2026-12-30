package cloud.chenh.bacman.tool;

import cloud.chenh.bacman.security.entity.User;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.util.ResourceUtils;

import java.io.File;
import java.io.IOException;
import java.nio.charset.Charset;
import java.util.HashMap;
import java.util.Map;

public class CodeGenerator {

    private static final String TEMPLATE_DIR = "classpath:template/";
    private static final String OUTPUT_DIR = "./target/generated-codes";

    public static void main(String[] args) {

        try {
            generate(User.class);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void generate(Class<?> clazz) throws IOException {
        File outputDir = new File(OUTPUT_DIR);
        if (!outputDir.exists()) {
            boolean mkdir = outputDir.mkdirs();
            if (!mkdir) {
                throw new IOException("Can't mkdir: " + OUTPUT_DIR);
            }
        } else if (!outputDir.isDirectory()) {
            throw new IOException(OUTPUT_DIR + " is using.");
        }
        FileUtils.cleanDirectory(outputDir);

        String entityClass = clazz.getSimpleName();
        String entityBean = StringUtils.uncapitalize(entityClass);
        String packageName = clazz.getPackage().getName();
        String parentPackage = packageName.substring(0, packageName.lastIndexOf("."));

        Map<String, Object> replacements = new HashMap<>();
        replacements.put("entityClass", entityClass);
        replacements.put("entityBean", entityBean);
        replacements.put("entityMidLine", toMidLine(entityClass));
        replacements.put("parentPackage", parentPackage);

        File templateDir = ResourceUtils.getFile(TEMPLATE_DIR);
        if (!templateDir.exists() || !templateDir.isDirectory()) {
            throw new IOException(templateDir + " does not exist.");
        }
        File[] templates = templateDir.listFiles();
        if (templates != null) {
            for (File tempalte : templates) {
                String content = FileUtils.readFileToString(tempalte, Charset.defaultCharset());
                content = replace(content, replacements);
                String dst = String.format("%s/%s", OUTPUT_DIR, replace(tempalte.getName(), replacements));
                FileUtils.writeStringToFile(new File(dst), content, Charset.defaultCharset());
            }
        }
        System.out.println("Code generating finished.");
    }

    private static String replace(String src, Map<String, Object> replacements) {
        for (String key : replacements.keySet()) {
            src = src.replace(String.format("${%s}", key), String.valueOf(replacements.get(key)));
        }
        return src;
    }

    public static String toMidLine(String str) {
        StringBuilder sb = new StringBuilder(str);
        int temp = 0;
        for (int i = 0; i < str.length(); i++) {
            if (Character.isUpperCase(str.charAt(i))) {
                sb.insert(i + temp, "-");
                temp += 1;
            }
        }
        return sb.toString().toLowerCase();
    }

}
