package com.alkemi.arpap.util;

import static com.alkemi.arpap.conf.Constants.ZAPPER_API_KEY;
import static com.alkemi.arpap.conf.Constants.ZAPPER_API_URL;
import java.io.IOException;
import java.net.URL;
import java.net.URLConnection;
import java.util.Base64;
import java.util.Scanner;

public class NetworkingUtil {

    public static String getStringFromUrl(String url) throws IOException {
        URLConnection connection = new URL(url).openConnection();
        if (url.contains(ZAPPER_API_URL)) {
            String userCredentials = ZAPPER_API_KEY + ":";
            String basicAuth = "Basic " + new String(Base64.getEncoder().encode(userCredentials.getBytes()));
            connection.setRequestProperty("Authorization", basicAuth);
            connection.setRequestProperty("accept", "*/*");
        }
        String response = "";
        try ( Scanner scanner = new Scanner(connection.getInputStream());) {
            response = scanner.useDelimiter("\\A").next();
        }
        return response;
    }
}
