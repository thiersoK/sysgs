package cd.elshaddai.sysgs.finance.repositories;


import cd.elshaddai.sysgs.finance.entities.PaymentAllocation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface PaymentAllocationRepository extends JpaRepository<PaymentAllocation, UUID> {
    List<PaymentAllocation> findByPaiementId(UUID paiementId);
    List<PaymentAllocation> findByInstallmentId(UUID installmentId);
    void deleteByPaiementId(UUID paiementId);
}
