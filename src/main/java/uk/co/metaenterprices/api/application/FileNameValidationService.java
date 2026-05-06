package uk.co.metaenterprices.api.application;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import uk.co.metaenterprices.api.domain.Contract;
import uk.co.metaenterprices.api.domain.repository.CompanyRepository;

/**
 * Service for validating the integrity of generated file names. Prevents problems such as order
 * code duplication and multiple different codes.
 */
@Service
public class FileNameValidationService {

    private static final Logger log = LoggerFactory.getLogger(FileNameValidationService.class);

    private final CompanyRepository companyRepository;

    // OLD CODE (commented):
    // Regex to detect MECOM order codes
    // private static final Pattern ORDER_CODE_PATTERN = Pattern.compile("MECOM\\d{2}-\\d+");
    //
    // Regex to detect other company codes
    // private static final Pattern COMPANY_CODE_PATTERN =
    // Pattern.compile("(MEINCOM|MZRES|MZSARES|MZTRRES)\\d{2}-\\d+");
    //
    // PROBLEM: These patterns are hardcoded and not scalable.
    // When new companies are added, the regex needs to be manually updated.
    // This creates maintenance overhead and potential for errors.

    public FileNameValidationService(CompanyRepository companyRepository) {
        this.companyRepository = companyRepository;
    }

    /**
     * Dynamically builds regex pattern for order codes based on active company codes from database.
     * This makes the validation scalable and maintainable.
     * 
     * @return Pattern that matches any valid order code format
     */
    private Pattern buildOrderCodePattern() {
        try {
            // Get all active company codes from database
            List<String> companyCodes = companyRepository.findAll().stream()
                    .filter(company -> company.isActive()).map(company -> company.getCode())
                    .filter(code -> code != null && !code.trim().isEmpty()).map(String::toUpperCase)
                    .toList();

            if (companyCodes.isEmpty()) {
                log.warn("No active company codes found in database, using fallback pattern");
                // Fallback pattern if no companies found
                return Pattern.compile("\\w+\\d{2}-\\d+");
            }

            // Build dynamic regex pattern: (CODE1|CODE2|CODE3)\d{2}-\d+
            String patternString = "(" + String.join("|", companyCodes) + ")\\d{2}-\\d+";
            log.debug("Built dynamic order code pattern: {}", patternString);

            return Pattern.compile(patternString);
        } catch (Exception e) {
            log.error("Error building dynamic order code pattern, using fallback", e);
            // Fallback pattern in case of database issues
            return Pattern.compile("\\w+\\d{2}-\\d+");
        }
    }

    /**
     * Gets information about active companies for debugging and logging purposes.
     * 
     * @return List of active company codes
     */
    public List<String> getActiveCompanyCodes() {
        try {
            return companyRepository.findAll().stream().filter(company -> company.isActive())
                    .map(company -> company.getCode())
                    .filter(code -> code != null && !code.trim().isEmpty()).map(String::toUpperCase)
                    .toList();
        } catch (Exception e) {
            log.error("Error retrieving active company codes", e);
            return new ArrayList<>();
        }
    }

    /**
     * Validates the integrity of the file name before it is saved.
     * 
     * @param fileName File name to be validated
     * @param contract Contract associated with the file
     * @return Validation result
     */
    public ValidationResult validateFileName(String fileName, Contract contract) {
        ValidationResult result = new ValidationResult();

        try {
            // DEBUG: Log the exact fileName being validated
            log.info("DEBUG: Starting validation for fileName: '{}'", fileName);

            // 1. Check if the name is empty
            if (fileName == null || fileName.trim().isEmpty()) {
                result.addError("File name cannot be empty");
                return result;
            }

            // 2. Check for duplication of the main order code
            String expectedOrderCode = contract.getOrderCode();
            if (hasDuplicateOrderCode(fileName, expectedOrderCode)) {
                result.addError("Duplicate order code detected: " + expectedOrderCode);
                result.setSeverity(ValidationSeverity.BLOCKING);
            }

            // 3. Check for multiple different order codes
            if (hasMultipleDifferentOrderCodes(fileName)) {
                result.addError("Multiple different order codes detected in file name");
                result.setSeverity(ValidationSeverity.BLOCKING);
            }

            // 4. Check general name format
            if (!hasValidFileNameFormat(fileName)) {
                result.addError("Invalid file name format");
                // Changed from WARNING to INFO since format issues are less critical
                // than duplication problems
                result.setSeverity(ValidationSeverity.INFO);
            }

            // 5. Check for problematic characters
            if (hasProblematicCharacters(fileName)) {
                result.addError("Problematic characters detected in file name");
                result.setSeverity(ValidationSeverity.WARNING);
            }

        } catch (Exception e) {
            log.error("Error during file name validation: {}", fileName, e);
            result.addError("Internal error during validation: " + e.getMessage());
            result.setSeverity(ValidationSeverity.BLOCKING);
        }

        return result;
    }

