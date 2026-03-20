package cvbuilder.util;

import cvbuilder.model.CVData;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Validate dữ liệu CV trước khi generate/export.
 */
public class Validator {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[\\w._%+\\-]+@[\\w.\\-]+\\.[a-zA-Z]{2,}$");
    private static final Pattern PHONE_PATTERN =
            Pattern.compile("^[0-9+\\-().\\s]{7,20}$");

    public record ValidationResult(boolean valid, List<String> errors) {}

    public static ValidationResult validate(CVData cv) {
        List<String> errors = new ArrayList<>();

        if (cv.getFullName() == null || cv.getFullName().isBlank())
            errors.add("Họ và tên không được để trống.");

        if (cv.getEmail() != null && !cv.getEmail().isBlank()) {
            if (!EMAIL_PATTERN.matcher(cv.getEmail().trim()).matches())
                errors.add("Email không đúng định dạng (vd: ten@gmail.com).");
        }

        if (cv.getPhone() != null && !cv.getPhone().isBlank()) {
            if (!PHONE_PATTERN.matcher(cv.getPhone().trim()).matches())
                errors.add("Số điện thoại không hợp lệ.");
        }

        return new ValidationResult(errors.isEmpty(), errors);
    }
}
