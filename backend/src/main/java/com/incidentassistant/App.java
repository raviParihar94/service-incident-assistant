package com.incidentassistant;

import com.incidentassistant.rules.Rules;
import java.util.TimeZone;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class App {
    public static void main(String[] args) {
        // Windows reports "Asia/Calcutta", which the PostgreSQL image does not know.
        if ("Asia/Calcutta".equals(TimeZone.getDefault().getID()))
            TimeZone.setDefault(TimeZone.getTimeZone("Asia/Kolkata"));
        // On some Windows setups Java cannot create its internal socket in the AppData temp folder, and the server does
        // not start.
        if (System.getProperty("os.name").startsWith("Windows")
                && System.getProperty("jdk.net.unixdomain.tmpdir") == null)
            System.setProperty("jdk.net.unixdomain.tmpdir", System.getProperty("user.home"));
        Rules.get(); // a mistake in rules.yml stops the start here, with a clear message
        SpringApplication.run(App.class, args);
    }
}
