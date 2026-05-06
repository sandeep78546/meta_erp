package uk.co.metaenterprices.api.presentation.rest;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.*;
import uk.co.metaenterprices.api.domain.User;
import uk.co.metaenterprices.api.domain.dto.UserLoginDetailDto;
import uk.co.metaenterprices.api.domain.repository.UserRepository;
import uk.co.metaenterprices.api.infra.security.AuthenticationData;
import uk.co.metaenterprices.api.infra.security.token.DataTokenJWT;
import uk.co.metaenterprices.api.infra.security.token.TokenService;

@RestController
@RequestMapping("/login")
public class AuthenticationController {

    private final AuthenticationManager authenticationManager;

    private final TokenService tokenService;

    final
    UserRepository userRepository;

    public AuthenticationController(AuthenticationManager authenticationManager, TokenService tokenService, UserRepository userRepository) {
        this.authenticationManager = authenticationManager;
        this.tokenService = tokenService;
        this.userRepository = userRepository;
    }


    @PostMapping
    public ResponseEntity doLogin(@RequestBody @Valid AuthenticationData data) {
        try {
            var authenticationToken = new UsernamePasswordAuthenticationToken(data.username(), data.password());
            var authentication = authenticationManager.authenticate(authenticationToken);
            var user = (User) authentication.getPrincipal();
            if (!user.getActive()) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body("User is inactive.");
            }
            var tokenJWT = tokenService.generateToken(user);
            return ResponseEntity.ok(new DataTokenJWT(tokenJWT, new UserLoginDetailDto(user)));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Authentication failed.");
        }
    }

    @GetMapping
    public ResponseEntity validate(@RequestHeader("Authorization") String token) {
        if (!token.startsWith("Bearer ")) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid token format.");
        }
        var oldToken = token.substring(7); // Skip "Bearer "
        try {
            var subject = tokenService.getSubject(oldToken);
            var user = userRepository.findUserByUsername(subject);
            if (user == null || !user.getActive()) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body("User is inactive or not found.");
            }
            var newTokenJWT = tokenService.generateToken(user);
            return ResponseEntity.ok(new DataTokenJWT(newTokenJWT, new UserLoginDetailDto(user)));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Token validation failed.");
        }
    }


}
