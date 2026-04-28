package com.decathlon.poc.imagesimilatiry;

import com.decathlon.poc.imagesimilatiry.service.ImageIngestionService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class ImagesimilatiryApplication {

    public static void main(String[] args) {
        SpringApplication.run(ImagesimilatiryApplication.class, args);
    }

}
