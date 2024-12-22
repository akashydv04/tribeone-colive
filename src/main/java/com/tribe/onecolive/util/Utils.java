package com.tribe.onecolive.util;

import com.tribe.onecolive.model.tenant.response.TenantDetails;
import java.util.Base64;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.apache.commons.codec.binary.Hex;
import org.json.JSONObject;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import com.razorpay.RazorpayException;
import com.tribe.onecolive.model.User;
import com.tribe.onecolive.repository.UserRepository;
import com.tribe.onecolive.repository.tenant.TenantRepository;

public class Utils {
    public static User getCurrentAuthenticatedUser(UserRepository userRepository) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName(); // Assuming username is used for identifying the user

        return userRepository.findByEmail(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    public static TenantDetails getTenantDetails(TenantRepository tenantDetailsRepository, String email,
        String mobileNumber) {
            return tenantDetailsRepository.findByEmail(email).orElseGet(() -> {
                return tenantDetailsRepository.findByMobileNumber(mobileNumber).orElseThrow(() -> new RuntimeException("Tenant not found"));
            });
    }

    public static boolean verifyPaymentSignature(String paymentId, String orderId, String signature, String apiSecret) throws RazorpayException {
        String payload = orderId + '|' + paymentId;
        return verifySignature(payload, signature, apiSecret);
    }

    public static boolean verifySignature(String payload, String expectedSignature, String secret)
      throws RazorpayException {
        String actualSignature = getHash(payload, secret);
        return isEqual(actualSignature.getBytes(), expectedSignature.getBytes());
    }

    public static String getHash(String payload, String secret) throws RazorpayException {
        Mac sha256_HMAC;
        try {
          sha256_HMAC = Mac.getInstance("HmacSHA256");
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
}
