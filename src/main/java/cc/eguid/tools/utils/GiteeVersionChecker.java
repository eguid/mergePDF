package cc.eguid.tools.utils;

import cc.eguid.tools.config.AppConfig;
import cc.eguid.tools.config.ConfigKeys;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

import java.io.IOException;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Gitee 开源项目版本检测工具类
 * 用于判断远程 Releases 中是否存在比本地版本更新的版本。
 *
 * 示例：
 *   boolean hasUpdate = GiteeVersionChecker.hasNewerVersion("eguid", "tvcast", "1.0.1");
 */
public final class GiteeVersionChecker {

    private static final String API_BASE_URL = "https://gitee.com/api/v5/repos";
    private static final ObjectMapper objectMapper = new ObjectMapper();

    // 使用单例 OkHttpClient，线程安全且带超时控制
    private static final OkHttpClient httpClient = new OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .build();

    private GiteeVersionChecker() {
        // 工具类禁止实例化
    }

    /**
     * 判断指定 Gitee 项目的最新 Release 是否大于给定版本
     *
     * @param owner         项目所有者（如 "eguid"）
     * @param repo          仓库名（如 "tvcast"）
     * @param currentVersion 当前本地版本（如 "1.0.1"）
     * @return true 表示存在更新版本；false 表示无更新或相等
     * @throws IOException 网络或解析异常
     */
    protected static boolean hasNewerVersion(String owner, String repo, String currentVersion) throws IOException {
        return hasNewerVersion(owner, repo, currentVersion, null);
    }

    /**
     * 带 access_token 的重载方法（用于提高 API 限流上限）
     *
     * @param owner         项目所有者
     * @param repo          仓库名
     * @param currentVersion 当前版本
     * @param accessToken   Gitee 私人访问令牌（可为 null）
     * @return 是否有新版本
     * @throws IOException 网络或解析异常
     */
    protected static boolean hasNewerVersion(String owner, String repo, String currentVersion, String accessToken)
            throws IOException {
        if (owner == null || repo == null || currentVersion == null) {
            throw new IllegalArgumentException("Owner, repo, and currentVersion must not be null");
        }

        String url = String.format("%s/%s/%s/releases", API_BASE_URL, owner, repo);
        if (accessToken != null && !accessToken.trim().isEmpty()) {
            url += "?access_token=" + accessToken;
        }

        Request request = new Request.Builder().url(url).build();

        try (Response response = httpClient.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("Gitee API request failed with code: " + response.code());
            }

            String json = response.body().string();
            List<Release> releases = objectMapper.readValue(json, new TypeReference<List<Release>>() {});

            String latestTag = releases.stream()
                    .map(Release::getTagName)
                    .filter(tag -> tag != null && !tag.trim().isEmpty())
                    .max(Comparator.comparing(v -> v, GiteeVersionChecker::compareVersion))
                    .orElse(null);

            if (latestTag == null) {
                throw new IOException("No valid release tags found in repository: " + owner + "/" + repo);
            }

            return compareVersion(latestTag, currentVersion) > 0;
        }
    }

    /**
     * 获取最新 Release 的 tag 名称（可用于日志或展示）
     */
    protected static String getLatestVersion(String owner, String repo) throws IOException {
        return getLatestVersion(owner, repo, null);
    }

    protected static String getLatestVersion(String owner, String repo, String accessToken) throws IOException {
        String url = String.format("%s/%s/%s/releases", API_BASE_URL, owner, repo);
        if (accessToken != null && !accessToken.trim().isEmpty()) {
            url += "?access_token=" + accessToken;
        }

        Request request = new Request.Builder().url(url).build();
        try (Response response = httpClient.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("Gitee API request failed with code: " + response.code());
            }
            String json = response.body().string();
            List<Release> releases = objectMapper.readValue(json, new TypeReference<List<Release>>() {});
            return releases.stream()
                    .map(Release::getTagName)
                    .filter(tag -> tag != null && !tag.trim().isEmpty())
                    .max(Comparator.comparing(v -> v, GiteeVersionChecker::compareVersion))
                    .orElse(null);
        }
    }

    // ------------------ 内部辅助方法 ------------------

    /**
     * 比较两个版本字符串（仅支持数字点分格式，如 1.2.3）
     * 忽略非数字部分（如 v1.0 → 视为 1.0），但建议使用纯数字 tag
     */
    private static int compareVersion(String v1, String v2) {
        // 移除可能的前缀（如 "v"）
        v1 = v1.replaceAll("^[vV]", "");
        v2 = v2.replaceAll("^[vV]", "");

        String[] parts1 = v1.split("\\.");
        String[] parts2 = v2.split("\\.");

        int len = Math.max(parts1.length, parts2.length);
        for (int i = 0; i < len; i++) {
            int num1 = i < parts1.length ? parseVersionPart(parts1[i]) : 0;
            int num2 = i < parts2.length ? parseVersionPart(parts2[i]) : 0;
            if (num1 != num2) {
                return Integer.compare(num1, num2);
            }
        }
        return 0;
    }

    private static int parseVersionPart(String part) {
        // 提取开头的数字部分（忽略 -beta, +build 等）
        StringBuilder digits = new StringBuilder();
        for (char c : part.toCharArray()) {
            if (Character.isDigit(c)) {
                digits.append(c);
            } else {
                break;
            }
        }
        return digits.length() > 0 ? Integer.parseInt(digits.toString()) : 0;
    }

    // ------------------ 内部 DTO ------------------

    @JsonIgnoreProperties(ignoreUnknown = true)
    private static class Release {
        private String tagName;

        public String getTagName() {
            return tagName;
        }

        @com.fasterxml.jackson.annotation.JsonProperty("tag_name")
        public void setTagName(String tagName) {
            this.tagName = tagName;
        }
    }

    /**
     * 检查当前软件是否有新版本更新
     * @return true:有新版本
     */
    public static boolean checkVersion(){
        AppConfig config=AppConfig.getInstance();
        String appName=config.getString(ConfigKeys.APP_NAME);
        String owner=config.getString(ConfigKeys.APP_COPYRIGHT);
        String version=config.getString(ConfigKeys.APP_VERSION);
        try {
            boolean hasUpdate=hasNewerVersion(owner,appName,version);
            return hasUpdate;
        } catch (IOException e) {
        }
        return false;
    }

    /**
     * 获取当前软件最新版本号
     * @return 最新版本号
     */
    public static String getLatestVersion(){
        AppConfig config=AppConfig.getInstance();
        String appName=config.getString(ConfigKeys.APP_NAME);
        String owner=config.getString(ConfigKeys.APP_COPYRIGHT);
        String version=config.getString(ConfigKeys.APP_VERSION);
        try {
            String latest = GiteeVersionChecker.getLatestVersion(owner, appName);
            return latest;
        } catch (IOException e) {
        }
        return version;
    }

}
