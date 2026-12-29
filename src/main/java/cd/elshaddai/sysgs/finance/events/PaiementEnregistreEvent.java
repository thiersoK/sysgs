package cd.elshaddai.sysgs.finance.events;


import cd.elshaddai.sysgs.finance.entities.Paiement;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

import java.util.UUID;

@Getter
public class PaiementEnregistreEvent extends ApplicationEvent {

    private final Paiement paiement;
    private final UUID agentId;

    public PaiementEnregistreEvent(Object source, Paiement paiement, UUID agentId) {
        super(source);
        this.paiement = paiement;
        this.agentId = agentId;
    }
}
