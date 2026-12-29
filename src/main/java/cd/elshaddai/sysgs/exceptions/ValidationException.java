package cd.elshaddai.sysgs.exceptions;

/**
 * Exception levée lorsqu'une règle de validation métier n'est pas respectée.
 *
 * Exemple :
 * - Un site avec le même nom existe déjà.
 * - Une parcelle possède des données invalides.
 * - Une opération ne respecte pas une règle métier.
 */
public class ValidationException extends RuntimeException {

    public ValidationException(String message) {
        super(message);
    }

    public ValidationException(String message, Throwable cause) {
        super(message, cause);
    }
}
