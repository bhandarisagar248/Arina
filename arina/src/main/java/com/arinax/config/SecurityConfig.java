package com.arinax.config;

import com.arinax.entities.Role;
import com.arinax.entities.User;
import com.arinax.playloads.JwtAuthResponse;
import com.arinax.playloads.UserDto;
import com.arinax.repositories.RoleRepo;
import com.arinax.repositories.UserRepo;
import com.arinax.security.CustomUserDetailService;
import com.arinax.security.JwtAuthenticationEntryPoint;
import com.arinax.security.JwtAuthenticationFilter;
import com.arinax.security.JwtTokenHelper;
import com.arinax.services.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.http.HttpServletRequest;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.firewall.HttpFirewall;
import org.springframework.security.web.firewall.StrictHttpFirewall;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
//localhost:8085/oauth2/authorization/google
@Configuration
@EnableWebSecurity
@EnableWebMvc
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

    public static final String[] PUBLIC_URLS = {
            "/api/v1/auth/**",
            "/v3/api-docs/**",
            "/v2/api-docs",
            "/api/v1/auth/private",
            "/swagger-resources/**",
            "/swagger-ui/**",
            "/swagger-ui.html",
            "/webjars/**",
            "/api/v1/auth/request-otp",
            "http://localhost:53056/",
            "/ws/**",
            "/login**",
            "/error**",
            "/oauth2/**",
            "/favicon.ico",
            "/robots.txt"

    };

    @Autowired
    private CustomUserDetailService customUserDetailService;

    @Autowired
    private JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;

    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;
  
    @Autowired
	private JwtTokenHelper jwtTokenHelper;

	@Autowired
	private UserDetailsService userDetailsService;
    @Autowired
    UserService userService;
    @Autowired
    ModelMapper mapper;
//    @Bean
//    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
//        http
//            // 🔒 Disable CSRF for REST APIs
//            .csrf(csrf -> csrf.disable())
//
//            // 🌐 URL authorization rules
//            .authorizeHttpRequests(auth -> auth
//                .requestMatchers(PUBLIC_URLS).permitAll()
//                .requestMatchers(HttpMethod.GET).permitAll()
//                .anyRequest().authenticated()
//            )
//            .oauth2Login(oauth -> oauth
//            	    .successHandler((request, response, authentication) -> {
//            	        OAuth2User oauthUser = (OAuth2User) authentication.getPrincipal();
//            	        OAuth2AuthenticationToken authToken = (OAuth2AuthenticationToken) authentication;
//            	        String registrationId = authToken.getAuthorizedClientRegistrationId(); // "facebook" or "google"
//
//            	        String email = oauthUser.getAttribute("email");
//            	        String name = oauthUser.getAttribute("name");
//            	        String imageUrl = null;
//
//            	        if ("google".equalsIgnoreCase(registrationId)) {
//            	            imageUrl = oauthUser.getAttribute("picture");
//            	        } else if ("facebook".equalsIgnoreCase(registrationId)) {
//            	            Map<String, Object> pictureObj = oauthUser.getAttribute("picture");
//            	            Map<String, Object> data = (Map<String, Object>) pictureObj.get("data");
//            	            imageUrl = (String) data.get("url");
//            	        }
//
//            	        System.out.println("Profile Image URL: " + imageUrl);
//
//            	        // Save user
//            	        User user = userService.saveOAuthUser(name, imageUrl, email);
//
//            	        // Generate JWT token
//            	        UserDetails userDetails = userDetailsService.loadUserByUsername(email);
//            	        String token = jwtTokenHelper.generateToken(userDetails);
//
//            	        // Prepare response
//            	        JwtAuthResponse jwtResponse = new JwtAuthResponse();
//            	        jwtResponse.setToken(token);
//            	        jwtResponse.setUser(this.mapper.map(user, UserDto.class));
//
//            	        // Send JSON response
//            	        response.setContentType("application/json");
//            	        new ObjectMapper().writeValue(response.getOutputStream(), jwtResponse);
//            	    })
//            	)
@Bean
public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

    http
            .csrf(csrf -> csrf.disable())

            .authorizeHttpRequests(auth -> auth
                    .requestMatchers(PUBLIC_URLS).permitAll()
                    .requestMatchers(HttpMethod.GET).permitAll()
                    .anyRequest().authenticated()
            )

            .oauth2Login(oauth -> oauth
                    .successHandler((request, response, authentication) -> {
                        OAuth2User oauthUser = (OAuth2User) authentication.getPrincipal();
                        OAuth2AuthenticationToken authToken = (OAuth2AuthenticationToken) authentication;

                        String registrationId = authToken.getAuthorizedClientRegistrationId();
                        String email = oauthUser.getAttribute("email");
                        String name = oauthUser.getAttribute("name");

                        String imageUrl = null;
                        if ("google".equalsIgnoreCase(registrationId)) {
                            imageUrl = oauthUser.getAttribute("picture");
                        }

                        // Save or update user
                        User user = userService.saveOAuthUser(name, imageUrl, email);

                        // Generate JWT
                        UserDetails userDetails = userDetailsService.loadUserByUsername(email);
                        String token = jwtTokenHelper.generateToken(userDetails);

                        JwtAuthResponse jwtResponse = new JwtAuthResponse();
                        jwtResponse.setToken(token);
                        jwtResponse.setUser(mapper.map(user, UserDto.class));

                        response.setContentType("application/json");
                        new ObjectMapper().writeValue(response.getOutputStream(), jwtResponse);
                    })
            )

            .exceptionHandling(ex -> ex.authenticationEntryPoint(jwtAuthenticationEntryPoint))

            // 🔥 Use stateless session for JWT (important fix)
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));

    // Add JWT filter BEFORE Username/Password filter
    http.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

    http.authenticationProvider(daoAuthenticationProvider());

    return http.build();
}