    /**
     * Checks if there is duplication of the order code in the file name.
     */
    private boolean hasDuplicateOrderCode(String fileName, String expectedOrderCode) {
        if (expectedOrderCode == null)
            return false;

        log.info("DEBUG: Checking for duplicate order code '{}' in '{}'", expectedOrderCode,
                fileName);

        // Count how many times the order code appears
        int count = 0;
        int lastIndex = -1;

        while ((lastIndex = fileName.indexOf(expectedOrderCode, lastIndex + 1)) != -1) {
            count++;
            log.info("DEBUG: Found order code at position: {}", lastIndex);
        }

        log.info("DEBUG: Order code '{}' appears {} times in '{}'", expectedOrderCode, count,
                fileName);

        // If it appears more than once, there is duplication
        if (count > 1) {
            log.warn("Duplicate order code detected: {} appears {} times in {}", expectedOrderCode,
                    count, fileName);
            return true;
        }

        log.info("DEBUG: No duplication detected for order code '{}'", expectedOrderCode);
        return false;
    }

    /**
     * Checks if there are multiple different order codes in the file name.
     */
    private boolean hasMultipleDifferentOrderCodes(String fileName) {
        log.info("DEBUG: Checking for multiple different order codes in '{}'", fileName);

        Set<String> foundOrderCodes = new HashSet<>();

        // OLD CODE (commented):
        // Find all MECOM order codes
        // Matcher matcher = ORDER_CODE_PATTERN.matcher(fileName);
        // while (matcher.find()) {
        // String foundCode = matcher.group();
        // foundOrderCodes.add(foundCode);
        // log.info("DEBUG: Found MECOM order code: '{}'", foundCode);
        // }
        //
        // Find other company codes
        // Matcher companyMatcher = COMPANY_CODE_PATTERN.matcher(fileName);
        // while (companyMatcher.find()) {
        // String foundCode = companyMatcher.group();
        // foundOrderCodes.add(foundCode);
        // log.info("DEBUG: Found company order code: '{}'", foundCode);
        // }
        //
        // PROBLEM: The old code used hardcoded patterns that needed manual updates
        // when new companies were added. This was not scalable.

        // CORRECTION: Use dynamic pattern built from database
        Pattern orderCodePattern = buildOrderCodePattern();
        Matcher matcher = orderCodePattern.matcher(fileName);

        while (matcher.find()) {
            String foundCode = matcher.group();
            foundOrderCodes.add(foundCode);
            log.info("DEBUG: Found order code: '{}'", foundCode);
        }

        log.info("DEBUG: Total unique order codes found: {} - {}", foundOrderCodes.size(),
                foundOrderCodes);

        // If more than one different code is found, there is a problem
        if (foundOrderCodes.size() > 1) {
            log.warn("Multiple different order codes detected: {} in {}", foundOrderCodes,
                    fileName);
            return true;
        }

        if (foundOrderCodes.size() == 1) {
            log.info("DEBUG: Single order code found: {}", foundOrderCodes.iterator().next());
        } else {
            log.info("DEBUG: No order codes found in file name");
        }

        return false;
    }

