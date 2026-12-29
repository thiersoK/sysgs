//package cd.elshaddai.sysgs.souscription.dtos.responses;
//
//import cd.elshaddai.sysgs.souscription.dtos.requests.AyantDroitDTO;
//import cd.elshaddai.sysgs.souscription.enums.TypeSouscripteur;
//import lombok.Builder;
//import lombok.Data;
//
//import java.time.LocalDateTime;
//import java.util.List;
//import java.util.UUID;
//
//@Data
//@Builder
//public class SouscripteurResponse {
//    private UUID id;
//    private String matriculeClient;
//    private TypeSouscripteur typeSouscripteur;
//    private String designation;
//    private String telephone;
//    private String email;
//    private String adresse;
//    private List<AyantDroitDTO> ayantsDroit;
//    private LocalDateTime createdAt;
//}
//

package cd.elshaddai.sysgs.souscription.dtos.responses;

import cd.elshaddai.sysgs.souscription.dtos.requests.AyantDroitDTO;
import cd.elshaddai.sysgs.souscription.enums.TypeSouscripteur;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Builder
public class SouscripteurResponse {
    private UUID id;
    private String matriculeClient;
    private TypeSouscripteur typeSouscripteur;
    private String designation;
    private String telephone;
    private String email;
    private String adresse;
    private boolean archived;
    private LocalDateTime archivedAt;
    private String archiveMotif;
    private List<AyantDroitDTO> ayantsDroit;
    private LocalDateTime createdAt;
}