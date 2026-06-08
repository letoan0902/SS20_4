package org.example.ss20_4;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class Ss204Application {

    public static void main(String... args) {
        SpringApplication.run(Ss204Application.class, args);
    }

}
