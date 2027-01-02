package com.honeycloud.controlplane.controller;

import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.Utils;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/wallet")
@CrossOrigin(origins = "*")
public class WalletPaymentController {

    @Value("${razorpay.key.id}")
    private String keyId;

    @Value("${razorpay.key.secret}")
    private String keySecret;

    @PostMapping("/create-order")
    public ResponseEntity<?> createOrder(@RequestBody Map<String, Object> data) throws Exception {
        int amountInr = Integer.parseInt(data.get("amount").toString());
        RazorpayClient razorpay = new RazorpayClient(keyId, keySecret);

        JSONObject orderRequest = new JSONObject();
        orderRequest.put("amount", amountInr * 100);
        orderRequest.put("currency", "INR");
        orderRequest.put("receipt", "hc_" + System.currentTimeMillis());

        Order order = razorpay.orders.create(orderRequest);

        return ResponseEntity.ok(Map.of(
                "orderId", order.get("id"),
                "amount", order.get("amount"),
                "keyId", keyId
        ));
    }

    @PostMapping("/verify")
    public ResponseEntity<?> verifyPayment(@RequestBody Map<String, String> payload) throws Exception {
        JSONObject options = new JSONObject();
        options.put("razorpay_order_id", payload.get("razorpay_order_id"));
        options.put("razorpay_payment_id", payload.get("razorpay_payment_id"));
        options.put("razorpay_signature", payload.get("razorpay_signature"));

        boolean isValid = Utils.verifyPaymentSignature(options, keySecret);

        if (isValid) {
            return ResponseEntity.ok(Map.of("status", "SUCCESS", "message", "Payment verified"));
        } else {
            return ResponseEntity.badRequest().body(Map.of("status", "FAILED", "message", "Invalid signature"));
        }
    }
}
