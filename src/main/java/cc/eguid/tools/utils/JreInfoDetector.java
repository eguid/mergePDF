package cc.eguid.tools.utils;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * JRE环境信息检测工具类
 * 职责：获取和提供JRE相关的系统信息
 */
public class JreInfoDetector {

    /**
     * 获取完整的JRE环境信息（包含所有相关系统属性）
     */
    public static Map<String, String> getFullJreInfo() {
        Map<String, String> info = new LinkedHashMap<>();

        // 核心JRE信息
        addProperty(info, "java.version", "Java运行时版本");
        addProperty(info, "java.home", "Java安装目录");
        addProperty(info, "java.vendor", "Java供应商");
        addProperty(info, "java.vendor.url", "供应商网址");
        addProperty(info, "java.runtime.name", "运行时名称");
        addProperty(info, "java.runtime.version", "运行时版本");
        addProperty(info, "java.vm.name", "JVM名称");
        addProperty(info, "java.vm.version", "JVM版本");
        addProperty(info, "java.vm.vendor", "JVM供应商");
        addProperty(info, "java.specification.version", "Java规范版本");

        // 路径和目录信息
        addProperty(info, "java.class.path", "类路径");
        addProperty(info, "sun.boot.class.path", "启动类路径");
        addProperty(info, "sun.boot.library.path", "本地库路径");
        addProperty(info, "user.dir", "当前工作目录");
        addProperty(info, "user.home", "用户主目录");

        // 系统信息
        addProperty(info, "os.name", "操作系统");
        addProperty(info, "os.version", "系统版本");
        addProperty(info, "os.arch", "系统架构");
        addProperty(info, "file.separator", "文件分隔符");
        addProperty(info, "path.separator", "路径分隔符");
        addProperty(info, "line.separator", "行分隔符");

        return info;
    }

    /**
     * 获取简化的JRE信息（只包含关键信息）
     */
    public static Map<String, String> getSimpleJreInfo() {
        Map<String, String> info = new LinkedHashMap<>();

        addProperty(info, "java.version", "Java版本");
        addProperty(info, "java.home", "Java路径");
        addProperty(info, "java.vendor", "供应商");
        addProperty(info, "java.runtime.name", "运行时");
        addProperty(info, "os.name", "操作系统");
        addProperty(info, "os.arch", "系统架构");

        // 自定义JRE检测结果
        info.put("jre.type", getJreType());
        info.put("custom.jre.valid", String.valueOf(isCustomJreValid()));

        return info;
    }

    /**
     * 获取单个系统属性
     */
    public static String getSystemProperty(String key) {
        return getSystemProperty(key, "");
    }

    /**
     * 获取单个系统属性，可指定默认值
     */
    public static String getSystemProperty(String key, String defaultValue) {
        try {
            return System.getProperty(key, defaultValue);
        } catch (SecurityException e) {
            return "权限受限";
        }
    }

    /**
     * 获取JRE类型
     */
    public static String getJreType() {
        String javaHome = getSystemProperty("java.home", "").toLowerCase();

        if (javaHome.contains("custom-jre")) {
            return "CUSTOM_JRE";
        } else if (javaHome.contains("target")) {
            return "MAVEN_TARGET_JRE";
        } else if (javaHome.contains("jdk") || javaHome.contains("jre")) {
            return "SYSTEM_JRE";
        } else {
            return "UNKNOWN";
        }
    }

    /**
     * 检查是否为自定义JRE
     */
    public static boolean isCustomJre() {
        String type = getJreType();
        return type.equals("CUSTOM_JRE") || type.equals("MAVEN_TARGET_JRE");
    }

    /**
     * 检查自定义JRE是否有效
     */
    public static boolean isCustomJreValid() {
        if (!isCustomJre()) {
            return false;
        }

        String javaHome = getSystemProperty("java.home", "");
        // 检查关键的Java可执行文件是否存在
        String javaExecutable = javaHome + "/bin/java" +
                              (getSystemProperty("os.name", "").toLowerCase().contains("win") ? ".exe" : "");

        java.io.File file = new java.io.File(javaExecutable);
        return file.exists() && file.canExecute();
    }

    /**
     * 获取内存使用信息
     */
    public static Map<String, Long> getMemoryInfo() {
        Runtime runtime = Runtime.getRuntime();
        Map<String, Long> memory = new LinkedHashMap<>();

        memory.put("max", runtime.maxMemory() / (1024 * 1024));      // MB
        memory.put("total", runtime.totalMemory() / (1024 * 1024));  // MB
        memory.put("free", runtime.freeMemory() / (1024 * 1024));    // MB
        memory.put("used", (runtime.totalMemory() - runtime.freeMemory()) / (1024 * 1024)); // MB

        return memory;
    }

    /**
     * 获取JRE信息摘要文本
     */
    public static String getJreSummary() {
        Map<String, String> simpleInfo = getSimpleJreInfo();
        Map<String, Long> memoryInfo = getMemoryInfo();

        StringBuilder sb = new StringBuilder();
        sb.append("=== JRE环境摘要 ===\n");

        for (Map.Entry<String, String> entry : simpleInfo.entrySet()) {
            sb.append(String.format("%-15s: %s%n", entry.getKey(), entry.getValue()));
        }

        sb.append(String.format("%-15s: %d MB%n", "最大内存", memoryInfo.get("max")));
        sb.append(String.format("%-15s: %d MB%n", "已用内存", memoryInfo.get("used")));

        return sb.toString();
    }

    /**
     * 辅助方法：添加属性到Map
     */
    private static void addProperty(Map<String, String> map, String key, String description) {
        try {
            String value = System.getProperty(key, "未找到");
            map.put(description, value);
        } catch (SecurityException e) {
            map.put(description, "权限受限");
        }
    }
}
