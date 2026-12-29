package cd.elshaddai.sysgs.patrimoine.dtos.responses;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ImportReportResponse {
    private int totalRowsProcessed;
    private int sitesCreated;
    private int concessionsCreated;
    private int blocsCreated;
    private int avenuesCreated;
    private int parcellesCreated;
    private int parcellesIgnoredOrError;

    @Builder.Default
    private List<String> errors = new ArrayList<>();
}
