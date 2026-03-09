package com.ecommerce.project.controller;

import com.ecommerce.project.enums.AppRole;
import com.ecommerce.project.model.Role;
import com.ecommerce.project.model.Users;
import com.ecommerce.project.repository.RoleRepository;
import com.ecommerce.project.repository.UserRepository;
import com.ecommerce.project.security.jwt.JwtUtils;
import com.ecommerce.project.security.jwt.services.Imp.UserDetailsImp;
import com.ecommerce.project.security.request.LoginRequest;
import com.ecommerce.project.security.request.SignupRequest;
import com.ecommerce.project.security.response.MessageResponse;
import com.ecommerce.project.security.response.UserInfoResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/public")
@RequiredArgsConstructor
public class AuthController {

    @Autowired
    private final RoleRepository roleRepository;

    @Autowired
    private final PasswordEncoder passwordEncoder;

    @Autowired
    private final UserRepository userRepository;

    @Autowired
    private final UserDetailsImp userDetails;

    @Autowired
    private final JwtUtils jwtUtils;

    @Autowired
    private final AuthenticationManager authenticationManager;

    @PostMapping("/signup")
    public ResponseEntity<?> registerUser(@RequestBody SignupRequest signupRequest){

        if(userRepository.existsByUserName(signupRequest.getUsername())){

            return ResponseEntity.badRequest().body(new MessageResponse("Error : Username is already taken!!!"));
        }
        if(userRepository.existsByEmail(signupRequest.getEmail())){

            return ResponseEntity.badRequest().body(new MessageResponse("Error : Email is already taken!!!"));
        }

        Users user = new Users(
                signupRequest.getUsername(),
                signupRequest.getEmail(),
                passwordEncoder.encode(signupRequest.getPassword())
        );

        Set<String> strRole = signupRequest.getRole();
        Set<Role> role = new HashSet<>();

        if(strRole == null){

            Role roles = roleRepository.findByRoleName(AppRole.ROLE_USER)
                    .orElseThrow(() -> new RuntimeException("Error: Role not found!!!"));
            role.add(roles);
        }
        else{

            strRole.forEach(roles -> {

                switch (roles) {

                    case "admin":
                        Role adminRole = roleRepository.findByRoleName(AppRole.ROLE_ADMIN)
                                .orElseThrow(() -> new RuntimeException("Error : Role not found!!!"));
                        role.add(adminRole);
                        break;

                    case "seller":
                        Role sellerRole = roleRepository.findByRoleName(AppRole.ROLE_SELLER)
                                .orElseThrow(() -> new RuntimeException("Error : Role not found!!!"));
                        role.add(sellerRole);
                        break;

                    default:
                        Role userRole = roleRepository.findByRoleName(AppRole.ROLE_USER)
                                .orElseThrow(() -> new RuntimeException("Error : Role not found!!!"));
                        role.add(userRole);
                        break;
                }
            });
        }
        user.setRoles(role);
        Users registeredUser = userRepository.save(user);
        return ResponseEntity.ok("User has been registered successfully!!!");
    }

    @PostMapping("/login")
    public ResponseEntity<?> signin(@RequestBody LoginRequest loginRequest){

        Authentication authentication;
        try{
            authentication = authenticationManager.authenticate(

                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getUserName(),
                            loginRequest.getPassword())
            );
        }
        catch (AuthenticationException e){
            Map<String, Object> map = new HashMap<>();
            map.put("message:","Unauthorized");
            map.put("status:", HttpStatus.UNAUTHORIZED.value());
            map.put("error:","Bad credential");
            return new ResponseEntity<Object>(map,HttpStatus.UNAUTHORIZED);
        }

        UserDetailsImp user = (UserDetailsImp) authentication.getPrincipal();
        ResponseCookie jwtCookie = jwtUtils.generateJwtCookie(user);

        List<String> role = user.getAuthorities().stream()
                .map(authority -> authority.getAuthority())
                .toList();

        UserInfoResponse response = new UserInfoResponse(user.getId(), user.getUsername(),
                jwtCookie.toString(),role);

        return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE,
                jwtCookie.toString())
                .body(response);
    }

    @GetMapping("/username")
    public ResponseEntity<String> getUserName(Authentication authentication){

        if(authentication != null){

            return new ResponseEntity<>(authentication.getName(),HttpStatus.OK);
        }
        else{

            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("NULL");
        }
    }

    @GetMapping("/user")
    public ResponseEntity<?> getUserDetails(Authentication authentication) {

        UserDetailsImp userDetails = (UserDetailsImp) authentication.getPrincipal();

        if(userDetails != null){

            return ResponseEntity.status(HttpStatus.OK).body(userDetails);
        }
        else{
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User details not found!!!");
        }
    }

    @PostMapping("/signout")
    public ResponseEntity<?> signout(){

        ResponseCookie cookie = jwtUtils.generateCleanJwtCookie();
        return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE,
                        cookie.toString())
                .body(new MessageResponse("You've been signed out!!!"));
    }
}