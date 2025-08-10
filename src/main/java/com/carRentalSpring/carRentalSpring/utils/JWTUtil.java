    package com.carRentalSpring.carRentalSpring.utils;

    import io.jsonwebtoken.Claims;
    import io.jsonwebtoken.Jwts;
    import io.jsonwebtoken.SignatureAlgorithm;
    import io.jsonwebtoken.io.Decoders;
    import io.jsonwebtoken.security.Keys;
    import jakarta.websocket.Decoder;
    import org.springframework.security.core.userdetails.UserDetails;
    import org.springframework.stereotype.Component;

    import java.security.Key;
    import java.util.Base64;
    import java.util.Date;
    import java.util.HashMap;
    import java.util.Map;
    import java.util.function.Function;

    @Component
    public class JWTUtil {

        // Secret key (phiên bản 0.9.1 sử dụng String thay vì Key)
    //    private final String SECRET_KEY = Base64.getEncoder().encodeToString("your_super_secret_key_with_at_least_32_characters".getBytes());

        // Trích xuất username từ JWT token
        public String extractUsername(String token) {
            return extractClaim(token, Claims::getSubject);
        }

        // Trích xuất ngày hết hạn của token
        public Date extractExpiration(String token) {
            return extractClaim(token, Claims::getExpiration);
        }

        // Trích xuất một claim cụ thể
        public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
            final Claims claims = extractAllClaims(token);
            return claimsResolver.apply(claims);
        }

        // Trích xuất tất cả claims từ token
        private Claims extractAllClaims(String token) {
            return Jwts.parserBuilder()
                    .setSigningKey(getSigningKey())
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
        }


        // Kiểm tra token đã hết hạn chưa
        private Boolean isTokenExpired(String token) {
            return extractExpiration(token).before(new Date());
        }

        // Tạo token từ thông tin của UserDetails
        public String generateToken(UserDetails userDetails) {
            return generateToken(new HashMap<>(), userDetails);
        }

        public String generateToken(Map<String, Object> extraClaims, UserDetails userDetails) {
            return Jwts.builder()
                    .setClaims(extraClaims)
                    .setSubject(userDetails.getUsername())
                    .setIssuedAt(new Date(System.currentTimeMillis()))
                    .setExpiration(new Date(System.currentTimeMillis() + 1000 * 60 * 24)) // Token có hạn 24 giờ
                    .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                    .compact();
        }

        public String generateRefreshToken(Map<String, Object> extraClaims, UserDetails userDetails) {
            return Jwts.builder()
                    .setClaims(extraClaims)
                    .setSubject(userDetails.getUsername())
                    .setIssuedAt(new Date(System.currentTimeMillis()))
                    .setExpiration(new Date(System.currentTimeMillis() + 604800000)) // Token hạn 7 ngày
                    .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                    .compact();
        }

        // Xác thực token
        public Boolean isTokenValid(String token, UserDetails userDetails) {
            final String username = extractUsername(token);
            return (username.equals(userDetails.getUsername()) && !isTokenExpired(token));
        }

        private Key getSigningKey(){
            byte[] keyBytes = Decoders.BASE64.decode("413F4428472B4B6250655368566D5970337336763979244226452948404D6351");
            return Keys.hmacShaKeyFor(keyBytes);
        }
    }