//
//
//
//            // 🔐 Google OAuth2 login setup
////            .oauth2Login(oauth -> oauth
////                .successHandler((request, response, authentication) -> {
////                    OAuth2User oauthUser = (OAuth2User) authentication.getPrincipal();
////
////                    // ✅ Extract user details
////                    String email = oauthUser.getAttribute("email");
////                    String name = oauthUser.getAttribute("name");
////
////
////                    String imageName = oauthUser.getAttribute("picture");
////
////
////                    System.out.println("Facebook OAuth2User attributes: ");
////                    oauthUser.getAttributes().forEach((key, value) -> {
////                        System.out.println(key + " = " + value);
////                    });
////
////                 User user=   userService.saveOAuthUser(name, imageName, email);
////                    UserDetails userDetails = userDetailsService.loadUserByUsername( email);
////                    String token = jwtTokenHelper.generateToken(userDetails);
////
////                 // Prepare response
////                    JwtAuthResponse jwtResponse = new JwtAuthResponse();
////                    jwtResponse.setToken(token);
////                    jwtResponse.setUser(this.mapper.map(user, UserDto.class));
////
////
////                    // Send JSON response
////                    response.setContentType("application/json");
////                    new ObjectMapper().writeValue(response.getOutputStream(), jwtResponse);
////
////                })
////            )
//
//            // ⚙️ Handle unauthorized access
//            .exceptionHandling(ex -> ex.authenticationEntryPoint(jwtAuthenticationEntryPoint))
//
//            // 💾 Use session only for Google login redirect flow
//            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED));
//
//        // 🚀 Add JWT filter for protected API routes
//        http.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
//
//        // 🔑 Manual login provider (kept for later)
//        http.authenticationProvider(daoAuthenticationProvider());
//
//        return http.build();
//    }

    
    
    
    
    
    
    
    
    
//    @Bean
//    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
//        http.csrf(csrf -> csrf.disable())
//            .authorizeHttpRequests(auth -> auth
//                    .requestMatchers(PUBLIC_URLS).permitAll()
//                    .requestMatchers(HttpMethod.GET).permitAll()
//                    
//                    .anyRequest().authenticated()
//            )
//            .oauth2Login(Customizer.withDefaults())
//            .exceptionHandling(ex -> ex.authenticationEntryPoint(jwtAuthenticationEntryPoint))
//           .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));
//           // .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED));
//
//        http.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
//        http.authenticationProvider(daoAuthenticationProvider());
//
//        return http.build();
//    }
   

    
    

    
    
