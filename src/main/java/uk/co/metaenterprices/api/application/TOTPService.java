package uk.co.metaenterprices.api.application;

import org.jboss.aerogear.security.otp.Totp;
import org.springframework.stereotype.Service;
import uk.co.metaenterprices.api.domain.User;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;

@Service
public class TOTPService {

    public Boolean validate(User user, String verificationCode) {

        Totp totp = new Totp(user.getSecret());
        if (!isValidLong(verificationCode) || !totp.verify(verificationCode)) {
            // throw new Exception("Invalid verfication code");
            return false;
        }

        return true;
    }


    public String generateQRUrl(User user)  {
        String APP_NAME = "META-ERP";
        try {
            return URLEncoder.encode(String.format(
                            "otpauth://totp/%s:%s?secret=%s&issuer=%s",
                            APP_NAME, user.getUsername(), user.getSecret(), APP_NAME),
                    "UTF-8");

        } catch (UnsupportedEncodingException e) {
            // TODO add log here!
            System.out.println(e.getMessage());
//            throw new RuntimeException(e);
        }
        return "";
    }

    private boolean isValidLong(String code) {
        try {
            Long.parseLong(code);
        } catch (NumberFormatException e) {
            return false;
        }
        return true;
    }
}
