package cc.eguid.tools.config;

/**
 * 配置键常量定义
 * 避免在代码中硬编码字符串
 */
public class ConfigKeys {

    // 应用程序配置
    public static final String APP_NAME = "app.name";
    public static final String APP_FULLNAME="app.fullName";
    public static final String APP_VERSION = "app.version";
    public static final String APP_COPYRIGHT="app.copyright";

    public static final String APP_PUBLISH = "app.publish";
    public static final String APP_PUBLISHDATE = "app.publishDate";

    public static final String APP_DEBUG = "app.debug";

    // 服务器配置
    public static final String SERVER_PORT = "server.port";
    public static final String SERVER_HOST = "server.host";
    public static final String SERVER_TIMEOUT = "server.timeout";

    // 日志配置
    public static final String LOG_LEVEL = "log.level";
    public static final String LOG_FILE = "log.file";
    public static final String LOG_MAX_SIZE = "log.max.size";

    // UI配置
    public static final String UI_THEME = "ui.theme";
    public static final String UI_LANGUAGE = "ui.language";
    public static final String UI_FONT_SIZE = "ui.font.size";

}
