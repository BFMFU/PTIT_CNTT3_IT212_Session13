package com.technova.smarteshop.util;

import java.text.Normalizer;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Utility class sinh URL-friendly slug từ chuỗi văn bản tiếng Việt.
 *
 * <p>Ví dụ: "iPhone 15 Pro Max 256GB" → "iphone-15-pro-max-256gb"
 *
 * @author TechNova Development Team
 */
public final class SlugUtil {

    /** Pattern để loại bỏ các ký tự không phải chữ cái, số hoặc khoảng trắng */
    private static final Pattern NON_LATIN    = Pattern.compile("[^\\w-]");
    private static final Pattern WHITESPACE   = Pattern.compile("[\\s_]+");
    private static final Pattern MULTI_HYPHEN = Pattern.compile("-+");

    private SlugUtil() {
        // Utility class - không cho phép khởi tạo
    }

    /**
     * Sinh slug từ chuỗi input.
     *
     * <p><b>Các bước xử lý:</b>
     * <ol>
     *   <li>Normalize Unicode (NFD) → tách dấu tiếng Việt ra khỏi ký tự</li>
     *   <li>Loại bỏ các combining marks (dấu thanh, dấu phụ)</li>
     *   <li>Chuyển sang lowercase</li>
     *   <li>Thay khoảng trắng bằng dấu gạch ngang</li>
     *   <li>Loại bỏ ký tự đặc biệt</li>
     *   <li>Rút gọn nhiều dấu gạch ngang liên tiếp thành 1</li>
     * </ol>
     *
     * @param input chuỗi gốc (tiếng Việt hoặc tiếng Anh)
     * @return slug URL-friendly
     */
    public static String generateSlug(String input) {
        if (input == null || input.isBlank()) {
            return "";
        }

        // Bước 1-2: Normalize và loại bỏ dấu tiếng Việt
        String normalized = Normalizer.normalize(input, Normalizer.Form.NFD);
        String withoutAccents = normalized.replaceAll("\\p{InCombiningDiacriticalMarks}+", "");

        // Bước 3: Lowercase
        String lowerCase = withoutAccents.toLowerCase(Locale.ROOT);

        // Bước 4: Thay khoảng trắng và underscore bằng dấu gạch ngang
        String hyphenated = WHITESPACE.matcher(lowerCase).replaceAll("-");

        // Bước 5: Loại bỏ ký tự không phải chữ cái, số, gạch ngang
        String cleaned = NON_LATIN.matcher(hyphenated).replaceAll("");

        // Bước 6: Rút gọn nhiều dấu gạch ngang liên tiếp
        String result = MULTI_HYPHEN.matcher(cleaned).replaceAll("-");

        // Trim dấu gạch ngang ở đầu và cuối
        return result.replaceAll("^-+|-+$", "");
    }
}
