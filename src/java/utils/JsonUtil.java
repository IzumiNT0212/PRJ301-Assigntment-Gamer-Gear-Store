package utils;

import entity.Product;
import java.lang.reflect.Array;
import java.util.*;

public final class JsonUtil {
    private JsonUtil() {}

    public static String toJson(Object value) {
        if (value == null) return "null";
        if (value instanceof String || value instanceof Character) return quote(String.valueOf(value));
        if (value instanceof Number || value instanceof Boolean) return String.valueOf(value);
        if (value instanceof Map) {
            StringBuilder b = new StringBuilder("{");
            boolean first = true;
            for (Object eObj : ((Map<?, ?>) value).entrySet()) {
                Map.Entry<?, ?> e = (Map.Entry<?, ?>) eObj;
                if (!first) b.append(',');
                first = false;
                b.append(quote(String.valueOf(e.getKey()))).append(':').append(toJson(e.getValue()));
            }
            return b.append('}').toString();
        }
        if (value instanceof Iterable) {
            StringBuilder b = new StringBuilder("[");
            boolean first = true;
            for (Object x : (Iterable<?>) value) {
                if (!first) b.append(',');
                first = false;
                b.append(toJson(x));
            }
            return b.append(']').toString();
        }
        if (value.getClass().isArray()) {
            StringBuilder b = new StringBuilder("[");
            int n = Array.getLength(value);
            for (int i = 0; i < n; i++) {
                if (i > 0) b.append(',');
                b.append(toJson(Array.get(value, i)));
            }
            return b.append(']').toString();
        }
        if (value instanceof Product) {
            Product p = (Product) value;
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("productID", p.getProductID());
            m.put("productName", p.getProductName());
            m.put("price", p.getPrice());
            m.put("finalPrice", p.getFinalPrice());
            m.put("thumbnailUrl", p.getThumbnailUrl());
            m.put("stockQuantity", p.getStockQuantity());
            return toJson(m);
        }
        return quote(String.valueOf(value));
    }

    public static String getString(String json, String key) {
        if (json == null || key == null) return null;
        String token = "\"" + key + "\"";
        int i = json.indexOf(token);
        if (i < 0) return null;
        i = json.indexOf(':', i + token.length());
        if (i < 0) return null;
        i++;
        while (i < json.length() && Character.isWhitespace(json.charAt(i))) i++;
        if (i >= json.length()) return null;
        if (json.charAt(i) == '"') {
            int j = i + 1;
            StringBuilder b = new StringBuilder();
            boolean esc = false;
            while (j < json.length()) {
                char c = json.charAt(j++);
                if (esc) {
                    if (c == 'n') b.append('\n');
                    else if (c == 'r') b.append('\r');
                    else if (c == 't') b.append('\t');
                    else b.append(c);
                    esc = false;
                } else if (c == '\\') {
                    esc = true;
                } else if (c == '"') {
                    return b.toString();
                } else {
                    b.append(c);
                }
            }
            return null;
        }
        int j = i;
        while (j < json.length() && ",}".indexOf(json.charAt(j)) < 0) j++;
        return json.substring(i, j).trim();
    }

    private static String quote(String s) {
        return "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"")
                .replace("\n", "\\n").replace("\r", "\\r") + "\"";
    }
}
