package cc.eguid.tools.log;

import cc.eguid.tools.utils.JreInfoDetector;

import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;
import java.util.Map;
import java.util.logging.*;

/**
 * 通用应用程序日志工具类
 * 职责：提供日志记录功能，与JRE信息获取解耦
 */
public class AppLogger {

    private static Logger logger;
    private static String logFilePath;

    // 私有构造，防止实例化
    private AppLogger() {}

    /**
     * 初始化日志系统
     * @param loggerName 日志记录器名称
     * @param logFileName 日志文件名
     * @param append 是否追加模式
     */
    public static void init(String loggerName, String logFileName, boolean append,String logLevel) {
        try {
            // 确定日志文件路径
            logFilePath = Paths.get("").toAbsolutePath() + "/" + logFileName;
            // 确保日志目录存在
            ensureLogDirectoryExists(logFilePath);

            // 创建文件处理器
            FileHandler fileHandler = new FileHandler(logFilePath, append);
            fileHandler.setFormatter(new SimpleFormatter());
            fileHandler.setLevel(Level.parse(logLevel));

            // 获取或创建日志记录器
            logger = Logger.getLogger(loggerName);

            // 移除现有处理器（避免重复）
            for (Handler handler : logger.getHandlers()) {
                logger.removeHandler(handler);
            }

            // 添加文件处理器
            logger.addHandler(fileHandler);
            logger.setLevel(Level.parse(logLevel));
            logger.setUseParentHandlers(false); // 不使用父处理器

        } catch (IOException e) {
            System.err.println("日志初始化失败: " + e.getMessage());
            // 回退到控制台日志
            logger = Logger.getLogger(loggerName);
            logger.severe("日志文件初始化失败，使用控制台日志");
        }
    }
    /**
     * 简化初始化
     */
    public static void init(String logFileName,String logLevel) {
        init("AppLogger", logFileName, true,logLevel);
    }
    /**
     * 简化初始化
     */
    public static void init(String logFileName) {
        init("AppLogger", logFileName, true,"ALL");
    }

    /**
     * 确保日志目录存在
     */
    private static void ensureLogDirectoryExists(String filePath) throws IOException {
        File logFile = new File(filePath);
        File logDir = logFile.getParentFile();

        if (logDir != null && !logDir.exists()) {
            boolean created = logDir.mkdirs();

            if (!created) {
                throw new IOException("无法创建日志目录: " + logDir.getAbsolutePath());
            }

            // 设置目录权限（如果支持）
            setDirectoryPermissions(logDir);
        }
    }

    /**
     * 设置目录权限（可选）
     */
    private static void setDirectoryPermissions(File dir) {
        // 尝试设置目录可写
        if (!dir.canWrite()) {
            boolean writable = dir.setWritable(true);
            if (!writable) {
                System.err.println("警告: 无法设置日志目录可写权限");
            }
        }
    }

    /**
     * 记录信息级别日志
     */
    public static void info(String message) {
        if (logger != null) {
            logger.info(message);
        } else {
            System.out.println("[INFO] " + message);
        }
    }

    /**
     * 记录警告级别日志
     */
    public static void warn(String message) {
        if (logger != null) {
            logger.warning(message);
        } else {
            System.out.println("[WARN] " + message);
        }
    }

    /**
     * 记录错误级别日志
     */
    public static void error(String message) {
        if (logger != null) {
            logger.severe(message);
        } else {
            System.err.println("[ERROR] " + message);
        }
    }

    /**
     * 记录调试级别日志
     */
    public static void debug(String message) {
        if (logger != null) {
            logger.fine(message);
        } else {
            System.out.println("[DEBUG] " + message);
        }
    }

    /**
     * 记录异常信息
     */
    public static void error(String message, Throwable throwable) {
        if (logger != null) {
            logger.log(Level.SEVERE, message, throwable);
        } else {
            System.err.println("[ERROR] " + message);
            throwable.printStackTrace();
        }
    }

    /**
     * 记录格式化信息
     */
    public static void infoFormat(String format, Object... args) {
        info(String.format(format, args));
    }

    /**
     * 记录JRE信息（调用JreInfoDetector）
     */
    public static void logJreInfo() {
        if (logger == null) {
            init("app.log"); // 自动初始化
        }

        info("======= 开始记录JRE环境信息 =======");

        // 记录简化的JRE信息
        Map<String, String> simpleInfo = JreInfoDetector.getSimpleJreInfo();
        for (Map.Entry<String,String> entry : simpleInfo.entrySet()) {
            info(String.format("%-20s: %s", entry.getKey(), entry.getValue()));
        }

        // 记录内存信息
        Map<String,Long> memoryInfo = JreInfoDetector.getMemoryInfo();
        info(String.format("内存使用 - 最大:%dMB, 已分配:%dMB, 已用:%dMB, 空闲:%dMB",
                memoryInfo.get("max"), memoryInfo.get("total"),
                memoryInfo.get("used"), memoryInfo.get("free")));

        info("======= JRE环境信息记录完成 =======");
    }

    /**
     * 获取日志文件路径
     */
    public static String getLogFilePath() {
        return logFilePath;
    }

    /**
     * 关闭日志系统
     */
    public static void shutdown() {
        if (logger != null) {
            for (Handler handler : logger.getHandlers()) {
                handler.close();
            }
        }
    }
}
