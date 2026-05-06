package uk.co.metaenterprices.api.infra.security.token;

import uk.co.metaenterprices.api.domain.dto.UserLoginDetailDto;

public record DataTokenJWT(String access_token, UserLoginDetailDto user) {

}
