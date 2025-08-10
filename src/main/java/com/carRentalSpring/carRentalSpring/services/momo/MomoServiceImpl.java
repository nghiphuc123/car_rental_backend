package com.carRentalSpring.carRentalSpring.services.momo;

import com.carRentalSpring.carRentalSpring.dto.PaymentRequestDto;
import lombok.RequiredArgsConstructor;
import org.apache.commons.codec.digest.HmacUtils;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MomoServiceImpl implements MomoService{


    private static final String ENDPOINT = "https://test-payment.momo.vn/v2/gateway/api/create";
    private static final String PARTNER_CODE = "MOMO";
    private static final String ACCESS_KEY = "F8BBA842ECF85";
    private static final String SECRET_KEY = "K951B6PE1waDMi640xX08PD3vg6EkVlz";
    private static final String REDIRECT_URL = "http://localhost:4200/";
    private static final String IPN_URL = "http://localhost:8080/api/momo/notify";

    @Override
    public ResponseEntity<?> createPayment(PaymentRequestDto dto) {
        try {
            String orderId = dto.getOrderId();
            String requestId = UUID.randomUUID().toString();
            String orderInfo = dto.getOrderInfo();

            // Lấy số tiền từ frontend
            Long originalAmount = dto.getAmount();
            Long finalAmount;

            if ("deposit".equalsIgnoreCase(dto.getPaymentType())) {
                finalAmount = originalAmount / 2;
            } else {
                finalAmount = originalAmount;
            }

            String amountStr = String.valueOf(finalAmount);
            String requestType = "captureWallet";

            // Thêm thông tin paymentType vào extraData
            String extraData = "paymentType=" + dto.getPaymentType();

            String rawSignature = "accessKey=" + ACCESS_KEY +
                    "&amount=" + amountStr +
                    "&extraData=" + extraData +
                    "&ipnUrl=" + dto.getIpnUrl() +
                    "&orderId=" + orderId +
                    "&orderInfo=" + orderInfo +
                    "&partnerCode=" + PARTNER_CODE +
                    "&redirectUrl=" + dto.getRedirectUrl() +
                    "&requestId=" + requestId +
                    "&requestType=" + requestType;

            System.out.println("rawSignature = " + rawSignature);

            String signature = HmacUtils.hmacSha256Hex(SECRET_KEY, rawSignature);

            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("partnerCode", PARTNER_CODE);
            payload.put("accessKey", ACCESS_KEY);
            payload.put("requestId", requestId);
            payload.put("amount", amountStr);
            payload.put("orderId", orderId);
            payload.put("orderInfo", orderInfo);
            payload.put("redirectUrl", dto.getRedirectUrl());
            payload.put("ipnUrl", dto.getIpnUrl());
            payload.put("extraData", extraData);
            payload.put("requestType", requestType);
            payload.put("signature", signature);
            payload.put("lang", "vi");

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(payload, headers);
            RestTemplate restTemplate = new RestTemplate();

            ResponseEntity<Map> response = restTemplate.postForEntity(ENDPOINT, entity, Map.class);
            return ResponseEntity.ok(response.getBody());
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Create Payment Error: " + e.getMessage());
        }
    }


    @Override
    public ResponseEntity<String> handleIPN(String requestBody) {
        // TODO: xử lý IPN nếu cần, xác thực chữ ký signature, cập nhật trạng thái đơn hàng
        return ResponseEntity.ok("IPN Received");
    }
}
