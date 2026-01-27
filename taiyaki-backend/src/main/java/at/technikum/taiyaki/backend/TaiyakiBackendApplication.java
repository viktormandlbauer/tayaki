package at.technikum.taiyaki.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.CrossOrigin;

@CrossOrigin("*")
@SpringBootApplication
public class TaiyakiBackendApplication {
    public static void main(String[] args) {
        SpringApplication.run(TaiyakiBackendApplication.class, args);
    }
}