    /**
     * Checks if the file name has a valid format.
     */
    private boolean hasValidFileNameFormat(String fileName) {

        log.info("DEBUG: Validating file name format: '{}'", fileName);

        // Check if fileName has extension or not
        String[] parts = fileName.split("\\.");
        log.info("DEBUG: Split parts length: {}, parts: {}", parts.length, Arrays.toString(parts));

        if (parts.length == 1) {
            // No extension - this is the documentName from GeneratedFileService
            String nameWithoutExtension = parts[0];
            log.info("DEBUG: No extension found, validating name: '{}'", nameWithoutExtension);

            // Basic validation for names without extension
            if (nameWithoutExtension.trim().isEmpty()) {
                log.warn("File name cannot be empty: '{}'", fileName);
                return false;
            }

            if (nameWithoutExtension.startsWith("_") || nameWithoutExtension.endsWith("_")) {
                log.warn("File name cannot start or end with underscore: '{}'", fileName);
                return false;
            }

            log.info("DEBUG: File name format validation PASSED (no extension): '{}'", fileName);
            return true;

        } else if (parts.length == 2) {
            // Has extension - validate both name and extension
            String nameWithoutExtension = parts[0];
            String extension = parts[1];
            log.info("DEBUG: Extension found - Name: '{}', Extension: '{}'", nameWithoutExtension,
                    extension);

            if (nameWithoutExtension.trim().isEmpty()) {
                log.warn("File name without extension cannot be empty: '{}'", fileName);
                return false;
            }

            // Check if the extension is valid
            List<String> validExtensions =
                    Arrays.asList("pdf", "xlsx", "docx", "html", "txt", "doc", "xls");
            if (!validExtensions.contains(extension.toLowerCase())) {
                log.warn("Invalid file extension: '{}' in '{}' (valid: {})", extension, fileName,
                        validExtensions);
                return false;
            }

            if (nameWithoutExtension.startsWith("_") || nameWithoutExtension.endsWith("_")) {
                log.warn("File name cannot start or end with underscore: '{}'", fileName);
                return false;
            }

            log.info("DEBUG: File name format validation PASSED (with extension): '{}'", fileName);
            return true;

        } else {
            // Multiple extensions or other format issues
            log.warn(
                    "Invalid file name format - multiple dots or other issues: '{}' (found {} parts)",
                    fileName, parts.length);
            return false;
        }
    }

    /**
     * Checks if there are problematic characters in the file name.
     */
    private boolean hasProblematicCharacters(String fileName) {
        // Check characters that can cause problems
        return fileName.contains("__") || // double underscores
                fileName.contains("  ") || // double spaces
                fileName.endsWith("_") || // ends with underscore
                fileName.startsWith("_"); // starts with underscore
    }

    /**
     * Result of file name validation.
     */
    public static class ValidationResult {
        private List<String> errors = new ArrayList<>();
        private List<String> warnings = new ArrayList<>();
        private ValidationSeverity severity = ValidationSeverity.INFO;
        private boolean isValid = true;

        public void addError(String error) {
            this.errors.add(error);
            this.isValid = false;
        }

        public void addWarning(String warning) {
            this.warnings.add(warning);
        }

        public void setSeverity(ValidationSeverity severity) {
            this.severity = severity;
        }

        public List<String> getErrors() {
            return errors;
        }

        public List<String> getWarnings() {
            return warnings;
        }

        public ValidationSeverity getSeverity() {
            return severity;
        }

        public boolean isValid() {
            return isValid;
        }

        public boolean isBlocking() {
            return severity == ValidationSeverity.BLOCKING;
        }

        public String getSummary() {
            StringBuilder summary = new StringBuilder();
            if (!errors.isEmpty()) {
                summary.append("ERRORS: ").append(String.join("; ", errors));
            }
            if (!warnings.isEmpty()) {
                if (summary.length() > 0)
                    summary.append(" | ");
                summary.append("WARNINGS: ").append(String.join("; ", warnings));
            }
            return summary.toString();
        }
    }

    /**
     * Severity levels for validation problems.
     */
    public enum ValidationSeverity {
        INFO, WARNING, BLOCKING
    }

    /**
     * Validates the integrity of directory names before they are created. Prevents problems such as
     * invalid characters, empty names, and problematic patterns.
     * 
     * @param directoryName Directory name to be validated
     * @param contract Contract associated with the directory
     * @return Validation result
     */
    public ValidationResult validateDirectoryName(String directoryName, Contract contract) {
        ValidationResult result = new ValidationResult();

        try {
            // Normalize early to prevent leading/trailing space issues
            String normalizedDirectoryName = (directoryName == null) ? "" : directoryName.trim();
            log.info("DEBUG: Starting directory validation. original='{}' normalized='{}'", directoryName, normalizedDirectoryName);

            // 1. Check if the name is empty
            if (normalizedDirectoryName.isEmpty()) {
                result.addError("Directory name cannot be empty");
                return result;
            }

            // Optional: warn if normalization changed the input
            if (!normalizedDirectoryName.equals(directoryName)) {
                result.addWarning("Directory name had leading/trailing spaces and was normalized");
            }

            // 2. Check for problematic characters in directory names (using normalized value)
            if (hasProblematicDirectoryCharacters(normalizedDirectoryName)) {
                result.addError("Problematic characters detected in directory name");
                result.setSeverity(ValidationSeverity.BLOCKING);
            }

            // 3. Check for invalid directory patterns
            if (hasInvalidDirectoryPattern(normalizedDirectoryName)) {
                result.addError("Invalid directory name pattern");
                result.setSeverity(ValidationSeverity.BLOCKING);
            }

            // 4. Check for reserved directory names
            if (isReservedDirectoryName(normalizedDirectoryName)) {
                result.addError("Directory name is reserved and cannot be used");
                result.setSeverity(ValidationSeverity.BLOCKING);
            }

            // 5. Check length limits
            if (normalizedDirectoryName.length() > 255) {
                result.addError("Directory name too long (max 255 characters)");
                result.setSeverity(ValidationSeverity.BLOCKING);
            }

        } catch (Exception e) {
            log.error("Error during directory name validation: {}", directoryName, e);
            result.addError("Internal error during directory validation: " + e.getMessage());
            result.setSeverity(ValidationSeverity.BLOCKING);
        }

        return result;
    }

