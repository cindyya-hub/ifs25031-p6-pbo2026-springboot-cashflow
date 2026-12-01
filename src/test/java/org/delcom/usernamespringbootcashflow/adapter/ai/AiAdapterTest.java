package org.delcom.usernamespringbootcashflow.adapter.ai;

import static org.junit.jupiter.api.Assertions.*;

import org.delcom.usernamespringbootcashflow.adapter.ai.OpenAiFinanceService.HttpSender;
import org.delcom.usernamespringbootcashflow.domain.entity.*;
import org.delcom.usernamespringbootcashflow.domain.exception.*;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class AiAdapterTest {

    private static String reply(String content) {
        return "{\"choices\":[{\"message\":{\"content\":" + MiniJson.quote(content) + "}}]}";
    }

    private static OpenAiFinanceService service(HttpSender sender) {
        return new OpenAiFinanceService("http://ai/", "k", "m", sender);
    }

    @Test
    void parsesAndFiltersTransactions() throws Exception {
        String content = "Ini hasilnya:\n```json\n[{\"description\":\"Gaji\",\"amount\":5000000,\"type\":\"income\"},"
                + "{\"description\":\"Makan\",\"amount\":25000.4,\"type\":\"PENGELUARAN\"},"
                + "{\"description\":\"\",\"amount\":1,\"type\":\"INCOME\"},"
                + "{\"description\":\"minus\",\"amount\":-1,\"type\":\"INCOME\"},"
                + "{\"description\":\"tanpa-tipe\",\"amount\":5},"
                + "{\"description\":\"tipe-aneh\",\"amount\":5,\"type\":\"lain\"},"
                + "{\"description\":\"jumlah-teks\",\"amount\":\"5\",\"type\":\"INCOME\"},"
                + "{\"description\":7,\"amount\":5,\"type\":\"INCOME\"}, \"bukan-objek\","
                + "{\"description\":\"p\",\"amount\":1,\"type\":\"PEMASUKAN\"},"
                + "{\"description\":\"e\",\"amount\":1,\"type\":\"EXPENSE\"}]\n```";
        String[] captured = new String[3];
        List<AiGeneratedTransaction> result = service((url, key, body) -> {
            captured[0] = url;
            captured[1] = key;
            captured[2] = body;
            return reply(content);
        }).generateTransactions("gaji dan makan");

        assertEquals(4, result.size());
        assertEquals(TransactionType.INCOME, result.get(0).type());
        assertEquals(TransactionType.EXPENSE, result.get(1).type());
        assertEquals(25000, result.get(1).amount());
        assertEquals("http://ai/chat/completions", captured[0]);
        assertEquals("k", captured[1]);
        assertTrue(captured[2].contains("gaji dan makan"));
    }

    @Test
    void endpointWithoutTrailingSlash() throws Exception {
        String[] url = new String[1];
        new OpenAiFinanceService("http://ai", "k", "m", (u, k, b) -> {
            url[0] = u;
            return reply("[{\"description\":\"a\",\"amount\":1,\"type\":\"INCOME\"}]");
        }).generateTransactions("x");
        assertEquals("http://ai/chat/completions", url[0]);
    }

    @Test
    void defaultHttpSenderWithRealLocalServer() throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/ok/chat/completions", ex -> {
            byte[] body = reply("[{\"description\":\"a\",\"amount\":1,\"type\":\"INCOME\"}]")
                    .getBytes(StandardCharsets.UTF_8);
            ex.sendResponseHeaders(200, body.length);
            ex.getResponseBody().write(body);
            ex.close();
        });
        server.createContext("/fail/chat/completions", ex -> {
            ex.sendResponseHeaders(500, -1);
            ex.close();
        });
        server.start();
        try {
            String base = "http://127.0.0.1:" + server.getAddress().getPort();
            assertEquals(1, new OpenAiFinanceService(base + "/ok", "k", "m").generateTransactions("x").size());
            OpenAiFinanceService failing = new OpenAiFinanceService(base + "/fail", "k", "m");
            assertThrows(ValidationException.class, () -> failing.generateTransactions("x"));
        } finally {
            server.stop(0);
        }
    }

    @Test
    void errorsAreTranslatedToValidationException() {
        assertThrows(ValidationException.class, () -> service((u, k, b) -> {
            throw new IOException("putus");
        }).generateTransactions("x"));
        assertThrows(ValidationException.class, () -> service((u, k, b) -> {
            throw new InterruptedException("stop");
        }).generateTransactions("x"));
        assertTrue(Thread.interrupted());

        for (String bad : new String[] {
                "bukan json", "[]", "{}", "{\"choices\":[]}", "{\"choices\":[1]}",
                "{\"choices\":[{\"message\":{\"content\":5}}]}",
                reply("tidak ada array"), reply("] ["), reply("[]"), reply("[{\"description\":\"\"}]"), reply("[1,]"),
                reply("[{\"a\":1} x]")}) {
            assertThrows(ValidationException.class, () -> service((u, k, b) -> bad).generateTransactions("x"), bad);
        }
    }

    @Test
    void inMemoryServiceIsDeterministic() {
        List<AiGeneratedTransaction> items = new InMemoryFinanceAiService().generateTransactions("kopi");
        assertEquals(2, items.size());
        assertEquals(TransactionType.INCOME, items.get(1).type());
    }

    @Test
    void miniJsonParsesAllValueKinds() throws Exception {
        Object parsed = MiniJson.parse(
                " {\"a\":[1,2.5,-3e2,true,false,null,\"x\\n\\t\\r\\b\\f\\\\\\/\\\"\\u0041\"],\"b\":{}, \"c\":[]} ");
        Map<?, ?> map = (Map<?, ?>) parsed;
        List<?> list = (List<?>) map.get("a");
        assertEquals(1.0, list.get(0));
        assertEquals(-300.0, list.get(2));
        assertEquals(Boolean.TRUE, list.get(3));
        assertEquals(Boolean.FALSE, list.get(4));
        assertNull(list.get(5));
        assertEquals("x\n\t\r\b\f\\/\"A", list.get(6));
        assertTrue(((Map<?, ?>) map.get("b")).isEmpty());
        assertTrue(((List<?>) map.get("c")).isEmpty());
    }

    @Test
    void miniJsonRejectsMalformedInput() {
        for (String bad : new String[] {
                "", "{", "{\"a\"}", "{\"a\":1", "{1:2}", "[1 2]", "[1,", "\"abc", "\"a\\", "\"\\u12\"",
                "\"\\uZZZZ\"", "tru", "--", "{} x", "{\"a\":1,}"}) {
            assertThrows(ValidationException.class, () -> MiniJson.parse(bad), bad);
        }
    }

    @Test
    void miniJsonQuotesSpecialCharacters() {
        assertEquals("\"a\\\"b\\\\c\\n\\r\\t\\u0001é\"", MiniJson.quote("a\"b\\c\n\r\t\u0001é"));
    }
}
