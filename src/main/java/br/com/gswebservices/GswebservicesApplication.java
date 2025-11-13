package br.com.gswebservices;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "br.com.gswebservices")
public class GswebservicesApplication {

    public static void main(String[] args) {
        SpringApplication.run(GswebservicesApplication.class, args);
    }

}