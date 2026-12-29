/**
 * Interface du Service BI
 */

package cd.elshaddai.sysgs.dashboard.services;

import cd.elshaddai.sysgs.dashboard.dtos.responses.DashboardKpiResponse;

import java.util.Map;

public interface DashboardService {
    /**
     * Récupère les indicateurs clés de performance (KPIs) du tableau de bord décisionnel.
     */
    //Map<String, Object> getDashboardKpis();
    DashboardKpiResponse getDashboardKpis();

    /**
     * Rafraîchit la vue matérialisée des KPIs BI.
     */
    void refreshMaterializedView();
}