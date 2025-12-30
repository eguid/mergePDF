package cc.eguid.tools.config;

import cc.eguid.tools.log.AppLogger;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

/**
 * 应用程序配置管理器
 * 单例模式，提供全局配置访问
 */
public class AppConfig {

    private static AppConfig instance;
    private final Properties properties;
    private boolean isLoad=false;

    private AppConfig() {
        properties = new Properties();
        loadConfig();
    }

    /**
     * 获取配置管理器实例（单例）
     */
    public static synchronized AppConfig getInstance() {
        if (instance == null) {
            instance = new AppConfig();
        }
        return instance;
    }

    /**
     * 加载配置文件
     */
    private void loadConfig() {
        // 如果文件不存在，尝试从类路径加载
        if (!isLoad) {
            isLoad=loadFromClasspath();
        }
    }

    String CONFIG_FILENAME="config.properties";
    /**
     * 从类路径加载（修复版）
     */
    private boolean loadFromClasspath() {
        InputStream is = null;

        try {
            // 方法1：使用当前类的ClassLoader
            is = getClass().getClassLoader().getResourceAsStream(CONFIG_FILENAME);

            // 方法2：如果方法1失败，尝试从类路径根目录加载
            if (is == null) {
                is = Thread.currentThread().getContextClassLoader()
                        .getResourceAsStream(CONFIG_FILENAME);
            }

            // 方法3：尝试带路径的资源
            if (is == null) {
                is = getClass().getResourceAsStream("/" + CONFIG_FILENAME);
            }

            if (is != null) {
                // 使用UTF-8读取，避免中文乱码
                InputStreamReader reader = new InputStreamReader(is, StandardCharsets.UTF_8);
                properties.load(reader);
                return true;
            }

        } catch (IOException e) {
            AppLogger.error("从类路径加载失败: " + e.getMessage());
        } finally {
            if (is != null) {
                try { is.close(); } catch (IOException e) { /* ignore */ }
            }
        }
        AppLogger.error("从类路径加载失败" );
        return false;
    }

    /**
     * 获取字符串配置值
     */
    public String getString(String key) {
        return properties.getProperty(key);
    }

    /**
     * 获取字符串配置值（带默认值）
     */
    public String getString(String key, String defaultValue) {
        return properties.getProperty(key, defaultValue);
    }

    /**
     * 获取整数配置值
     */
    public int getInt(String key) {
        return getInt(key, 0);
    }

    /**
     * 获取整数配置值（带默认值）
     */
    public int getInt(String key, int defaultValue) {
        try {
            String value = getString(key);
            return value != null ? Integer.parseInt(value.trim()) : defaultValue;
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    /**
     * 获取布尔配置值
     */
    public boolean getBoolean(String key) {
        return getBoolean(key, false);
    }

    /**
     * 获取布尔配置值（带默认值）
     */
    public boolean getBoolean(String key, boolean defaultValue) {
        String value = getString(key);
        if (value == null) return defaultValue;

        value = value.trim().toLowerCase();
        return value.equals("true") || value.equals("1") || value.equals("yes") || value.equals("on");
    }

    /**
     * 获取长整数配置值
     */
    public long getLong(String key) {
        return getLong(key, 0L);
    }

    /**
     * 获取长整数配置值（带默认值）
     */
    public long getLong(String key, long defaultValue) {
        try {
            String value = getString(key);
            return value != null ? Long.parseLong(value.trim()) : defaultValue;
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    /**
     * 获取浮点数配置值
     */
    public double getDouble(String key) {
        return getDouble(key, 0.0);
    }

    /**
     * 获取浮点数配置值（带默认值）
     */
    public double getDouble(String key, double defaultValue) {
        try {
            String value = getString(key);
            return value != null ? Double.parseDouble(value.trim()) : defaultValue;
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    /**
     * 获取所有配置（返回副本）
     */
    public Properties getAllProperties() {
        return new Properties(properties);
    }

    /**
     * 检查配置是否存在
     */
    public boolean containsKey(String key) {
        return properties.containsKey(key);
    }
}
