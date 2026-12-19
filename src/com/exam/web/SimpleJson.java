package com.exam.web;

import java.util.*;

/**
 * Lightweight JSON parser and serializer written in pure Core Java without third-party dependencies.
 */
public final class SimpleJson {
    private SimpleJson() {}

    /**
     * Serializes an Object (Map, List, String, Number, Boolean, null) into a JSON string.
     */
    public static String stringify(Object obj) {
        if (obj == null) return "null";
        if (obj instanceof String s) {
            return "\"" + escape(s) + "\"";
        }
        if (obj instanceof Number || obj instanceof Boolean) {
            return obj.toString();
        }
        if (obj instanceof Map<?, ?> map) {
            StringBuilder sb = new StringBuilder("{");
            boolean first = true;
            for (Map.Entry<?, ?> entry : map.entrySet()) {
                if (!first) sb.append(",");
                sb.append("\"").append(escape(String.valueOf(entry.getKey()))).append("\":");
                sb.append(stringify(entry.getValue()));
                first = false;
            }
            sb.append("}");
            return sb.toString();
        }
        if (obj instanceof Collection<?> col) {
            StringBuilder sb = new StringBuilder("[");
            boolean first = true;
            for (Object item : col) {
                if (!first) sb.append(",");
                sb.append(stringify(item));
                first = false;
            }
            sb.append("]");
            return sb.toString();
        }
        return "\"" + escape(obj.toString()) + "\"";
    }

    private static String escape(String s) {
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\b", "\\b")
                .replace("\f", "\\f")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    /**
     * Parses a flat/nested JSON string into a Map<String, Object>.
     */
    public static Map<String, Object> parseObject(String json) {
        if (json == null) return Collections.emptyMap();
        json = json.trim();
        if (!json.startsWith("{") || !json.endsWith("}")) {
            return Collections.emptyMap();
        }
        Map<String, Object> map = new LinkedHashMap<>();
        String content = json.substring(1, json.length() - 1).trim();
        if (content.isEmpty()) return map;

        int i = 0;
        int len = content.length();
        while (i < len) {
            // Find key
            while (i < len && (Character.isWhitespace(content.charAt(i)) || content.charAt(i) == ',')) i++;
            if (i >= len) break;
            if (content.charAt(i) != '"') break;
            i++; // skip open quote
            int keyStart = i;
            while (i < len && content.charAt(i) != '"') {
                if (content.charAt(i) == '\\') i++;
                i++;
            }
            String key = content.substring(keyStart, i);
            i++; // skip close quote

            // Expect colon
            while (i < len && Character.isWhitespace(content.charAt(i))) i++;
            if (i >= len || content.charAt(i) != ':') break;
            i++; // skip colon

            // Read value
            while (i < len && Character.isWhitespace(content.charAt(i))) i++;
            if (i >= len) break;

            char firstChar = content.charAt(i);
            if (firstChar == '"') {
                i++;
                int valStart = i;
                StringBuilder val = new StringBuilder();
                while (i < len && content.charAt(i) != '"') {
                    if (content.charAt(i) == '\\' && i + 1 < len) {
                        i++;
                        char esc = content.charAt(i);
                        if (esc == 'n') val.append('\n');
                        else if (esc == 'r') val.append('\r');
                        else if (esc == 't') val.append('\t');
                        else val.append(esc);
                    } else {
                        val.append(content.charAt(i));
                    }
                    i++;
                }
                i++; // skip close quote
                map.put(key, val.toString());
            } else if (firstChar == '{' || firstChar == '[') {
                // Nested object or array
                char open = firstChar;
                char close = (open == '{') ? '}' : ']';
                int depth = 1;
                int startNested = i;
                i++;
                while (i < len && depth > 0) {
                    if (content.charAt(i) == '"') {
                        i++;
                        while (i < len && content.charAt(i) != '"') {
                            if (content.charAt(i) == '\\') i++;
                            i++;
                        }
                    } else if (content.charAt(i) == open) {
                        depth++;
                    } else if (content.charAt(i) == close) {
                        depth--;
                    }
                    i++;
                }
                String nestedStr = content.substring(startNested, i);
                if (open == '{') {
                    map.put(key, parseObject(nestedStr));
                } else {
                    map.put(key, parseList(nestedStr));
                }
            } else {
                // Primitive (number, boolean, null)
                int valStart = i;
                while (i < len && content.charAt(i) != ',' && content.charAt(i) != '}') {
                    i++;
                }
                String primitive = content.substring(valStart, i).trim();
                if ("true".equalsIgnoreCase(primitive)) {
                    map.put(key, Boolean.TRUE);
                } else if ("false".equalsIgnoreCase(primitive)) {
                    map.put(key, Boolean.FALSE);
                } else if ("null".equalsIgnoreCase(primitive)) {
                    map.put(key, null);
                } else {
                    try {
                        if (primitive.contains(".")) {
                            map.put(key, Double.parseDouble(primitive));
                        } else {
                            map.put(key, Integer.parseInt(primitive));
                        }
                    } catch (NumberFormatException e) {
                        map.put(key, primitive);
                    }
                }
            }
        }
        return map;
    }

    public static List<Object> parseList(String json) {
        if (json == null) return Collections.emptyList();
        json = json.trim();
        if (!json.startsWith("[") || !json.endsWith("]")) {
            return Collections.emptyList();
        }
        List<Object> list = new ArrayList<>();
        String content = json.substring(1, json.length() - 1).trim();
        if (content.isEmpty()) return list;

        int i = 0;
        int len = content.length();
        while (i < len) {
            while (i < len && (Character.isWhitespace(content.charAt(i)) || content.charAt(i) == ',')) i++;
            if (i >= len) break;
            char c = content.charAt(i);
            if (c == '"') {
                i++;
                StringBuilder sb = new StringBuilder();
                while (i < len && content.charAt(i) != '"') {
                    if (content.charAt(i) == '\\' && i + 1 < len) {
                        i++;
                        char esc = content.charAt(i);
                        if (esc == 'n') sb.append('\n');
                        else if (esc == 'r') sb.append('\r');
                        else if (esc == 't') sb.append('\t');
                        else sb.append(esc);
                    } else {
                        sb.append(content.charAt(i));
                    }
                    i++;
                }
                i++;
                list.add(sb.toString());
            } else if (c == '{') {
                int start = i;
                int depth = 1;
                i++;
                while (i < len && depth > 0) {
                    if (content.charAt(i) == '"') {
                        i++;
                        while (i < len && content.charAt(i) != '"') {
                            if (content.charAt(i) == '\\') i++;
                            i++;
                        }
                    } else if (content.charAt(i) == '{') depth++;
                    else if (content.charAt(i) == '}') depth--;
                    i++;
                }
                list.add(parseObject(content.substring(start, i)));
            } else {
                int start = i;
                while (i < len && content.charAt(i) != ',' && content.charAt(i) != ']') i++;
                String raw = content.substring(start, i).trim();
                try {
                    list.add(Integer.parseInt(raw));
                } catch (NumberFormatException e) {
                    list.add(raw);
                }
            }
        }
        return list;
    }
}
