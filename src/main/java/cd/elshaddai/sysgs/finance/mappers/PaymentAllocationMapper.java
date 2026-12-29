package cd.elshaddai.sysgs.finance.mappers;

import cd.elshaddai.sysgs.finance.dtos.responses.PaymentAllocationResponse;
import cd.elshaddai.sysgs.finance.entities.PaymentAllocation;
import org.springframework.stereotype.Component;

@Component
public class PaymentAllocationMapper {

    public PaymentAllocationResponse toResponse(PaymentAllocation allocation) {
        if (allocation == null) {
            return null;
        }

        return PaymentAllocationResponse.builder()
                .id(allocation.getId())
                .paiementId(allocation.getPaiement() != null ? allocation.getPaiement().getId() : null)
                .referenceRecu(allocation.getPaiement() != null ? allocation.getPaiement().getReferenceRecu() : null)
                .installmentId(allocation.getInstallment() != null ? allocation.getInstallment().getId() : null)
                .numeroEcheance(allocation.getInstallment() != null ? allocation.getInstallment().getNumeroEcheance() : null)
                .montantAlloue(allocation.getMontantAlloue())
                .dateAllocation(allocation.getDateAllocation())
                .build();
    }
}
