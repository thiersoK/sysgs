package cd.elshaddai.sysgs.souscription.service;

import cd.elshaddai.sysgs.souscription.repositories.SouscripteurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Year;

@Service
@RequiredArgsConstructor
public class MatriculeClientGeneratorService {

    private final SouscripteurRepository souscripteurRepository;

    @Transactional
    public synchronized String generateNextMatricule() {
        int currentYear = Year.now().getValue();
        long count = souscripteurRepository.count() + 1;
        return String.format("CLI-%d-%05d", currentYear, count);
    }
}
