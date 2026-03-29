package com.pizzashop.controller;

import com.pizzashop.model.User;
import com.pizzashop.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * LUỒNG HOẠT ĐỘNG:
 *
 *  [Python camera]                    [Spring Boot]                  [Browser]
 *      │                                   │                             │
 *      │── POST /api/face-login ──────────>│                             │
 *      │   body: {"name":"PHU","token":"…"}│                             │
 *      │                                   │─ lưu pending login ─────>  │
 *      │<── 200 OK ──────────────────────  │                             │
 *      │                                   │                             │
 *      │                                   │<── GET /api/face-login/poll │ (mỗi 1s)
 *      │                                   │─ trả session token ────────>│
 *      │                                   │                             │── redirect → /
 */
@RestController
@RequestMapping("/api/face-login")
public class FaceLoginController {

    private final UserRepository userRepository;

    // Lưu tạm kết quả nhận diện: sessionKey → { name, email, redirect }
    // Key = một token ngắn hạn (Python và Browser dùng chung token này)
    private static final ConcurrentHashMap<String, Map<String, String>> pendingLogins
            = new ConcurrentHashMap<>();

    // Token mặc định nếu Python không gửi token (dùng chung cho demo đơn giản)
    private static final String DEFAULT_TOKEN = "face-shared-token";

    public FaceLoginController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Python gọi endpoint này khi nhận diện được khuôn mặt.
     * POST /api/face-login
     * Body: { "name": "PHU", "token": "face-shared-token" }
     */
    @PostMapping
    public ResponseEntity<?> faceDetected(@RequestBody Map<String, String> body) {

        String faceName = body.getOrDefault("name", "").trim().toUpperCase();
        String token    = body.getOrDefault("token", DEFAULT_TOKEN);

        // Map tên khuôn mặt → email
        String email = switch (faceName) {
            case "PHU"   -> "phu@pizzashop.com";
            case "ADMIN" -> "admin@pizzashop.com";
            // Thêm người khác vào đây:
            // case "ANH" -> "anh@pizzashop.com";
            default -> null;
        };

        if (email == null) {
            return ResponseEntity.status(401)
                    .body(Map.of("success", false, "message", "Unknown face: " + faceName));
        }

        User user = userRepository.findByEmail(email).orElse(null);
        if (user == null) {
            return ResponseEntity.status(404)
                    .body(Map.of("success", false, "message", "User not in DB: " + email));
        }

        String redirectUrl = user.getRole() == User.Role.ADMIN ? "/admin" : "/";

        // Lưu tạm thông tin đăng nhập, browser sẽ poll lấy
        pendingLogins.put(token, Map.of(
                "name",     user.getFullName(),
                "email",    user.getEmail(),
                "role",     user.getRole().name(),
                "redirect", redirectUrl
        ));

        System.out.println("✅ Face detected: " + faceName + " → " + email);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Login queued for " + user.getFullName()
        ));
    }

    /**
     * Browser polling endpoint (mỗi 1 giây).
     * GET /api/face-login/poll?token=face-shared-token
     *
     * Nếu có kết quả → tạo session Spring Security → trả redirect URL
     * Nếu chưa có → trả { "success": false }
     */
    @GetMapping("/poll")
    public ResponseEntity<?> poll(
            @RequestParam(defaultValue = DEFAULT_TOKEN) String token,
            HttpServletRequest request) {

        Map<String, String> loginData = pendingLogins.remove(token);

        if (loginData == null) {
            return ResponseEntity.ok(Map.of("success", false));
        }

        String email = loginData.get("email");
        String role  = "ROLE_" + loginData.get("role");

        // Tạo Authentication và ghi vào Session
        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                email, null,
                Collections.singletonList(new SimpleGrantedAuthority(role))
        );

        SecurityContext ctx = SecurityContextHolder.createEmptyContext();
        ctx.setAuthentication(auth);
        SecurityContextHolder.setContext(ctx);

        HttpSession session = request.getSession(true);
        session.setAttribute(
            HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, ctx
        );

        System.out.println("🔐 Session created for: " + email);

        return ResponseEntity.ok(Map.of(
                "success",  true,
                "name",     loginData.get("name"),
                "email",    email,
                "role",     loginData.get("role"),
                "redirect", loginData.get("redirect")
        ));
    }
}
