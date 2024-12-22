package com.tribe.onecolive.controller.payment;

import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import com.razorpay.Order;
import com.razorpay.Payment;
import com.tribe.onecolive.exception.PaymentException;
import com.tribe.onecolive.model.payment.PaymentRequest;
import com.tribe.onecolive.model.payment.PaymentSuccessful;
import com.tribe.onecolive.util.Utils;

import java.util.HashMap;
import java.util.Map;

import org.json.JSONException;
import org.json.JSONObject;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
public class RazorpayController {

    private static final String RAZORPAY_KEY = "rzp_test_nH69t8Lcfftlq1";
    private static final String RAZORPAY_SECRET = "p153BRwRiXCEeY8k704lbbuj";

    @PostMapping("/verify")
    public ResponseEntity<PaymentSuccessful> verifyPayment(@RequestBody PaymentRequest paymentRequest) {
        try {
            // Initialize Razorpay client
            RazorpayClient razorpayClient = new RazorpayClient(RAZORPAY_KEY, RAZORPAY_SECRET);

            String paymentId = paymentRequest.getPaymentId();
            String orderId = paymentRequest.getOrderId();
            String signature = paymentRequest.getSignature();

            // Generate signature based on paymentId and orderId
            boolean isValidSign = Utils.verifyPaymentSignature(paymentId, orderId, signature, RAZORPAY_SECRET);

            // Check if generated signature matches the sent signature
            if (!isValidSign) {
                throw new PaymentException("Invalid payment signature!");
            }

            // Fetch the payment from Razorpay using RazorpayClient
            Payment payment = razorpayClient.payments.fetch(paymentId);

            // Check if payment status is successful
            if ("authorized".equals(payment.get("status"))) {
                // Capture the payment
                JSONObject capturePayment = new JSONObject();
                capturePayment.put("amount", payment.get("amount").toString());
                capturePayment.put("currency", "INR");
                Payment capturedPayment = razorpayClient.payments.capture(paymentRequest.getPaymentId(), capturePayment);
                if ("captured".equals(capturedPayment.get("status"))) {
                    PaymentSuccessful paymentSuccessful = new PaymentSuccessful();
                    paymentSuccessful.setStatus("success");
                    paymentSuccessful.setMessage("Payment verification successful!");
                    paymentSuccessful.setStatusCode("200");
                    paymentSuccessful.setPaymentId(paymentId);
                    paymentSuccessful.setOrderId(orderId);
                    return ResponseEntity.ok(paymentSuccessful);
                } else {
                    throw new PaymentException("Payment capture failed.");
                }
            } else if ("captured".equals(payment.get("status"))) {
                PaymentSuccessful paymentSuccessful = new PaymentSuccessful();
                paymentSuccessful.setStatus("success");
                paymentSuccessful.setMessage("Payment verification successful!");
                paymentSuccessful.setStatusCode("200");
                paymentSuccessful.setPaymentId(paymentId);
                paymentSuccessful.setOrderId(orderId);
                return ResponseEntity.ok(paymentSuccessful);
            } else {
                throw new PaymentException("Payment was not successful.");

            }

        } catch (RazorpayException e) {
            throw new PaymentException("Error verifying payment with Razorpay API: " + e.getMessage());
        } catch (Exception e) {
            throw new PaymentException("Unexpected error occurred: " + e.getMessage());
            
        }
    }

    @PostMapping("/create-order")
    public ResponseEntity<Map<String, Object>> createOrder(@RequestBody Map<String, Object> data) throws JSONException {
        try {
            RazorpayClient razorpayClient = new RazorpayClient(RAZORPAY_KEY, RAZORPAY_SECRET);

            JSONObject orderRequest = new JSONObject();
            orderRequest.put("amount", data.get("amount")); // Amount in paise
            orderRequest.put("currency", "INR");
            orderRequest.put("receipt", "txn_" + System.currentTimeMillis());

            Order order = razorpayClient.orders.create(orderRequest);

            Map<String, Object> response = new HashMap<>();
            response.put("orderId", order.get("id"));
            response.put("status", "created");

            return ResponseEntity.ok(response);
        } catch (RazorpayException e) {
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }

}
