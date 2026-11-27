package com.poly.sof309.controllers;

import Filter.AuthenticationFilter;
import Filter.AuthorizationFilter;
import Models.TaiKhoan;
import Models.VaiTroHeThong;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.io.IOException;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

/**
 * =========================================================================
 * [Y3] UNIT TEST BẢO MẬT PHÂN QUYỀN VÀ XÁC THỰC (AUTHENTICATION & AUTHORIZATION)
 * Sinh viên: Vòng Kiệt - MSSV: TV00514 - Lớp: SD21307
 * Bao gồm các ca kiểm thử:
 * - TC_AUTH_03: Chặn truy cập khu vực quản trị khi chưa đăng nhập (Session rỗng)
 * - Kiểm thử phân quyền: Ngăn sinh viên/giảng viên vào sai khu vực (HTTP 403 Forbidden)
 * =========================================================================
 */
public class SecurityFilterTest {

    private AuthenticationFilter authFilter;
    private AuthorizationFilter roleFilter;

    @BeforeEach
    void setUp() {
        authFilter = new AuthenticationFilter();
        roleFilter = new AuthorizationFilter();
    }

    // =====================================================================
    // 1. TC_AUTH_03: AUTHENTICATION FILTER
    // =====================================================================

    @Test
    @DisplayName("TC_AUTH_03a: Chặn truy cập khu vực bảo mật khi session = null")
    @Timeout(value = 2, unit = TimeUnit.SECONDS)
    void testAuthFilter_NoSession_RedirectsToLogin() throws IOException, ServletException {
        TestContext ctx = createContext("/admin/sinhvien", null);

        authFilter.doFilter(ctx.request, ctx.response, ctx.chain);

        assertTrue(ctx.redirectedUrl.contains("/login"),
                "Chưa có session phải bị chuyển hướng về trang /login");
        assertFalse(ctx.chainCalled, "Không được cho phép đi tiếp vào controller/servlet");
    }

    @Test
    @DisplayName("TC_AUTH_03b: Chặn truy cập khi session tồn tại nhưng user = null")
    @Timeout(value = 2, unit = TimeUnit.SECONDS)
    void testAuthFilter_EmptySessionUser_RedirectsToLogin() throws IOException, ServletException {
        Map<String, Object> sessionData = new HashMap<>();
        TestContext ctx = createContext("/admin/sinhvien", sessionData);

        authFilter.doFilter(ctx.request, ctx.response, ctx.chain);

        assertTrue(ctx.redirectedUrl.contains("/login"),
                "Session không có user phải bị chuyển hướng về trang /login");
        assertFalse(ctx.chainCalled);
    }

    @Test
    @DisplayName("TC_AUTH_03c: Cho phép đi tiếp khi session đã có thông tin user")
    @Timeout(value = 2, unit = TimeUnit.SECONDS)
    void testAuthFilter_ValidUser_ProceedsToChain() throws IOException, ServletException {
        Map<String, Object> sessionData = new HashMap<>();
        TaiKhoan user = new TaiKhoan();
        user.setEmail("admin@fpt.edu.vn");
        sessionData.put("user", user);

        TestContext ctx = createContext("/admin/sinhvien", sessionData);

        authFilter.doFilter(ctx.request, ctx.response, ctx.chain);

        assertNull(ctx.redirectedUrl, "Đã đăng nhập không được redirect");
        assertTrue(ctx.chainCalled, "Đã đăng nhập phải cho phép đi tiếp vào chain");
    }

    // =====================================================================
    // 2. AUTHORIZATION FILTER & ROLE ACCESS CONTROL
    // =====================================================================

    @Test
    @DisplayName("Chặn sinh viên truy cập vào khu vực quản trị /admin/* (HTTP 403)")
    @Timeout(value = 2, unit = TimeUnit.SECONDS)
    void testRoleFilter_StudentAccessingAdmin_Returns403() throws IOException, ServletException {
        Map<String, Object> sessionData = new HashMap<>();
        TaiKhoan student = new TaiKhoan();
        student.setTenVaiTro(VaiTroHeThong.STUDENT.name());
        sessionData.put("user", student);

        TestContext ctx = createContext("/admin/taikhoan", sessionData);

        roleFilter.doFilter(ctx.request, ctx.response, ctx.chain);

        assertEquals(HttpServletResponse.SC_FORBIDDEN, ctx.sendErrorCode,
                "Sinh viên vào khu vực admin phải nhận mã lỗi 403 Forbidden");
        assertFalse(ctx.chainCalled);
    }

