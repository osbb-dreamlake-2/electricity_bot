package andrii.gontar.deye.dto.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TokenDto {
    private String accessToken;
    private String refreshToken;
    private String expiresIn;
}
