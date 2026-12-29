//package cd.elshaddai.sysgs.exceptions;
//
//import lombok.Getter;
//
//@Getter
//public class BusinessException extends RuntimeException {
////    private final String code;
////
////    public BusinessException(String message) {
////        super(message);
////        this.code = "BUSINESS_ERROR";
////    }
////
////    public BusinessException(String message, String code) {
////        super(message);
////        this.code = code;
////    }
//
//    private final String message;
//
//    public BusinessException(final String message) {
//        super(message);
//        this.message = message;
//    }
//}
package cd.elshaddai.sysgs.exceptions;

import lombok.Getter;

@Getter
public class BusinessException extends RuntimeException {

    private final String code;
    private final String message;

    public BusinessException(final String message) {
        super(message);
        this.code = "BUSINESS_ERROR";
        this.message = message;
    }

    public BusinessException(final String message, final String code) {
        super(message);
        this.code = code;
        this.message = message;
    }
}