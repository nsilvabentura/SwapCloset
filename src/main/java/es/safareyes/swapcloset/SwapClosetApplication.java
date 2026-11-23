package es.safareyes.swapcloset;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class SwapClosetApplication {
    public static void main(String[] args) {
        SpringApplication.run(SwapClosetApplication.class, args);
    }
}