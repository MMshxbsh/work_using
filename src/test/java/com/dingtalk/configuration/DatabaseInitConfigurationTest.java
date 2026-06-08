package com.dingtalk.configuration;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.*;

/**
 * DatabaseInitConfiguration 单元测试
 * 
 * 测试范围：
 * 1. extractDatabaseName 方法的各种 URL 解析场景
 * 2. 边界条件和异常情况
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("数据库初始化配置测试")
class DatabaseInitConfigurationTest {

    private DatabaseInitConfiguration configuration;

    @BeforeEach
    void setUp() {
        configuration = new DatabaseInitConfiguration();
    }

    /**
     * 测试：标准 MySQL URL 解析（中文数据库名）
     */
    @Test
    @DisplayName("解析标准 MySQL URL - 中文数据库名")
    void testExtractDatabaseName_StandardUrlWithChinese() {
        // Given: 带有 URL 编码中文数据库名的 JDBC URL
        String url = "jdbc:mysql://localhost:3306/%E4%B8%9C%E8%AF%9A%E7%A6%8F%E5%B7%9E%E5%B7%A5%E5%95%86%E9%93%B6%E8%A1%8C%E9%A1%B9%E7%9B%AE?useUnicode=true&characterEncoding=utf8";
        
        // When: 调用 extractDatabaseName 方法
        String dbName = invokeExtractDatabaseName(url);
        
        // Then: 应该正确解码为中文
        assertEquals("东诚福州工商银行项目", dbName, "解析错误");
    }

    /**
     * 测试：英文数据库名解析
     */
    @Test
    @DisplayName("解析标准 MySQL URL - 英文数据库名")
    void testExtractDatabaseName_EnglishDatabaseName() {
        // Given: 英文数据库名的 JDBC URL
        String url = "jdbc:mysql://localhost:3306/test_database?useSSL=false";
        
        // When
        String dbName = invokeExtractDatabaseName(url);
        
        // Then
        assertEquals("test_database", dbName);
    }

    /**
     * 测试：包含特殊字符的数据库名
     */
    @Test
    @DisplayName("解析包含特殊字符的数据库名")
    void testExtractDatabaseName_SpecialCharacters() {
        // Given: 数据库名包含特殊字符
        String url = "jdbc:mysql://localhost:3306/my-db_test?serverTimezone=Asia/Shanghai";
        
        // When
        String dbName = invokeExtractDatabaseName(url);
        
        // Then
        assertEquals("my-db_test", dbName);
    }

    /**
     * 测试：URL 没有查询参数
     */
    @Test
    @DisplayName("解析没有查询参数的 URL")
    void testExtractDatabaseName_NoQueryParams() {
        // Given: URL 末尾没有 ? 和参数
        String url = "jdbc:mysql://localhost:3306/simple_db";
        
        // When
        String dbName = invokeExtractDatabaseName(url);
        
        // Then
        assertEquals("simple_db", dbName);
    }

    /**
     * 测试：端口号不同的情况
     */
    @Test
    @DisplayName("解析不同端口号的 URL")
    void testExtractDatabaseName_DifferentPort() {
        // Given: 非标准端口 3307
        String url = "jdbc:mysql://localhost:3307/custom_db?useSSL=true";
        
        // When
        String dbName = invokeExtractDatabaseName(url);
        
        // Then
        assertEquals("custom_db", dbName);
    }

    /**
     * 测试：远程主机地址
     */
    @Test
    @DisplayName("解析远程主机地址的 URL")
    void testExtractDatabaseName_RemoteHost() {
        // Given: 远程服务器地址
        String url = "jdbc:mysql://192.168.1.100:3306/production_db?useUnicode=true";
        
        // When
        String dbName = invokeExtractDatabaseName(url);
        
        // Then
        assertEquals("production_db", dbName);
    }

    /**
     * 测试：包含多个查询参数的复杂 URL
     */
    @Test
    @DisplayName("解析包含多个查询参数的 URL")
    void testExtractDatabaseName_MultipleQueryParams() {
        // Given: 包含多个参数
        String url = "jdbc:mysql://localhost:3306/test_db?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true";
        
        // When
        String dbName = invokeExtractDatabaseName(url);
        
        // Then
        assertEquals("test_db", dbName);
    }

    /**
     * 测试：无效 URL 格式 - 缺少协议
     */
    @Test
    @DisplayName("解析无效 URL - 缺少协议前缀")
    void testExtractDatabaseName_InvalidUrlMissingProtocol() {
        // Given: 缺少 jdbc:mysql:// 前缀
        String url = "localhost:3306/test_db";
        
        // When & Then: 应该抛出 RuntimeException
        assertThrows(RuntimeException.class, () -> {
            invokeExtractDatabaseName(url);
        });
    }

    /**
     * 测试：空 URL
     */
    @Test
    @DisplayName("解析空 URL")
    void testExtractDatabaseName_EmptyUrl() {
        // Given: 空字符串
        String url = "";
        
        // When & Then: 应该抛出异常
        assertThrows(RuntimeException.class, () -> {
            invokeExtractDatabaseName(url);
        });
    }

    /**
     * 测试：null URL
     */
    @Test
    @DisplayName("解析 null URL")
    void testExtractDatabaseName_NullUrl() {
        // Given: null
        String url = null;
        
        // When & Then: 应该抛出 NullPointerException
        assertThrows(NullPointerException.class, () -> {
            invokeExtractDatabaseName(url);
        });
    }

    /**
     * 测试：URL 编码的数据库名（数字）
     */
    @Test
    @DisplayName("解析 URL 编码的数字数据库名")
    void testExtractDatabaseName_EncodedNumbers() {
        // Given: 数字编码的数据库名
        String url = "jdbc:mysql://localhost:3306/db%31%32%33?useSSL=false";
        
        // When
        String dbName = invokeExtractDatabaseName(url);
        
        // Then: %31%32%33 解码为 123
        assertEquals("db123", dbName);
    }

    /**
     * 辅助方法：通过反射调用私有方法 extractDatabaseName
     */
    private String invokeExtractDatabaseName(String url) {
        try {
            Method method = DatabaseInitConfiguration.class.getDeclaredMethod("extractDatabaseName", String.class);
            method.setAccessible(true);
            return (String) method.invoke(configuration, url);
        } catch (Exception e) {
            if (e.getCause() instanceof RuntimeException) {
                throw (RuntimeException) e.getCause();
            }
            throw new RuntimeException("调用 extractDatabaseName 方法失败", e);
        }
    }
}
