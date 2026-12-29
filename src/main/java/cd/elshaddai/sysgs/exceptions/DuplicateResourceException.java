package cd.elshaddai.sysgs.exceptions;

//import jakarta.validation.constraints.NotBlank;
////import jakarta.validation.constraints.Pattern;
////import jakarta.validation.constraints.Size;
////
////public class DuplicateResourceException extends Throwable {
////    public DuplicateResourceException(@NotBlank(message = "Le nom d'utilisateur est obligatoire.") @Size(min = 3, max = 50, message = "Le nom d'utilisateur doit contenir entre 3 et 50 caractères.") @Pattern(regexp = "^[a-zA-Z0-0._-]+$", message = "Le nom d'utilisateur ne peut contenir que des lettres, chiffres, points, tirets et underscores.") String s) {
////    }
////}


/**
 * Exception levée lorsqu'une ressource existe déjà
 * et qu'une nouvelle création avec les mêmes critères
 * n'est pas autorisée.
 */
public class DuplicateResourceException extends BusinessException {

    public DuplicateResourceException(String message) {
        super(message);
    }

}