package cd.elshaddai.sysgs.finance.events;


import cd.elshaddai.sysgs.finance.entities.Paiement;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

import java.util.UUID;

@Getter
public class PaiementAnnuleEvent extends ApplicationEvent {

    private final Paiement paiement;
    private final String motifAnnulation;
    private final UUID adminId;

    public PaiementAnnuleEvent(Object source, Paiement paiement, String motifAnnulation, UUID adminId) {
        super(source);
        this.paiement = paiement;
        this.motifAnnulation = motifAnnulation;
        this.adminId = adminId;
    }
}
