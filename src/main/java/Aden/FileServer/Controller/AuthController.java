package Aden.FileServer.Controller;

import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import Aden.FileServer.DTO.SignInRequestDTO;
import Aden.FileServer.DTO.SignUpRequestDTO;
import Aden.FileServer.Entities.User;
import Aden.FileServer.Repository.UserRepository;
import Aden.FileServer.Service.AuthService;
import Aden.FileServer.Service.UserDetailsServiceImpl;
import Aden.FileServer.Utils.JwtUtil;

import org.springframework.security.core.Authentication;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AnonymousAuthenticationToken;




@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    @Autowired
    private AuthenticationManager authentication;

    @Autowired
    private HttpServletResponse response;

    @Autowired
    private UserDetailsServiceImpl userDetailsService;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserRepository userRepository;

    //receive JSON data from DTO call signup from auth service
    @PostMapping("/signup")
    public ResponseEntity<User> signUpRequest(@RequestBody SignUpRequestDTO signUpRequestDto){
        User user = authService.signUp(signUpRequestDto);

        if (user!= null) {
        return ResponseEntity.ok(user); 
        } 
        else {
            return ResponseEntity.status(401).build();
        }
    }

    @PostMapping("/signin")
    public ResponseEntity<User> signInRequest(@RequestBody SignInRequestDTO signInRequestDto){
        //uses spring security's AuthenticationManager to check the email and password 
        try {
            authentication.authenticate(new UsernamePasswordAuthenticationToken(signInRequestDto.getEmail(), signInRequestDto.getPassword()));
            System.out.println("Authentication success");
        } catch (AuthenticationException e) {
            System.out.println("Authentication failed: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        //gets user info and generates JWT using JwtUtil
        UserDetails userDetails = userDetailsService.loadUserByUsername(signInRequestDto.getEmail());

        String token = jwtUtil.generateToken(userDetails);

        //add JWT as a cookie to HTTP response
        Cookie jwtCookie = new Cookie("jwt", token);
        
        jwtCookie.setHttpOnly(true);
        jwtCookie.setSecure(false);
        jwtCookie.setMaxAge(60 * 60 * 24);
        jwtCookie.setPath("/");
        response.addCookie(jwtCookie);

        //returns the full user from authService.signIn
        Optional<User> userOpt = authService.signIn(signInRequestDto);
        
        if (userOpt.isPresent()) {
            return ResponseEntity.ok(userOpt.get());
        } else {
            return ResponseEntity.status(401).build();
        }  
    }

    @GetMapping("/me")
        public ResponseEntity<?> getCurrentUser(Authentication authentication) {
        String email = authentication.getName();
        User user = userRepository.findByUserInfoEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return ResponseEntity.ok(user);
}

@GetMapping("/checkAuth")
public ResponseEntity<Boolean> checkAuth() {

    Authentication authentication =
            SecurityContextHolder.getContext().getAuthentication();

    boolean isAuthenticated =
            authentication != null
            && authentication.isAuthenticated()
            && !(authentication instanceof AnonymousAuthenticationToken);

    return ResponseEntity.ok(isAuthenticated);
}

@PostMapping("/googleLogin")
public ResponseEntity<User> googleLogin(@RequestParam("token") String token, HttpServletResponse response) {

    Optional<User> userOpt = authService.googleSignIn(token);

    if(userOpt.isEmpty()){
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
    }

    String email = userOpt.get().getUserInfo().getEmail();
    UserDetails userDetails = userDetailsService.loadUserByUsername(email);
    String jwt = jwtUtil.generateToken(userDetails);

    Cookie jwtCookie = new Cookie("jwt", jwt);
    jwtCookie.setHttpOnly(true);
    jwtCookie.setSecure(false);
    jwtCookie.setMaxAge(60 * 60 * 24);
    jwtCookie.setPath("/");
    response.addCookie(jwtCookie);

    return ResponseEntity.ok(userOpt.get());
}

@PostMapping("/logout")
public ResponseEntity<Void> logout() {

    Cookie jwtCookie = new Cookie("jwt", null);
    jwtCookie.setHttpOnly(true);
    jwtCookie.setSecure(false);
    jwtCookie.setMaxAge(0); 
    jwtCookie.setPath("/");

    response.addCookie(jwtCookie);

    SecurityContextHolder.clearContext();

    return ResponseEntity.ok().build();
}

}