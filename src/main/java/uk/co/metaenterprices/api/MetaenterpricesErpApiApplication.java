package uk.co.metaenterprices.api;

import jakarta.annotation.Resource;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.scheduling.annotation.EnableAsync;
import uk.co.metaenterprices.api.application.FilesStorageServiceImpl;

@EnableCaching
@EnableAsync
@SpringBootApplication
public class MetaenterpricesErpApiApplication implements CommandLineRunner {

    @Resource
    FilesStorageServiceImpl storageService;
    
    public static void main(String[] args) {
        SpringApplication.run(MetaenterpricesErpApiApplication.class, args);
    }

    @Override
    public void run(String... arg) {
//    storageService.deleteAll();
        storageService.init();
    }

}
