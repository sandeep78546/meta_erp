package uk.co.metaenterprices.api.application;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Path;
import java.util.stream.Stream;

public interface FileStorageService {

    void init();

    void save(String name, MultipartFile file);

    Resource load(String filename);

    void deleteAll();

    void delete(String fileName);

    Stream<Path> loadAll();

    Path loadPath(String fileName);

}
