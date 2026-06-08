package com.dingtalk.utils;

import org.springframework.core.io.ClassPathResource;
import org.springframework.util.FileCopyUtils;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public class SqlFileUtil {

    // 传入文件路径：如 "sql/create_table.sql"
    public static String getSql(String path) {
        try {
            ClassPathResource resource = new ClassPathResource(path);
            String content = FileCopyUtils.copyToString(
                    new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8)
            );
            // 1. 去除单行注释 (-- ...)
            // 2. 去除多行注释 (/* ... */)
            // 3. 去除多余空白，防止语法错误
            return content.replaceAll("--.*?(\n|$)", "")
                          .replaceAll("/\\*.*?\\*/", "")
                          .trim();
        } catch (Exception e) {
            throw new RuntimeException("读取SQL文件失败: " + path, e);
        }
    }
}
