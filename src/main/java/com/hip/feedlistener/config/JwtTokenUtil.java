package com.hip.feedlistener.config;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;




@Component
public class JwtTokenUtil {

	@Value("${jwt.secret}")
	private String jwtSecret;

	@Value("${jwt.token.validity}")
	private long tokenValidity;
	
	@Value("${hfr.id}")
	private String hfrId;
	
   @Autowired
	private JwtUserDetailsService authService;
   
   public JwtTokenResponse authenticateUser() throws Exception {
		System.out.println("CALL");
		try {
			final UserDetails userDetails = authService.loadUserByUsername(hfrId);
			System.out.println(userDetails.toString());

			final String token = this.generateUserToken(userDetails);

			return new JwtTokenResponse(token, null, userDetails.getAuthorities());
		} catch (Exception e) {

			throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
					"Internal server error during authentication");
		}
	}
	
   private String createToken(Map<String, Object> claims, UserDetails userDetails) {

	    //claims.put("role", userDetails.getAuthorities());
       
	    return Jwts.builder()
	            .setClaims(claims)
	            .setSubject(hfrId)
	            .setIssuedAt(new Date(System.currentTimeMillis()))
	            .setExpiration(new Date(System.currentTimeMillis() + tokenValidity * 1000))
	            .signWith(SignatureAlgorithm.HS512, jwtSecret)
	            .compact();
	}
   
   public String generateUserToken(UserDetails userDetails) {
		Map<String, Object> claims = new HashMap<>();
		return createToken(claims, userDetails);
	}


	public Claims getClaims(final String token) {
		try {
			Claims body = Jwts.parser().setSigningKey(jwtSecret).parseClaimsJws(token).getBody();
			return body;
		} catch (Exception e) {
			System.out.println(e.getMessage() + " => " + e);
		}
		return null;
	}

	public boolean validateUserToken(String jwtToken, UserDetails userDetails) {
		final String username = this.getUsernameFromToken(jwtToken);
		return (username.equals(userDetails.getUsername()) && !isTokenExpired(jwtToken));
	}

	// check if the token has expired
	private Boolean isTokenExpired(String token) {
		final Date expiration = getExpirationDateFromToken(token);
		return expiration.before(new Date());
	}

	public Date getExpirationDateFromToken(String token) {
		return this.getClaims(token).getExpiration();
	}

	public String getUsernameFromToken(String token) {
		String user = this.getClaims(token).getSubject();
		if(Objects.nonNull(user)) {
		return user;
		}else {
			return "User Invalid";
		}
	}

}
