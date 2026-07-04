package org.ups.rpescado;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "org.ups.rpescado")
public class RpescadoServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(RpescadoServiceApplication.class, args);
    }

}
