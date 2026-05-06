package uk.co.metaenterprices.api.application;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityManager;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.transaction.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import uk.co.metaenterprices.api.domain.User;
import uk.co.metaenterprices.api.domain.dto.UserUpdateDto;
import uk.co.metaenterprices.api.domain.enumarated.ModuleEnum;
import uk.co.metaenterprices.api.domain.repository.UserRepository;
import uk.co.metaenterprices.api.infra.exception.PasswordNotMatchException;
import uk.co.metaenterprices.api.infra.log.LogActionEnum;
import uk.co.metaenterprices.api.infra.log.LogService;
import uk.co.metaenterprices.api.infra.security.token.TokenService;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;
    private final LogService logService;
    private final JsonComparatorService jsonComparatorService;
    private final EntityManager em;


    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder, TokenService tokenService, LogService logService, JsonComparatorService jsonComparatorService, EntityManager em) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
        this.logService = logService;
        this.jsonComparatorService = jsonComparatorService;
        this.em = em;
    }


    public String setPassword(String password, String passwordConfirmation) {
        if (!password.equals(passwordConfirmation)) {
            throw new PasswordNotMatchException("The given passwords didn`t match");

        }
        return passwordEncoder.encode(password);
    }

    public User findUserByToken(HttpServletRequest request) {

        var tokenJWT = tokenService.retrieveToken(request);
        var subject = tokenService.getSubject(tokenJWT);

        return userRepository.findUserByUsername(subject);
    }

    @Transactional
    public void update(User user, UserUpdateDto userUpdateDto, HttpServletRequest request) throws JsonProcessingException {

        User userLog = findUserByToken(request);

        ObjectMapper mapper = new ObjectMapper();
        UserUpdateDto oldUserUpdateDto = new UserUpdateDto(user);
        String oldJson = mapper.writeValueAsString(oldUserUpdateDto);
        String newJson = mapper.writeValueAsString(userUpdateDto);

        logService.register(ModuleEnum.USERS, userLog.getId(), userLog.getId(), LogActionEnum.UPDATED,
                jsonComparatorService.compare(oldJson, newJson, ModuleEnum.USERS.toString()).toString());

        user.setPermissions(userUpdateDto.permissions());

        String password = userUpdateDto.password();
        String passwordMatch = userUpdateDto.passwordConfirmation();
        user.updateInfo(userUpdateDto);
        em.merge(user);
        if (password != null && !password.isEmpty()) {
            if (passwordMatch != null && !passwordMatch.isEmpty()) {
                user.setPassword(setPassword(password, passwordMatch));
            }
        }

    }

}
