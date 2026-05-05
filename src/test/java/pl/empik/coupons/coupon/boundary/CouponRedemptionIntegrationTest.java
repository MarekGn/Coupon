package pl.empik.coupons.coupon.boundary;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import pl.empik.coupons.coupon.entity.Coupon;
import pl.empik.coupons.coupon.entity.CouponRepository;
import pl.empik.coupons.ipgeo.control.IpGeoService;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class CouponRedemptionIntegrationTest {

    private static final String POLISH_IP = "83.0.0.1";
    private static final String GERMAN_IP = "2.160.0.1";

    @Container
    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:17-alpine")
            .withDatabaseName("coupons")
            .withUsername("coupons")
            .withPassword("coupons");

    @DynamicPropertySource
    static void registerProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CouponRepository couponRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @MockitoBean
    private IpGeoService ipGeoService;

    @BeforeEach
    void setUp() {
        jdbcTemplate.update("delete from coupon_redemptions");
        jdbcTemplate.update("delete from coupons");
        Mockito.when(ipGeoService.resolve(POLISH_IP)).thenReturn("PL");
        Mockito.when(ipGeoService.resolve(GERMAN_IP)).thenReturn("DE");
    }

    @Test
    void createThenRedeemRoundTrip() throws Exception {
        mockMvc.perform(post("/api/v1/coupons")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "code": "wiosna-2026", "maxUsage": 2, "country": "pl" }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").value("WIOSNA-2026"))
                .andExpect(jsonPath("$.country").value("PL"))
                .andExpect(jsonPath("$.maxUsage").value(2))
                .andExpect(jsonPath("$.currentUsage").value(0));

        mockMvc.perform(post("/api/v1/coupons/redeem")
                        .header("X-Forwarded-For", POLISH_IP)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "code": "WIOSNA-2026", "userId": "00000000-0000-0000-0000-000000000010" }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("WIOSNA-2026"));
    }

    @Test
    void redeemSucceedsAtRedeemEndpoint() throws Exception {
        couponRepository.saveAndFlush(new Coupon(UUID.randomUUID(), "WIOSNA", LocalDateTime.now(), 5, "PL"));

        mockMvc.perform(post("/api/v1/coupons/redeem")
                        .header("X-Forwarded-For", POLISH_IP)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "code": "wiosna",
                                  "userId": "00000000-0000-0000-0000-000000000001"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("WIOSNA"))
                .andExpect(jsonPath("$.userId").value("00000000-0000-0000-0000-000000000001"))
                .andExpect(jsonPath("$.redeemedAt").exists());
    }

    @Test
    void redeemFailsWithLimitReachedAndDoesNotInsertRedemption() throws Exception {
        UUID couponId = UUID.randomUUID();
        couponRepository.saveAndFlush(new Coupon(couponId, "WIOSNA", LocalDateTime.now(), 1, "PL"));
        jdbcTemplate.update("update coupons set current_usage = max_usage where id = ?", couponId);

        mockMvc.perform(post("/api/v1/coupons/redeem")
                        .header("X-Forwarded-For", POLISH_IP)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "code": "wiosna",
                                  "userId": "00000000-0000-0000-0000-000000000002"
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("coupon-usage-limit-reached"));

        Integer count = jdbcTemplate.queryForObject(
                "select count(*) from coupon_redemptions where coupon_id = ?",
                Integer.class, couponId);
        assertThat(count).isZero();
    }

    @Test
    void redeemUnknownCodeReturns404() throws Exception {
        mockMvc.perform(post("/api/v1/coupons/redeem")
                        .header("X-Forwarded-For", POLISH_IP)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "code": "no-such-coupon",
                                  "userId": "00000000-0000-0000-0000-000000000404"
                                }
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("coupon-not-found"));
    }

    @Test
    void redeemFromWrongCountryReturns403AndDoesNotIncrement() throws Exception {
        UUID couponId = UUID.randomUUID();
        couponRepository.saveAndFlush(new Coupon(couponId, "WIOSNA", LocalDateTime.now(), 5, "PL"));

        mockMvc.perform(post("/api/v1/coupons/redeem")
                        .header("X-Forwarded-For", GERMAN_IP)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "code": "wiosna",
                                  "userId": "00000000-0000-0000-0000-000000000777"
                                }
                                """))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("coupon-country-not-allowed"));

        Integer currentUsage = jdbcTemplate.queryForObject(
                "select current_usage from coupons where id = ?", Integer.class, couponId);
        assertThat(currentUsage).isZero();
    }

    @Test
    void sameUserCannotRedeemTwice() throws Exception {
        UUID couponId = UUID.randomUUID();
        couponRepository.saveAndFlush(new Coupon(couponId, "WIOSNA", LocalDateTime.now(), 5, "PL"));

        String body = """
                { "code": "wiosna", "userId": "00000000-0000-0000-0000-000000000099" }
                """;

        mockMvc.perform(post("/api/v1/coupons/redeem")
                        .header("X-Forwarded-For", POLISH_IP)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/coupons/redeem")
                        .header("X-Forwarded-For", POLISH_IP)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("coupon-already-redeemed"));

        Integer redemptionCount = jdbcTemplate.queryForObject(
                "select count(*) from coupon_redemptions where coupon_id = ?",
                Integer.class, couponId);
        assertThat(redemptionCount).isOne();

        Integer currentUsage = jdbcTemplate.queryForObject(
                "select current_usage from coupons where id = ?", Integer.class, couponId);
        assertThat(currentUsage).isOne();
    }

    @Test
    void createDuplicateCodeReturns409CaseInsensitively() throws Exception {
        mockMvc.perform(post("/api/v1/coupons")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "code": "wiosna", "maxUsage": 5, "country": "PL" }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/coupons")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "code": "WIOSNA", "maxUsage": 10, "country": "PL" }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("coupon-code-already-exists"));
    }
}
