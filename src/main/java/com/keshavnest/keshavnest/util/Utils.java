package com.keshavnest.keshavnest.util;

import com.razorpay.RazorpayException;
import com.keshavnest.keshavnest.model.User;
import com.keshavnest.keshavnest.model.tenant.response.TenantDetails;
import com.keshavnest.keshavnest.repository.UserRepository;
import com.keshavnest.keshavnest.repository.tenant.TenantRepository;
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
}
