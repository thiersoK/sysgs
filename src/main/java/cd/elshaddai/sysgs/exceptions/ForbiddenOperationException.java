package cd.elshaddai.sysgs.exceptions;

import lombok.Getter;

@Getter
public class ForbiddenOperationException extends BusinessException {

    public ForbiddenOperationException(final String message) {
        super(message, "FORBIDDEN_OPERATION");
    }
}