//    @Override
//    protected boolean shouldNotFilter(HttpServletRequest request) throws ServletException {
//        return request.getServletPath().startsWith("/ws/");
//    }

    
    @Bean
    public DaoAuthenticationProvider daoAuthenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(customUserDetailService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManagerBean(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public HttpFirewall allowDoubleSlashFirewall() {
        StrictHttpFirewall firewall = new StrictHttpFirewall();
        firewall.setAllowUrlEncodedSlash(true);
        firewall.setAllowSemicolon(true);
        return firewall;
    }

    @Bean
    public FilterRegistrationBean<CorsFilter> corsFilter() {
        CorsConfiguration cors = new CorsConfiguration();
        cors.setAllowCredentials(true);
        cors.addAllowedOriginPattern("*");
        cors.setAllowedHeaders(Arrays.asList("Authorization", "Content-Type", "Accept"));
        cors.setAllowedMethods(Arrays.asList("POST", "GET", "PUT", "DELETE", "OPTIONS"));
        cors.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", cors);

        FilterRegistrationBean<CorsFilter> bean = new FilterRegistrationBean<>(new CorsFilter(source));
        bean.setOrder(-110);
        return bean;
    }


}
//@Bean
//public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
//    http
//        // 🔒 Disable CSRF for REST APIs
//        .csrf(csrf -> csrf.disable())
//
//        // 🌐 URL authorization rules
//        .authorizeHttpRequests(auth -> auth
//            .requestMatchers(PUBLIC_URLS).permitAll()
//            .requestMatchers(HttpMethod.GET).permitAll()
//            .anyRequest().authenticated()
//        )
//
//        // 🔐 Google OAuth2 login setup
//        .oauth2Login(oauth -> oauth
//            .successHandler((request, response, authentication) -> {
//                OAuth2User oauthUser = (OAuth2User) authentication.getPrincipal();
//
//                // ✅ Extract user details
//                String email = oauthUser.getAttribute("email");
//                String name = oauthUser.getAttribute("name");
//                String imageName = oauthUser.getAttribute("picture");
//
//                User user = userRepo.findByEmail(email).orElse(null);
//
//                if (user == null) {
//                    user = new User();
//                    user.setEmail(email);
//                    user.setName(name);
//                    user.setImageName(imageName);
//
//                    Role role = this.roleRepo.findById(AppConstants.NORMAL_USER)
//                        .orElseThrow(() -> new RuntimeException("Role not found with id: " + AppConstants.NORMAL_USER));
//
//                    user.setRoles(new HashSet<>());
//                    user.getRoles().add(role);
//
//                    userRepo.save(user);
//                }
//
//                // 💾 Save user (new or updated)
//               // userRepo.save(user);
//                
//                
//                UserDetails userDetails = customUserDetailService.loadUserByUsername(email);
//                String token = jwtTokenHelper.generateToken(userDetails);
//                
//                
//                // ✅ Build JSON response (same as /login)
//                JwtAuthResponse jwtResponse = new JwtAuthResponse();
//                jwtResponse.setToken(token);
//                jwtResponse.setUser(new ModelMapper().map(user, UserDto.class));
//
//                // ✅ Write JSON to HTTP response
//                response.setContentType("application/json");
//                new ObjectMapper().writeValue(response.getOutputStream(), jwtResponse);
//                
//                // 🧠 Just print for now (testing phase)
////                System.out.println("=== GOOGLE LOGIN SUCCESS ===");
////                System.out.println("Name: " + name);
////                System.out.println("Email: " + email);
////                System.out.println("Picture: " + imageName);
////                System.out.println("=============================");
//
//                // ❌ Skip DB saving for now
//                // userService.registerOrUpdateGoogleUser(email, name, picture);
//
//                // 🧩 Generate a dummy or real JWT (optional)
//               // String jwt = jwtTokenHelper.generateToken(email);
//
//                // ✅ Redirect back to your frontend with token
//               // response.sendRedirect("http://localhost:3000/auth/success?token=" + jwt);
//            })
//        )
//
//        // ⚙️ Handle unauthorized access
//        .exceptionHandling(ex -> ex.authenticationEntryPoint(jwtAuthenticationEntryPoint))
//
//        // 💾 Use session only for Google login redirect flow
//        .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED));
//
//    // 🚀 Add JWT filter for protected API routes
//    http.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
//
//    // 🔑 Manual login provider (kept for later)
//    http.authenticationProvider(daoAuthenticationProvider());
//
//    return http.build();
//}
