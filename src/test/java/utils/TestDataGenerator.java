package utils;

import java.text.SimpleDateFormat;
import java.util.Date;

public class TestDataGenerator {

    public static String generateUniqueEmail() {
        // Create timestamp for unique email
        String timeStamp = new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());
        return "kartik" + timeStamp + "@gmail.com";
    }

    public static String getCurrentTimestamp() {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
    }
}