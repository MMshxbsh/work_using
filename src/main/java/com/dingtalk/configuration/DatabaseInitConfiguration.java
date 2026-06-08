package com.dingtalk.configuration;

import com.dingtalk.utils.SqlFileUtil;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;

import java.sql.*;

/**
 * 数据库初始化配置类
 * 功能：Spring Boot 启动时自动检查数据库是否存在，不存在则创建
 */
@Configuration
//@ConditionalOnProperty(
//        name = "app.db.init.enabled",
//        havingValue = "true"  // 重点在这里
//)
public class DatabaseInitConfiguration {

    @Value("${spring.datasource.url}")
    private String datasourceUrl;

    @Value("${spring.datasource.username}")
    private String username;

    @Value("${spring.datasource.password}")
    private String password;

    @Value("${tableName}")
    private String tableName;

    /**
     * Spring 容器启动时自动执行
     */
    @PostConstruct
    public void init() {
        System.out.println("========== 开始数据库初始化检查 ==========");
        createDatabaseIfNotExists();
        System.out.println("========== 数据库初始化检查完成 ==========");
    }

    /**
     * 检查数据库是否存在，不存在则创建
     */
    private void createDatabaseIfNotExists() {
        try {
            // 1. 从 URL 中提取数据库名
            String dbName = extractDatabaseName(datasourceUrl);
            System.out.println("目标数据库名: " + dbName);

            // 2. 构建不带数据库名的基础 URL（连接到 MySQL 服务器）
            String baseUrl = datasourceUrl.replaceAll("/[^?]*\\?", "/?");
            System.out.println("基础连接 URL: " + baseUrl);

            // 3. 连接到 MySQL 服务器（不指定具体数据库）
            try (Connection conn = DriverManager.getConnection(baseUrl, username, password)) {
                System.out.println("✓ 成功连接到 MySQL 服务器");

                // 4. 检查数据库是否存在
                String checkSql = "SELECT SCHEMA_NAME FROM INFORMATION_SCHEMA.SCHEMATA WHERE SCHEMA_NAME = ?";
                try (PreparedStatement ps = conn.prepareStatement(checkSql)) {
                    ps.setString(1, dbName);
                    try (ResultSet rs = ps.executeQuery()) {
                        
                        if (!rs.next()) {
                            // 数据库不存在，创建它
                            System.out.println(" 数据库不存在，正在创建...");
                            String createSql = "CREATE DATABASE `" + dbName + 
                                             "` DEFAULT CHARACTER SET utf8mb4 DEFAULT COLLATE utf8mb4_unicode_ci";
                            conn.createStatement().executeUpdate(createSql);
                            System.out.println("✓ 数据库创建成功: " + dbName);
                        } else {
                            // 数据库已存在
                            System.out.println("✓ 数据库已存在: " + dbName);
                        }
                    }
                }
            }
            try (Connection conn = DriverManager.getConnection(datasourceUrl, username, password)) {
                System.out.println("✓ 成功连接到目标数据库");
                if (!isTableExists(conn, tableName, dbName)){
                    createTable(conn);
                }
            }
        } catch (Exception e) {
            System.err.println("✖ 数据库初始化失败: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("数据库初始化失败", e);
        }
    }




    public boolean isTableExists(Connection connection, String tableName, String dbName) throws SQLException {
        DatabaseMetaData metaData = connection.getMetaData();
        ResultSet resultSet = metaData.getTables(
            dbName,           // catalog（数据库名，null表示所有）
            null,           // schema（模式名，null表示所有）
            tableName,      // 表名
            new String[]{"TABLE"}  // 表类型
        );

        boolean exists = resultSet.next();
        resultSet.close();
        return exists;
    }

    private void createTable(Connection conn) throws SQLException {
        String sqlContent = SqlFileUtil.getSql("还款报送.sql");
        System.out.println("========== 准备执行的 SQL 内容 ==========");
        System.out.println(sqlContent);
        System.out.println("========================================");


        try (Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(sqlContent);
        }
        System.out.println("✓ 所有 SQL 语句执行完毕");
    }

    /**
     * 从 JDBC URL 中提取数据库名
     * 例如：jdbc:mysql://localhost:3306/%E4%B8%9C%E8%AF%9A...?params -> 东诚福州工商银行项目
     */
    private String extractDatabaseName(String url) {
        try {
            // 找到数据库名的起始位置
            int start = url.indexOf("/", url.indexOf("//") + 2) + 1;
            int end = url.indexOf("?", start);
            if (end == -1) {
                end = url.length();
            }

            String encodedDbName = url.substring(start, end);

            // URL 解码（将 %E4%B8%9C... 解码为中文）
            return java.net.URLDecoder.decode(encodedDbName, java.nio.charset.StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new RuntimeException("无法解析数据库名，URL: " + url, e);
        }
    }
}
