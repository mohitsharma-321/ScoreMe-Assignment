package com.company;

import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Task5 {
    // FIX : Replace e.printStackTrace() with a proper SLF4J logger.
    //       Logger is static and final which is one per class, standard practice.
    private static final Logger logger = LoggerFactory.getLogger(Task5.class);

    public ValidationResult validate(Document doc) {
        try {
            if (doc == null) {
                // FIX : Null document is an EXPECTED validation failure.
                logger.warn("validate() called with null document");
                // FIX : Return a failed ValidationResult instead of null.
                return ValidationResult.failed("Document is null");
            }

            String content = doc.extractContent();
            if (content.isEmpty()) {
                // FIX : Empty content is also an expected validation case.
                logger.warn("Document '{}' has empty content, validation failed", doc.getId());
                // FIX : Return failed result, not null.
                return ValidationResult.failed("Empty content");
            }

            return runValidationRules(content);

        } catch (Exception e) {
            // FIX (Issue 1c): Any exception that reaches here is UNEXPECTED (e.g. extractContent()
            //                  threw an IOException, runValidationRules() has a bug, etc.).
            //                  Log at ERROR level WITH the exception so the stack trace is preserved
            //                  for diagnosis — but only for genuinely unexpected failures.
            logger.error("Unexpected error validating document '{}': {}",
                    doc != null ? doc.getId() : "null", e.getMessage(), e);
            // FIX : Return a failed result rather than null.
            return ValidationResult.failed("Unexpected error: " + e.getMessage());
        }
    }

    public void validateBatch(List<Document> docs) {
        for (Document doc : docs) {
            try {
                ValidationResult r = validate(doc);

                // FIX : `r` could previously be null because validate() returned null
                //                 on exception (Issue 2). With Issue 2 fixed, r is never null.
                //                 We still add a null-guard here as defensive programming.
                if (r != null && r.isValid()) {
                    saveResult(r);
                }

            } catch (Exception e) {
                // FIX : Original catch block was empty
                logger.error("Failed to process document '{}' in batch: {}",
                        doc != null ? doc.getId() : "null", e.getMessage(), e);
            }
        }
    }

    // Written to compile successfully
    private ValidationResult runValidationRules(String content) {
        return ValidationResult.passed();
    }

    private void saveResult(ValidationResult r) {}

    // Minimal ValidationResult with factory methods so validate() never returns null.
    static class ValidationResult {
        private final boolean valid;
        private final String reason;

        private ValidationResult(boolean valid, String reason) {
            this.valid = valid;
            this.reason = reason;
        }

        public boolean isValid() { return valid; }

        public static ValidationResult passed() { return new ValidationResult(true, null); }
        public static ValidationResult failed(String reason) { return new ValidationResult(false, reason); }
    }

    interface Document {
        String extractContent();
        String getId();
    }
}
