package com.tribe.onecolive.util;

import com.razorpay.RazorpayException;
import com.tribe.onecolive.model.User;
import com.tribe.onecolive.model.tenant.response.TenantDetails;
import com.tribe.onecolive.repository.UserRepository;
import com.tribe.onecolive.repository.tenant.TenantRepository;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.Calendar;
import java.util.Locale;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.apache.commons.codec.binary.Hex;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public class Utils {
  public static User getCurrentAuthenticatedUser(UserRepository userRepository) {
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

    // Check if authentication is null or if user is anonymous
    if (authentication == null
        || !authentication.isAuthenticated()
        || "anonymousUser".equals(authentication.getName())) {
      throw new RuntimeException("User not authenticated");
    }

    String username =
        authentication.getName(); // Assuming username is used for identifying the user

    return userRepository
        .findByEmail(username)
        .orElseThrow(() -> new RuntimeException("User not found"));
  }

  public static TenantDetails getTenantDetails(
      TenantRepository tenantDetailsRepository, String email, String mobileNumber) {
    return tenantDetailsRepository
        .findByEmail(email)
        .orElseGet(
            () ->
                tenantDetailsRepository
                    .findByMobileNumber(mobileNumber)
                    .orElseThrow(() -> new RuntimeException("Tenant not found")));
  }

  public static boolean verifyPaymentSignature(
      String paymentId, String orderId, String signature, String apiSecret)
      throws RazorpayException {
    String payload = orderId + '|' + paymentId;
    return verifySignature(payload, signature, apiSecret);
  }

  public static boolean verifySignature(String payload, String expectedSignature, String secret)
      throws RazorpayException {
    String actualSignature = getHash(payload, secret);
    return isEqual(actualSignature.getBytes(), expectedSignature.getBytes());
  }

  public static String getHash(String payload, String secret) throws RazorpayException {
    try {
      Mac sha256_HMAC = Mac.getInstance("HmacSHA256");
      SecretKeySpec secret_key = new SecretKeySpec(secret.getBytes("UTF-8"), "HmacSHA256");
      sha256_HMAC.init(secret_key);
      byte[] hash = sha256_HMAC.doFinal(payload.getBytes());
      return new String(Hex.encodeHex(hash));
    } catch (Exception e) {
      throw new RazorpayException(e.getMessage());
    }
  }

  private static boolean isEqual(byte[] a, byte[] b) {
    if (a.length != b.length) {
      return false;
    }
    int result = 0;
    for (int i = 0; i < a.length; i++) {
      result |= a[i] ^ b[i];
    }
    return result == 0;
  }

  public static String getCurrentMonthName() {
    // Get the current month name
    int month = Calendar.getInstance().get(Calendar.MONTH);
    String[] monthNames = {
      "January", "February", "March", "April", "May", "June",
      "July", "August", "September", "October", "November", "December"
    };
    return monthNames[month];
  }

  public static String getPaymentDueDate() {
    LocalDate now = LocalDate.now();
    LocalDate fifth = now.withDayOfMonth(5);
    LocalDate seventh = now.withDayOfMonth(7);

    if (now.isBefore(fifth)) {
      return fifth.toString();
    } else if (now.isBefore(seventh)) {
      return seventh.toString();
    } else {
      return now.plusMonths(1).withDayOfMonth(5).toString();
    }
  }

  public static String getMonthNameFromDateString(String dateStr) {
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    LocalDate date = LocalDate.parse(dateStr, formatter);
    String month = date.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH);
    int year = date.getYear();
    return month + " " + year;
  }

  public static String getCurrentMonthAndYear() {
    LocalDate currentDate = LocalDate.now();
    String month = currentDate.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH);
    int year = currentDate.getYear();
    return month + " " + year;
  }

  public static boolean isWithinRange(String target, String start, String end) {
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH);

    try {
      YearMonth targetDate = YearMonth.parse(target, formatter);
      YearMonth startDate = YearMonth.parse(start, formatter);
      YearMonth endDate = YearMonth.parse(end, formatter);

      return (targetDate.equals(startDate) || targetDate.isAfter(startDate))
          && (targetDate.equals(endDate) || targetDate.isBefore(endDate));
    } catch (Exception e) {
      // You might want to log or throw the exception depending on use case
      System.out.println("Invalid date format: " + e.getMessage());
      return false;
    }
  }

  public static String getCurrentDate() {
    LocalDate currentDate = LocalDate.now();
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    return currentDate.format(formatter);
  }

  /**
   * Detect image content type from magic bytes (file signature). Defaults to image/jpeg if unknown.
   */
  public static String detectImageContentType(byte[] imageData) {
    if (imageData == null || imageData.length < 4) {
      return "image/jpeg";
    }

    // PNG signature: 89 50 4E 47
    if (imageData[0] == (byte) 0x89
        && imageData[1] == 0x50
        && imageData[2] == 0x4E
        && imageData[3] == 0x47) {
      return "image/png";
    }

    // JPEG signature: FF D8 FF
    if (imageData[0] == (byte) 0xFF
        && imageData[1] == (byte) 0xD8
        && imageData[2] == (byte) 0xFF) {
      return "image/jpeg";
    }

    // GIF signature: 47 49 46
    if (imageData[0] == 0x47 && imageData[1] == 0x49 && imageData[2] == 0x46) {
      return "image/gif";
    }

    // WebP signature: 52 49 46 46 .... 57 45 42 50 (RIFF....WEBP)
    if (imageData.length >= 12
        && imageData[0] == 0x52
        && imageData[1] == 0x49
        && imageData[2] == 0x46
        && imageData[3] == 0x46
        && imageData[8] == 0x57
        && imageData[9] == 0x45
        && imageData[10] == 0x42
        && imageData[11] == 0x50) {
      return "image/webp";
    }

    // BMP signature: 42 4D
    if (imageData[0] == 0x42 && imageData[1] == 0x4D) {
      return "image/bmp";
    }

    return "image/jpeg";
  }

  /** Check whether byte array starts with a known image file signature. */
  public static boolean isImageBytes(byte[] imageData) {
    if (imageData == null || imageData.length < 4) {
      return false;
    }
    if (imageData[0] == (byte) 0x89
        && imageData[1] == 0x50
        && imageData[2] == 0x4E
        && imageData[3] == 0x47) {
      return true;
    }
    if (imageData[0] == (byte) 0xFF
        && imageData[1] == (byte) 0xD8
        && imageData[2] == (byte) 0xFF) {
      return true;
    }
    if (imageData[0] == 0x47 && imageData[1] == 0x49 && imageData[2] == 0x46) {
      return true;
    }
    if (imageData.length >= 12
        && imageData[0] == 0x52
        && imageData[1] == 0x49
        && imageData[2] == 0x46
        && imageData[3] == 0x46
        && imageData[8] == 0x57
        && imageData[9] == 0x45
        && imageData[10] == 0x42
        && imageData[11] == 0x50) {
      return true;
    }
    return imageData[0] == 0x42 && imageData[1] == 0x4D;
  }

  public static String getExtensionForContentType(String contentType) {
    if (contentType == null) {
      return "jpg";
    }
    switch (contentType.toLowerCase()) {
      case "image/png":
        return "png";
      case "image/gif":
        return "gif";
      case "image/webp":
        return "webp";
      case "image/bmp":
        return "bmp";
      case "application/pdf":
        return "pdf";
      default:
        return "jpg";
    }
  }
}
