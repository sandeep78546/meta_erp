package uk.co.metaenterprices.api.application;

import jakarta.persistence.EntityManager;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import uk.co.metaenterprices.api.domain.repository.ArchiveRepository;

import java.util.Base64;

@Service
public class ArchiveService {

    private final EntityManager entityManager;

    private static final Logger log = LoggerFactory.getLogger(ArchiveService.class);

    private final ArchiveRepository archiveRepository;

    public ArchiveService(
            EntityManager entityManager,
            ArchiveRepository archiveRepository
    ) {
        this.entityManager = entityManager;
        this.archiveRepository = archiveRepository;
    }

    public String removeSrcFromImg(String content){
        byte[] decodedBytes = Base64.getDecoder().decode(content);
        String html = new String(decodedBytes);

        Document doc = Jsoup.parse(html);

        // Find all <img> tags
        Elements imgTags = doc.select("img");

        // Loop through and print src and alt attributes
        for (Element img : imgTags) {
            try{
                img.attr("src", "");
            } catch (Exception ignored){

            }
        }
        return new String(Base64.getEncoder().encode(doc.html().getBytes()));
    }

    public String populateBase64inHtml(String content){
        byte[] decodedBytes = Base64.getDecoder().decode(content);
        String html = new String(decodedBytes);

        Document doc = Jsoup.parse(html);

        // Find all <img> tags
        Elements imgTags = doc.select("img");

        // Loop through and print src and alt attributes
        for (Element img : imgTags) {
            String imgId = img.attr("id");
            try{
                Long archiveId = Long.parseLong(imgId);
                var archive = archiveRepository.getReferenceById(archiveId);
                img.attr("src", "data:image/png;base64," + String.valueOf(archive.getContent()));
            } catch (Exception ignored){

            }
        }

        return new String(Base64.getEncoder().encode(doc.html().getBytes()));
    }
    
}