    /**
     * Checks if there are problematic characters for directory names.
     */
    private boolean hasProblematicDirectoryCharacters(String directoryName) {
        // Characters that are problematic for directory names on most file systems
        return directoryName.contains("/") || // forward slash
                directoryName.contains("\\") || // backslash
                directoryName.contains(":") || // colon
                directoryName.contains("*") || // asterisk
                directoryName.contains("?") || // question mark
                directoryName.contains("\"") || // double quote
                directoryName.contains("<") || // less than
                directoryName.contains(">") || // greater than
                directoryName.contains("|") || // pipe
                directoryName.contains("..") || // parent directory reference
                directoryName.startsWith(".") || // hidden directory
                directoryName.endsWith(".") || // ends with dot
                directoryName.endsWith(" ") || // ends with space
                directoryName.startsWith(" "); // starts with space
    }

    /**
     * Checks if the directory name has invalid patterns.
     */
    private boolean hasInvalidDirectoryPattern(String directoryName) {
        // Check for patterns that could cause issues
        return directoryName.equals(".") || // current directory
                directoryName.equals("..") || // parent directory
                directoryName.contains("  ") || // multiple spaces
                directoryName.contains("__") || // multiple underscores
                directoryName.matches(".*\\s{2,}.*"); // multiple consecutive spaces
    }

    /**
     * Checks if the directory name is reserved.
     */
    private boolean isReservedDirectoryName(String directoryName) {
        // List of reserved directory names on Windows and Unix systems
        String[] reservedNames = {"CON", "PRN", "AUX", "NUL", "COM1", "COM2", "COM3", "COM4",
                "COM5", "COM6", "COM7", "COM8", "COM9", "LPT1", "LPT2", "LPT3", "LPT4", "LPT5",
                "LPT6", "LPT7", "LPT8", "LPT9"};

        String upperCaseName = directoryName.toUpperCase();
        for (String reserved : reservedNames) {
            if (upperCaseName.equals(reserved)) {
                return true;
            }
        }
        return false;
    }

    /**
     * TEST METHOD: Validates specific test cases to ensure validation logic works correctly. This
     * method can be called during development/testing to verify validation behavior.
     */
    public void testValidationLogic() {
        log.info("=== TESTING VALIDATION LOGIC ===");

        // Log active company codes for debugging
        List<String> activeCompanyCodes = getActiveCompanyCodes();
        log.info("Active company codes in database: {}", activeCompanyCodes);

        // Test the dynamic pattern building
        Pattern dynamicPattern = buildOrderCodePattern();
        log.info("Dynamic order code pattern: {}", dynamicPattern.pattern());

        // Test case 1: Duplicate order code
        log.info("--- Test Case 1: Duplicate Order Code ---");
        String duplicateFileName = "CONTRACT_MECOM25-331_MECOM25-331";
        Contract testContract = new Contract();
        testContract.setOrderCode("MECOM25-331");

        ValidationResult result1 = validateFileName(duplicateFileName, testContract);
        log.info("Result for '{}': {}", duplicateFileName, result1.getSummary());

        // Test case 2: Multiple different order codes
        log.info("--- Test Case 2: Multiple Different Order Codes ---");
        String multipleCodesFileName = "CONTRACT_MECOM25-331_MECOM25-312";
        ValidationResult result2 = validateFileName(multipleCodesFileName, testContract);
        log.info("Result for '{}': {}", multipleCodesFileName, result2.getSummary());

        // Test case 3: Valid file name
        log.info("--- Test Case 3: Valid File Name ---");
        String validFileName = "CONTRACT_MECOM25-331";
        ValidationResult result3 = validateFileName(validFileName, testContract);
        log.info("Result for '{}': {}", validFileName, result3.getSummary());

        // Test case 4: Template with order code already included
        log.info("--- Test Case 4: Template with Order Code Already Included ---");
        String templateWithCodeFileName = "BC_MECOM25-331";
        ValidationResult result4 = validateFileName(templateWithCodeFileName, testContract);
        log.info("Result for '{}': {}", templateWithCodeFileName, result4.getSummary());

        log.info("=== VALIDATION LOGIC TESTING COMPLETED ===");
    }

