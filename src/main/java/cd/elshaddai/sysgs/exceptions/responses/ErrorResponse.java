package cd.elshaddai.sysgs.exceptions.responses;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL) //Pour ignorer les paramètres nuls dans la réponse JSON
public class ErrorResponse {
    private int status;
    private String code;
    private String message;
    //private List<String> errors;
    @Builder.Default
    private LocalDateTime timestamp = LocalDateTime.now();
    private String path;
    private  List<ValidationError> validationErrors;

    //sous-classe
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ValidationError {
        private String field;
        private String code;
        private String message;
    }
}
