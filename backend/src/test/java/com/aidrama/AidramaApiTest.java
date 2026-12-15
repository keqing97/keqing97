package com.aidrama;

import com.aidrama.entity.Role;
import com.aidrama.entity.User;
import com.aidrama.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.Environment;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 端到端接口测试：使用随机端口启动真实 Tomcat + H2（MySQL 模式），
 * 覆盖注册登录、JWT、RBAC 越权、审核状态流转、分页检索、收藏与剧集集数冲突。
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class AidramaApiTest {

    @Autowired
    private Environment environment;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private final HttpClient client = HttpClient.newHttpClient();

    private record Resp(int status, String body) {
    }

    @BeforeEach
    void seedUsers() {
        ensureUser("admin", "管理员", Role.ADMIN, "Admin@123");
        ensureUser("2024001", "漫剧作者小孔", Role.USER, "Test@1234");
        ensureUser("2024002", "阿星", Role.USER, "Test@1234");
    }

    private void ensureUser(String username, String nickname, Role role, String password) {
        if (userRepository.findByUsername(username).isEmpty()) {
            User user = new User();
            user.setUsername(username);
            user.setPassword(passwordEncoder.encode(password));
            user.setNickname(nickname);
            user.setRole(role);
            user.setEnabled(true);
            userRepository.save(user);
        }
    }

    private String baseUrl() {
        return "http://127.0.0.1:" + environment.getProperty("local.server.port");
    }

    private Resp send(String method, String path, String json, String token) throws Exception {
        HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create(baseUrl() + path));
        if (json != null) {
            builder.header("Content-Type", "application/json");
        }
        if (token != null) {
            builder.header("Authorization", "Bearer " + token);
        }
        HttpRequest.BodyPublisher publisher = json == null
                ? HttpRequest.BodyPublishers.noBody()
                : HttpRequest.BodyPublishers.ofString(json, StandardCharsets.UTF_8);
        builder.method(method, publisher);
        HttpResponse<String> response = client.send(builder.build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        return new Resp(response.statusCode(), response.body());
    }

    private String token(String username, String password) throws Exception {
        Resp resp = send("POST", "/api/auth/login",
                "{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}", null);
        assertThat(resp.status()).isEqualTo(200);
        return extract(resp.body(), "token");
    }

    private String extract(String body, String key) {
        Matcher matcher = Pattern.compile("\"" + key + "\":\"?([^\",}]+)\"?").matcher(body);
        assertThat(matcher.find()).as("响应中应包含 " + key + "：" + body).isTrue();
        return matcher.group(1);
    }

    private long createDrama(String token, String title, String category) throws Exception {
        Resp resp = send("POST", "/api/dramas",
                "{\"title\":\"" + title + "\",\"category\":\"" + category + "\"}", token);
        assertThat(resp.status()).isEqualTo(200);
        return Long.parseLong(extract(resp.body(), "id"));
    }

    private void approve(long dramaId) throws Exception {
        Resp resp = send("POST", "/api/admin/dramas/" + dramaId + "/approve",
                "{\"remark\":\"通过\"}", token("admin", "Admin@123"));
        assertThat(resp.status()).isEqualTo(200);
        assertThat(resp.body()).contains("\"status\":\"APPROVED\"");
    }

    @Test
    void registerAndLoginShouldIssueToken() throws Exception {
        Resp register = send("POST", "/api/auth/register",
                "{\"username\":\"2024999\",\"password\":\"Test@1234\",\"nickname\":\"新同学\"}", null);
        assertThat(register.status()).isEqualTo(200);
        assertThat(register.body()).contains("\"code\":0").contains("\"role\":\"USER\"");

        Resp wrong = send("POST", "/api/auth/login",
                "{\"username\":\"2024999\",\"password\":\"wrong-password\"}", null);
        assertThat(wrong.status()).isEqualTo(401);
    }

    @Test
    void unauthenticatedWriteShouldBeRejected() throws Exception {
        Resp resp = send("POST", "/api/dramas",
                "{\"title\":\"未登录投稿\",\"category\":\"都市脑洞\"}", null);
        assertThat(resp.status()).isEqualTo(401);
    }

    @Test
    void auditFlowShouldPublishDramaToPublicList() throws Exception {
        String userToken = token("2024001", "Test@1234");
        String adminToken = token("admin", "Admin@123");

        Resp created = send("POST", "/api/dramas",
                "{\"title\":\"审核流转测试\",\"category\":\"悬疑推理\",\"description\":\"测试简介\"}", userToken);
        assertThat(created.status()).isEqualTo(200);
        assertThat(created.body()).contains("\"status\":\"PENDING\"");
        long dramaId = Long.parseLong(extract(created.body(), "id"));

        // 未上架时匿名访问详情应 404
        assertThat(send("GET", "/api/dramas/" + dramaId, null, null).status()).isEqualTo(404);

        // 普通用户不能审核
        Resp forbidden = send("POST", "/api/admin/dramas/" + dramaId + "/approve", "{}", userToken);
        assertThat(forbidden.status()).isEqualTo(403);

        // 管理员审核通过
        Resp approved = send("POST", "/api/admin/dramas/" + dramaId + "/approve",
                "{\"remark\":\"通过\"}", adminToken);
        assertThat(approved.status()).isEqualTo(200);
        assertThat(approved.body()).contains("\"status\":\"APPROVED\"");

        Resp detail = send("GET", "/api/dramas/" + dramaId, null, null);
        assertThat(detail.status()).isEqualTo(200);
        assertThat(detail.body()).contains("审核流转测试");

        // 审核日志应有 SUBMIT + APPROVE 两条
        Resp logs = send("GET", "/api/dramas/" + dramaId + "/audit-logs", null, userToken);
        assertThat(logs.status()).isEqualTo(200);
        assertThat(logs.body()).contains("SUBMIT").contains("APPROVE");
    }

    @Test
    void episodeDuplicateShouldBeRejectedAndTotalUpdated() throws Exception {
        String userToken = token("2024001", "Test@1234");
        long dramaId = createDrama(userToken, "剧集测试", "甜宠恋爱");

        Resp first = send("POST", "/api/dramas/" + dramaId + "/episodes",
                "{\"episodeNo\":1,\"title\":\"第一集\",\"duration\":120}", userToken);
        assertThat(first.status()).isEqualTo(200);
        assertThat(first.body()).contains("\"episodeNo\":1");

        Resp duplicate = send("POST", "/api/dramas/" + dramaId + "/episodes",
                "{\"episodeNo\":1,\"title\":\"重复集数\",\"duration\":90}", userToken);
        assertThat(duplicate.status()).isEqualTo(409);

        Resp detail = send("GET", "/api/dramas/" + dramaId, null, userToken);
        assertThat(detail.status()).isEqualTo(200);
        assertThat(detail.body()).contains("\"totalEpisodes\":1");
    }

    @Test
    void searchFiltersAndPaginationShouldWork() throws Exception {
        String userToken = token("2024001", "Test@1234");
        String[] titles = {"搜索测试·星海", "搜索测试·长安", "搜索测试·星海二"};
        String[] categories = {"科幻末世", "古风穿越", "科幻末世"};
        for (int i = 0; i < titles.length; i++) {
            long id = createDrama(userToken, titles[i], categories[i]);
            approve(id);
        }

        Resp page = send("GET",
                "/api/dramas?keyword=" + enc("搜索测试") + "&category=" + enc("科幻末世") + "&size=1",
                null, null);
        assertThat(page.status()).isEqualTo(200);
        assertThat(page.body()).contains("\"total\":2").contains("\"totalPages\":2");
    }

    private String enc(String text) {
        return java.net.URLEncoder.encode(text, StandardCharsets.UTF_8);
    }

    @Test
    void favoriteToggleShouldBePersisted() throws Exception {
        String userToken = token("2024001", "Test@1234");
        long dramaId = createDrama(userToken, "收藏测试", "都市脑洞");
        approve(dramaId);

        Resp fav = send("POST", "/api/dramas/" + dramaId + "/favorite", null, userToken);
        assertThat(fav.status()).isEqualTo(200);
        assertThat(fav.body()).contains("\"data\":true");

        Resp detail = send("GET", "/api/dramas/" + dramaId, null, userToken);
        assertThat(detail.status()).isEqualTo(200);
        assertThat(detail.body()).contains("\"favorited\":true");

        Resp unfav = send("DELETE", "/api/dramas/" + dramaId + "/favorite", null, userToken);
        assertThat(unfav.status()).isEqualTo(200);
        assertThat(unfav.body()).contains("\"data\":false");
    }

    @Test
    void editShouldRequireOwnerOrAdmin() throws Exception {
        String ownerToken = token("2024001", "Test@1234");
        long dramaId = createDrama(ownerToken, "权限测试", "热血玄幻");

        Resp forbidden = send("PUT", "/api/dramas/" + dramaId,
                "{\"title\":\"越权修改\",\"category\":\"热血玄幻\"}", token("2024002", "Test@1234"));
        assertThat(forbidden.status()).isEqualTo(403);
    }

    @Test
    void rejectedDramaCanBeResubmitted() throws Exception {
        String userToken = token("2024001", "Test@1234");
        long dramaId = createDrama(userToken, "驳回重提测试", "古风穿越");

        Resp rejected = send("POST", "/api/admin/dramas/" + dramaId + "/reject",
                "{\"reason\":\"简介太短\"}", token("admin", "Admin@123"));
        assertThat(rejected.status()).isEqualTo(200);
        assertThat(rejected.body()).contains("\"status\":\"REJECTED\"").contains("简介太短");

        Resp resubmit = send("POST", "/api/dramas/" + dramaId + "/resubmit", null, userToken);
        assertThat(resubmit.status()).isEqualTo(200);
        assertThat(resubmit.body()).contains("\"status\":\"PENDING\"");
    }
}