    /**
     * TEST METHOD: Validates directory name validation logic with specific test cases. This method
     * can be called during development/testing to verify directory validation behavior.
     */
    public void testDirectoryValidationLogic() {
        log.info("=== TESTING DIRECTORY VALIDATION LOGIC ===");

        // Test case 1: Valid directory name
        log.info("--- Test Case 1: Valid Directory Name ---");
        String validDirectoryName = "MECOM25-331";
        Contract testContract = new Contract();
        testContract.setOrderCode(validDirectoryName);

        ValidationResult result1 = validateDirectoryName(validDirectoryName, testContract);
        log.info("Result for '{}': {}", validDirectoryName, result1.getSummary());

        // Test case 2: Directory name with problematic characters
        log.info("--- Test Case 2: Directory Name with Problematic Characters ---");
        String problematicDirectoryName = "MECOM25-331/";
        ValidationResult result2 = validateDirectoryName(problematicDirectoryName, testContract);
        log.info("Result for '{}': {}", problematicDirectoryName, result2.getSummary());

        // Test case 3: Reserved directory name
        log.info("--- Test Case 3: Reserved Directory Name ---");
        String reservedDirectoryName = "CON";
        ValidationResult result3 = validateDirectoryName(reservedDirectoryName, testContract);
        log.info("Result for '{}': {}", reservedDirectoryName, result3.getSummary());

        // Test case 4: Directory name with spaces
        log.info("--- Test Case 4: Directory Name with Spaces ---");
        String spacedDirectoryName = "MECOM25-331 ";
        ValidationResult result4 = validateDirectoryName(spacedDirectoryName, testContract);
        log.info("Result for '{}': {}", spacedDirectoryName, result4.getSummary());

        // Test case 5: Empty directory name
        log.info("--- Test Case 5: Empty Directory Name ---");
        String emptyDirectoryName = "";
        ValidationResult result5 = validateDirectoryName(emptyDirectoryName, testContract);
        log.info("Result for '{}': {}", emptyDirectoryName, result5.getSummary());

        // Test case 6: Directory name with multiple dots
        log.info("--- Test Case 6: Directory Name with Multiple Dots ---");
        String dottedDirectoryName = "MECOM25-331..";
        ValidationResult result6 = validateDirectoryName(dottedDirectoryName, testContract);
        log.info("Result for '{}': {}", dottedDirectoryName, result6.getSummary());

        log.info("=== DIRECTORY VALIDATION LOGIC TESTING COMPLETED ===");
    }

    /**
     * TEST METHOD: Tests the dynamic company code pattern building with various scenarios. This
     * method demonstrates how the validation adapts to different company codes.
     */
    public void testDynamicCompanyCodePattern() {
        log.info("=== TESTING DYNAMIC COMPANY CODE PATTERN ===");

        // Get current active company codes
        List<String> activeCompanyCodes = getActiveCompanyCodes();
        log.info("Current active company codes: {}", activeCompanyCodes);

        // Build and test the dynamic pattern
        Pattern dynamicPattern = buildOrderCodePattern();
        log.info("Generated dynamic pattern: {}", dynamicPattern.pattern());

        // Test with various order codes
        String[] testOrderCodes = {"MECOM25-331", // Common format
                "MEINCOM25-123", // Another company
                "MZRES25-456", // Another company
                "INVALID25-789", // Invalid company code
                "TEST25-001" // Test company
        };

        for (String orderCode : testOrderCodes) {
            boolean matches = dynamicPattern.matcher(orderCode).matches();
            log.info("Order code '{}' matches pattern: {}", orderCode, matches);
        }

        // Test with file names containing multiple order codes
        String[] testFileNames = {"CONTRACT_MECOM25-331_MECOM25-331", // Duplicate
                "CONTRACT_MECOM25-331_MECOM25-312", // Different numbers, same company
                "CONTRACT_MECOM25-331_MEINCOM25-123", // Different companies
                "BC_MECOM25-331", // Template with order code
                "INVOICE_TEST25-001" // Invalid company
        };

        for (String fileName : testFileNames) {
            ValidationResult result = validateFileName(fileName, new Contract());
            log.info("File name '{}' validation result: {}", fileName, result.getSummary());
        }

        log.info("=== DYNAMIC COMPANY CODE PATTERN TESTING COMPLETED ===");
    }
}

