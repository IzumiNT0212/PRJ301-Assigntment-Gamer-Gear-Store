package utils;

import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.TreeMap;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

public final class VNPayUtil {

    private static final BigDecimal VNPAY_AMOUNT_FACTOR
            = new BigDecimal("100");

    private static final ZoneId VNPAY_ZONE
            = ZoneId.of("Asia/Ho_Chi_Minh");

    private static final DateTimeFormatter VNPAY_DATE_FORMAT
            = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private VNPayUtil() {
    }

    public static String createUrl(
            long amount,
            String orderNumber,
            String clientIP) {

        String tmnCode = requireConfig("vnpay.tmnCode");
        String hashSecret = requireConfig("vnpay.hashSecret");
        String payUrl = requireConfig("vnpay.payUrl");
        String returnUrl = requireConfig("vnpay.returnUrl");

        ZonedDateTime createTime = ZonedDateTime.now(VNPAY_ZONE);
        ZonedDateTime expireTime = createTime.plusMinutes(15);

        Map<String, String> parameters = new TreeMap<>();
        parameters.put("vnp_Version", "2.1.0");
        parameters.put("vnp_Command", "pay");
        parameters.put("vnp_TmnCode", tmnCode);
        parameters.put(
                "vnp_Amount",
                String.valueOf(Math.multiplyExact(amount, 100L))
        );
        parameters.put("vnp_CurrCode", "VND");
        parameters.put("vnp_TxnRef", orderNumber);
        parameters.put(
                "vnp_OrderInfo",
                "Thanh toan don hang " + orderNumber
        );
        parameters.put("vnp_OrderType", "other");
        parameters.put("vnp_Locale", "vn");
        parameters.put("vnp_ReturnUrl", returnUrl);
        parameters.put("vnp_IpAddr", normalizeIP(clientIP));
        parameters.put(
                "vnp_CreateDate",
                createTime.format(VNPAY_DATE_FORMAT)
        );
        parameters.put(
                "vnp_ExpireDate",
                expireTime.format(VNPAY_DATE_FORMAT)
        );

        String hashData = buildEncodedData(parameters);
        String secureHash = hmacSHA512(hashSecret, hashData);

        return payUrl
                + "?"
                + hashData
                + "&vnp_SecureHash="
                + secureHash;
    }

    public static boolean verify(Map<String, String[]> rawParameters) {
        if (rawParameters == null || rawParameters.isEmpty()) {
            return false;
        }

        String receivedHash = firstValue(
                rawParameters.get("vnp_SecureHash")
        );
        String hashSecret = AppConfig.get("vnpay.hashSecret");

        if (isBlank(receivedHash) || isBlank(hashSecret)) {
            return false;
        }

        Map<String, String> signedParameters = new TreeMap<>();

        for (Map.Entry<String, String[]> entry
                : rawParameters.entrySet()) {

            String key = entry.getKey();

            if ("vnp_SecureHash".equals(key)
                    || "vnp_SecureHashType".equals(key)) {
                continue;
            }

            String value = firstValue(entry.getValue());

            if (!isBlank(value)) {
                signedParameters.put(key, value);
            }
        }

        String calculatedHash = hmacSHA512(
                hashSecret.trim(),
                buildEncodedData(signedParameters)
        );

        return MessageDigest.isEqual(
                calculatedHash.toLowerCase()
                        .getBytes(StandardCharsets.UTF_8),
                receivedHash.toLowerCase()
                        .getBytes(StandardCharsets.UTF_8)
        );
    }

    /**
     * VNPay returns vnp_Amount as the VND amount multiplied by 100.
     */
    public static BigDecimal parseReturnedAmount(String rawAmount) {
        if (isBlank(rawAmount)) {
            throw new IllegalArgumentException(
                    "VNPay amount is missing."
            );
        }

        try {
            return new BigDecimal(rawAmount.trim())
                    .divide(VNPAY_AMOUNT_FACTOR);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(
                    "VNPay amount is invalid.",
                    ex
            );
        }
    }

    /**
     * VNPay's official Java sample signs the alphabetically sorted
     * parameters after applying URLEncoder. Spaces must remain '+';
     * do not replace '+' with '%20'.
     */
    private static String buildEncodedData(
            Map<String, String> parameters) {

        StringBuilder builder = new StringBuilder();

        for (Map.Entry<String, String> entry
                : parameters.entrySet()) {

            if (isBlank(entry.getValue())) {
                continue;
            }

            if (builder.length() > 0) {
                builder.append('&');
            }

            builder.append(encode(entry.getKey()))
                    .append('=')
                    .append(encode(entry.getValue()));
        }

        return builder.toString();
    }

    private static String hmacSHA512(
            String key,
            String data) {

        try {
            Mac mac = Mac.getInstance("HmacSHA512");

            mac.init(new SecretKeySpec(
                    key.getBytes(StandardCharsets.UTF_8),
                    "HmacSHA512"
            ));

            byte[] result = mac.doFinal(
                    data.getBytes(StandardCharsets.UTF_8)
            );

            StringBuilder hex = new StringBuilder();

            for (byte value : result) {
                hex.append(String.format("%02x", value));
            }

            return hex.toString();

        } catch (Exception ex) {
            throw new IllegalStateException(
                    "Cannot calculate VNPay secure hash.",
                    ex
            );
        }
    }

    private static String encode(String value) {
        try {
            return URLEncoder.encode(
                    value,
                    StandardCharsets.US_ASCII.name()
            );
        } catch (Exception ex) {
            throw new IllegalStateException(
                    "Cannot URL-encode VNPay data.",
                    ex
            );
        }
    }

    private static String requireConfig(String key) {
        String value = AppConfig.get(key);

        if (isBlank(value)) {
            throw new IllegalStateException(
                    "Missing VNPay configuration: " + key
            );
        }

        return value.trim();
    }

    private static String firstValue(String[] values) {
        return values == null || values.length == 0
                ? null
                : values[0];
    }

    private static String normalizeIP(String clientIP) {
        if (isBlank(clientIP)) {
            return "127.0.0.1";
        }

        String normalized = clientIP.trim();

        if (normalized.contains(",")) {
            normalized = normalized.split(",")[0].trim();
        }

        return normalized.contains(":")
                ? "127.0.0.1"
                : normalized;
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
