package backend.exception;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.Map;

/**
 * Standardized error response format for all API errors
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ErrorResponse {
    
    private String status;
    private String errorCode;
    private String message;
    private String path;
    private Instant timestamp;
    private Map<String, String> validationErrors;
    private String traceId;
    
    public ErrorResponse(String status, String errorCode, String message, String path) {
        this.status = status;
        this.errorCode = errorCode;
        this.message = message;
        this.path = path;
        this.timestamp = Instant.now();
    }
    
    public ErrorResponse(String status, String errorCode, String message, String path, 
                        Map<String, String> validationErrors) {
        this(status, errorCode, message, path);
        this.validationErrors = validationErrors;
    }
    
    // Builder pattern for easier construction
    public static ErrorResponseBuilder builder() {
        return new ErrorResponseBuilder();
    }
    
    public static class ErrorResponseBuilder {
        private String status;
        private String errorCode;
        private String message;
        private String path;
        private Map<String, String> validationErrors;
        private String traceId;
        
        public ErrorResponseBuilder status(String status) {
            this.status = status;
            return this;
        }
        
        public ErrorResponseBuilder errorCode(String errorCode) {
            this.errorCode = errorCode;
            return this;
        }
        
        public ErrorResponseBuilder message(String message) {
            this.message = message;
            return this;
        }
        
        public ErrorResponseBuilder path(String path) {
            this.path = path;
            return this;
        }
        
        public ErrorResponseBuilder validationErrors(Map<String, String> validationErrors) {
            this.validationErrors = validationErrors;
            return this;
        }
        
        public ErrorResponseBuilder traceId(String traceId) {
            this.traceId = traceId;
            return this;
        }
        
        public ErrorResponse build() {
            ErrorResponse response = new ErrorResponse();
            response.status = this.status;
            response.errorCode = this.errorCode;
            response.message = this.message;
            response.path = this.path;
            response.timestamp = Instant.now();
            response.validationErrors = this.validationErrors;
            response.traceId = this.traceId;
            return response;
        }
    }
}
