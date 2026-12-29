package cd.elshaddai.sysgs.patrimoine.dtos.requests;


import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PatrimoineImportRequest {

    @NotNull(message = "Le fichier d'importation Excel est obligatoire")
    private MultipartFile file;
}
