package com.incidentassistant;

import java.util.TimeZone;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class App {
    public static void main(String[] args) {
        // Windows "Asia/Calcutta" deta hai, jise PostgreSQL ki image nahi pehchanti.
        if ("Asia/Calcutta".equals(TimeZone.getDefault().getID())) TimeZone.setDefault(TimeZone.getTimeZone("Asia/Kolkata"));
        // Kuch Windows setups mein AppData ke temp folder mein Java ka andar ka socket nahi banta aur server start nahi hota.
        if (System.getProperty("os.name").startsWith("Windows") && System.getProperty("jdk.net.unixdomain.tmpdir") == null)
            System.setProperty("jdk.net.unixdomain.tmpdir", System.getProperty("user.home"));
        SpringApplication.run(App.class, args);
    }
}
