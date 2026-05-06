package uk.co.metaenterprices.api.infra.log;

import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import uk.co.metaenterprices.api.domain.enumarated.ModuleEnum;

import java.time.LocalDateTime;

@Service
public class LogService {


    private final EntityManager em;

    public LogService(EntityManager em) {
        this.em = em;
    }

    @Transactional
    public void register(ModuleEnum module, Long dataId, Long userId, LogActionEnum action, String history) {
        LocalDateTime now = LocalDateTime.now();
        Log log = new Log(module, dataId, now, userId, action, history);
        em.persist(log);
    }

    @Transactional
    public void register(ModuleEnum module, Long dataId, Long userId, LogActionEnum action) {
        LocalDateTime now = LocalDateTime.now();
        Log log = new Log(module, dataId, now, userId, action);
        em.persist(log);
    }
}