    @Test
    @DisplayName("Cho phép Admin truy cập vào khu vực quản trị /admin/*")
    @Timeout(value = 2, unit = TimeUnit.SECONDS)
    void testRoleFilter_AdminAccessingAdmin_Allowed() throws IOException, ServletException {
        Map<String, Object> sessionData = new HashMap<>();
        TaiKhoan admin = new TaiKhoan();
        admin.setTenVaiTro(VaiTroHeThong.ADMIN.name());
        sessionData.put("user", admin);

        TestContext ctx = createContext("/admin/taikhoan", sessionData);

        roleFilter.doFilter(ctx.request, ctx.response, ctx.chain);

        assertEquals(0, ctx.sendErrorCode);
        assertTrue(ctx.chainCalled, "Admin phải được quyền truy cập /admin/*");
    }

    @Test
    @DisplayName("Cho phép Giảng viên truy cập vào khu vực /giangvien/*")
    @Timeout(value = 2, unit = TimeUnit.SECONDS)
    void testRoleFilter_TeacherAccessingTeacherArea_Allowed() throws IOException, ServletException {
        Map<String, Object> sessionData = new HashMap<>();
        TaiKhoan teacher = new TaiKhoan();
        teacher.setTenVaiTro(VaiTroHeThong.TEACHER.name());
        sessionData.put("user", teacher);

        TestContext ctx = createContext("/giangvien/nhapdiem", sessionData);

        roleFilter.doFilter(ctx.request, ctx.response, ctx.chain);

        assertEquals(0, ctx.sendErrorCode);
        assertTrue(ctx.chainCalled, "Giảng viên phải được quyền truy cập /giangvien/*");
    }

    @Test
    @DisplayName("Cho phép Sinh viên truy cập vào khu vực /sinhvien/*")
    @Timeout(value = 2, unit = TimeUnit.SECONDS)
    void testRoleFilter_StudentAccessingStudentArea_Allowed() throws IOException, ServletException {
        Map<String, Object> sessionData = new HashMap<>();
        TaiKhoan student = new TaiKhoan();
        student.setTenVaiTro(VaiTroHeThong.STUDENT.name());
        sessionData.put("user", student);

        TestContext ctx = createContext("/sinhvien/bangdiem", sessionData);

        roleFilter.doFilter(ctx.request, ctx.response, ctx.chain);

        assertEquals(0, ctx.sendErrorCode);
        assertTrue(ctx.chainCalled, "Sinh viên phải được quyền truy cập /sinhvien/*");
    }

    // =====================================================================
    // HELPER MOCK CONTEXT SỬ DỤNG DYNAMIC PROXY
    // =====================================================================

    private static class TestContext {
        HttpServletRequest request;
        HttpServletResponse response;
        FilterChain chain;

        String redirectedUrl = null;
        int sendErrorCode = 0;
        boolean chainCalled = false;
    }

    private TestContext createContext(String servletPath, Map<String, Object> sessionAttrs) {
        TestContext ctx = new TestContext();

        HttpSession session = null;
        if (sessionAttrs != null) {
            session = (HttpSession) Proxy.newProxyInstance(
                    HttpSession.class.getClassLoader(),
                    new Class<?>[]{HttpSession.class},
                    (proxy, method, args) -> {
                        if ("getAttribute".equals(method.getName())) {
                            return sessionAttrs.get(args[0]);
                        }
                        return null;
                    }
            );
        }

        final HttpSession finalSession = session;
        ctx.request = (HttpServletRequest) Proxy.newProxyInstance(
                HttpServletRequest.class.getClassLoader(),
                new Class<?>[]{HttpServletRequest.class},
                (proxy, method, args) -> {
                    String name = method.getName();
                    if ("getSession".equals(name)) {
                        return finalSession;
                    }
                    if ("getServletPath".equals(name) || "getRequestURI".equals(name)) {
                        return servletPath;
                    }
                    if ("getContextPath".equals(name)) {
                        return "";
                    }
                    return null;
                }
        );

        ctx.response = (HttpServletResponse) Proxy.newProxyInstance(
                HttpServletResponse.class.getClassLoader(),
                new Class<?>[]{HttpServletResponse.class},
                (proxy, method, args) -> {
                    String name = method.getName();
                    if ("sendRedirect".equals(name)) {
                        ctx.redirectedUrl = (String) args[0];
                        return null;
                    }
                    if ("sendError".equals(name)) {
                        ctx.sendErrorCode = (int) args[0];
                        return null;
                    }
                    return null;
                }
        );

        ctx.chain = (req, resp) -> ctx.chainCalled = true;

        return ctx;
    }
}
