package com.hip.feedlistener.config;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;





@Service
public class JwtUserDetailsService implements UserDetailsService {
	
	@Value("${hfr.id}")
	private String hfrId;
	
	@Override
	public UserDetails loadUserByUsername(String userName) throws UsernameNotFoundException {
		 
		 
		if ( hfrId.equalsIgnoreCase(userName)) {
			 List<GrantedAuthority> authorities= new ArrayList<>();
			return new User(hfrId, "", true, true, true, true, authorities);
		} else {
			throw new UsernameNotFoundException("User not found with username: " + userName);
		}
	}
	
	
	
}

