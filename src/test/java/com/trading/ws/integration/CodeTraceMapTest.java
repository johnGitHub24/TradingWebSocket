package com.trading.ws.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;

import java.lang.reflect.Method;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 【職責】DASH-001：code-trace.json 結構＋反射防漂移（對齊 TradingProtection／EOS 機制 4）。
 */
@Tag("integration")
@DisplayName("code-trace.json 反射對照")
class CodeTraceMapTest {

    private final ObjectMapper mapper = new ObjectMapper();

    @Test
    @DisplayName("DASH-001：traces 為物件＋methods 可反射＋entries／methods 無孤兒")
    void mapWellFormed_andMethodsExist() throws Exception {
        JsonNode root = mapper.readTree(new ClassPathResource("static/code-trace.json").getInputStream());
        JsonNode entries = root.path("entries");
        JsonNode methods = root.path("methods");
        JsonNode traces = root.path("traces");
        assertThat(entries.isObject()).isTrue();
        assertThat(methods.isObject()).isTrue();
        assertThat(traces.isObject()).isTrue();

        Set<String> usedEntries = new LinkedHashSet<>();
        Set<String> usedMethods = new LinkedHashSet<>();

        Iterator<String> keys = traces.fieldNames();
        while (keys.hasNext()) {
            String key = keys.next();
            JsonNode t = traces.get(key);
            assertThat(t.isObject()).as(key + " 不可為純陣列").isTrue();
            assertThat(t.path("chain").isArray()).as(key + " 需 chain").isTrue();
            assertThat(t.path("zh").asText()).as(key + " 需 zh").isNotBlank();
            JsonNode entry = t.path("entry");
            assertThat(entry.path("kind").asText()).as(key + " 需 entry.kind").isNotBlank();
            String ek = entryKey(entry);
            if (ek != null) {
                usedEntries.add(ek);
            }
            for (JsonNode n : t.path("chain")) {
                usedMethods.add(n.asText());
            }
        }

        for (String ref : usedMethods) {
            String[] parts = ref.split("#");
            assertThat(parts).as(ref).hasSize(2);
            Class<?> clazz = Class.forName(parts[0]);
            boolean found = false;
            for (Method m : clazz.getDeclaredMethods()) {
                if (m.getName().equals(parts[1]) && !m.isSynthetic()) {
                    found = true;
                    break;
                }
            }
            assertThat(found).as("method %s", ref).isTrue();
        }

        for (String ek : usedEntries) {
            assertThat(entries.path(ek).asText()).as("entries 缺 " + ek).isNotBlank();
        }
        for (String ref : usedMethods) {
            assertThat(methods.path(ref).asText()).as("methods 缺 " + ref).isNotBlank();
        }

        Set<String> entryKeys = new HashSet<>();
        entries.fieldNames().forEachRemaining(entryKeys::add);
        assertThat(entryKeys).as("entries 孤兒").isSubsetOf(usedEntries);

        Set<String> methodKeys = new HashSet<>();
        methods.fieldNames().forEachRemaining(methodKeys::add);
        assertThat(methodKeys).as("methods 孤兒").isSubsetOf(usedMethods);
    }

    private static String entryKey(JsonNode entry) {
        String kind = entry.path("kind").asText(null);
        if (kind == null || "NONE".equals(kind)) {
            return null;
        }
        return switch (kind) {
            case "KAFKA" -> kind + " " + entry.path("topic").asText();
            case "SCHEDULED" -> {
                String p = entry.hasNonNull("property") ? entry.get("property").asText() : entry.path("every").asText(null);
                yield kind + " " + p;
            }
            default -> {
                String method = entry.path("method").asText(null);
                String path = entry.path("path").asText(null);
                String detail = (method == null ? "" : method + " ") + (path == null ? "" : path);
                yield detail.isBlank() ? null : kind + " " + detail.trim();
            }
        };
    }
}
