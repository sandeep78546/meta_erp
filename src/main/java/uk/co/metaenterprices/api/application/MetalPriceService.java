package uk.co.metaenterprices.api.application;

import kong.unirest.core.Unirest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class MetalPriceService {

    @Value("${metalprice.api.key}")
    private String key;

    public String metalPrice() {
        return Unirest.get("https://api.metalpriceapi.com/v1/latest?api_key=" + key + "&base=GBP&currencies=XPD,XAU,XAG")
                .asString()
                .getBody();
    }

}
