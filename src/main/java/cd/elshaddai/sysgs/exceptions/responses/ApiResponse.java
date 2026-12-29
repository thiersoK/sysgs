package cd.elshaddai.sysgs.exceptions.responses;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {
    private T data;
    private String message;
    private Integer status;
    private String code;
    private Object errors;
    private String path;

    @Builder.Default
    private LocalDateTime timestamp = LocalDateTime.now();

    /**
     * Factory pour une réponse de succès.
     */
    public static <T> ApiResponse<T> success(T data, String message) {
        return ApiResponse.<T>builder()
                .data(data)
                .message(message)
                .build();
    }

    /**
     * Factory pour une réponse d'erreur standard.
     */
    public static <T> ApiResponse<T> error(int status, String code, String message, Object errors) {
        return ApiResponse.<T>builder()
                .status(status)
                .code(code)
                .message(message)
                .errors(errors)
                .build();
    }

    /**
     * Factory pour une réponse d'erreur incluant le chemin de la requête (path).
     */
    public static <T> ApiResponse<T> error(int status, String code, String message, Object errors, String path) {
        return ApiResponse.<T>builder()
                .status(status)
                .code(code)
                .message(message)
                .errors(errors)
                .path(path)
                .build();
    }
}