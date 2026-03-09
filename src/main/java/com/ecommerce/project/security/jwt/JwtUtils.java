package com.ecommerce.project.security.jwt;

import com.ecommerce.project.security.jwt.services.Imp.UserDetailsImp;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;
import org.springframework.web.util.WebUtils;

import javax.crypto.SecretKey;
import java.security.Key;
import java.util.Date;

@Component
public class JwtUtils {

    private static final Logger logger = LoggerFactory.getLogger(JwtUtils.class);

    @Value("${spring.app.jwtSecret}")
    private final String jwtSecret;

    @Value("${spring.ecom.app.jwtCookieName}")
    private final String jwtCookie;

    public JwtUtils( @Value("${spring.app.jwtSecret}") String jwtSecret,
                     @Value("${spring.ecom.app.jwtCookieName}") String jwtCookie){

        this.jwtSecret=jwtSecret;
        this.jwtCookie=jwtCookie;
    }

    public String getJwtFromCookies(HttpServletRequest request){
        Cookie cookie = WebUtils.getCookie(request,jwtCookie);
        if(cookie != null){
            logger.debug("JwtUtils.getJwtFromCookies:{}",cookie.getValue());
            return cookie.getValue();
        }
        else{
            return null;
        }
    }

    public ResponseCookie generateJwtCookie(UserDetailsImp userPrincipal) {
        String jwt = generateJwtTokenFromUserName(userPrincipal.getUsername());
        ResponseCookie cookie = ResponseCookie.from(jwtCookie, jwt)
                .path("/").maxAge(24 * 60 * 60).
                httpOnly(true).
                secure(true).build();

        return cookie;
    }

    public String generateJwtHeader(HttpServletRequest request){

        String jwtAuthorHeader = request.getHeader("Authorization");

        if(jwtAuthorHeader != null && jwtAuthorHeader.startsWith("Bearer ")){

            return jwtAuthorHeader.substring(7);
        }
        return null;

    }

    public ResponseCookie generateCleanJwtCookie() {

        ResponseCookie cookie = ResponseCookie.from(jwtCookie, null)
                .path("/").build();
        return cookie;
    }

    public String generateJwtTokenFromUserName(String username){
        int expirationTime = 10*60*1000;

        return Jwts.builder().
                subject(username)
                .issuedAt(new Date())
                .expiration(new Date((new Date().getTime() + expirationTime)))
                .signWith(key())
                .compact();
    }

    public String getUserNameFromJwtToken(String token){

        return Jwts.parser()
                .verifyWith((SecretKey) key()).build().parseSignedClaims(token).getPayload().getSubject();
    }

    public Key key(){

        return Keys.hmacShaKeyFor(

                Decoders.BASE64.decode(jwtSecret)
        );
    }

    public boolean validateJwtToken(String token){

        try{
            Jwts.parser().verifyWith((SecretKey) key())
                    .build().parseSignedClaims(token);
            return true;
        }
        catch (MalformedJwtException e){
            logger.error("Invalid JWT token: {}",e.getMessage());
        }
        catch (ExpiredJwtException e){
            logger.error("JWT token is expired: {}",e.getMessage());
        }
        catch (UnsupportedJwtException e){
            logger.error("JWT token is unsupported: {}",e.getMessage());
        }
        catch (IllegalArgumentException e){
            logger.error("JWT claims string is empty: {}",e.getMessage());
        }
        return false;
    }
}