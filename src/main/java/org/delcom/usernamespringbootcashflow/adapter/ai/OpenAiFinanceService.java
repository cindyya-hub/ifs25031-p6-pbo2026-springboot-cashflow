package org.delcom.usernamespringbootcashflow.adapter.ai;

import org.delcom.usernamespringbootcashflow.domain.entity.AiGeneratedTransaction;
import org.delcom.usernamespringbootcashflow.domain.entity.TransactionType;
import org.delcom.usernamespringbootcashflow.domain.exception.DomainException;
import org.delcom.usernamespringbootcashflow.domain.exception.ValidationException;
import org.delcom.usernamespringbootcashflow.domain.repository.IFinanceAiService;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Adapter HTTP ke API OpenAI-compatible (POST {endpoint}/chat/completions). */
public class OpenAiFinanceService implements IFinanceAiService {

    /** Abstraksi pengiriman HTTP agar mudah diganti pada unit test. */
    @FunctionalInterface
    public interface HttpSender {
        String post(String url, String apiKey, String body) throws IOException, InterruptedException;
    }

    static final String SYSTEM_PROMPT = "Kamu adalah asisten pencatat keuangan. Ubah teks pengguna menjadi array JSON "
            + "transaksi dengan format [{\"description\":\"...\",\"amount\":12345,\"type\":\"INCOME\"|\"EXPENSE\"}]. "
            + "amount adalah bilangan bulat positif dalam rupiah. Balas HANYA dengan array JSON tanpa teks lain.";

    private final String endpoint;
    private final String apiKey;
    private final String model;
    private final HttpSender sender;

    public OpenAiFinanceService(String endpoint, String apiKey, String model) {
        this(endpoint, apiKey, model, OpenAiFinanceService::httpPost);
    }

    OpenAiFinanceService(String endpoint, String apiKey, String model, HttpSender sender) {
        this.endpoint = endpoint.endsWith("/") ? endpoint.substring(0, endpoint.length() - 1) : endpoint;
        this.apiKey = apiKey;
        this.model = model;
        this.sender = sender;
    }

    @Override
    public List<AiGeneratedTransaction> generateTransactions(String prompt) throws DomainException {
        String response;
        try {
            response = sender.post(endpoint + "/chat/completions", apiKey, buildBody(prompt));
        } catch (IOException e) {
            throw new ValidationException("Gagal menghubungi layanan AI: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ValidationException("Permintaan AI dibatalkan");
        }
        return parseResponse(response);
    }

    String buildBody(String prompt) {
        return "{\"model\":" + MiniJson.quote(model) + ",\"temperature\":0.2,\"messages\":["
                + "{\"role\":\"system\",\"content\":" + MiniJson.quote(SYSTEM_PROMPT) + "},"
                + "{\"role\":\"user\",\"content\":" + MiniJson.quote(prompt) + "}]}";
    }

    @SuppressWarnings("unchecked")
    List<AiGeneratedTransaction> parseResponse(String responseBody) throws ValidationException {
        String content;
        try {
            Map<String, Object> root = (Map<String, Object>) MiniJson.parse(responseBody);
            List<Object> choices = (List<Object>) root.get("choices");
            Map<String, Object> message = (Map<String, Object>) ((Map<String, Object>) choices.get(0)).get("message");
            content = (String) message.get("content");
        } catch (ClassCastException | NullPointerException | IndexOutOfBoundsException e) {
            throw new ValidationException("Format respons AI tidak dikenali");
        }
        int start = content.indexOf('[');
        int end = content.lastIndexOf(']');
        if (start < 0 || end < start) {
            throw new ValidationException("AI tidak menghasilkan daftar transaksi");
        }
        Object parsed = MiniJson.parse(content.substring(start, end + 1));
        List<AiGeneratedTransaction> result = new ArrayList<>();
        for (Object item : (List<Object>) parsed) {
            AiGeneratedTransaction tx = toTransaction(item);
            if (tx != null) {
                result.add(tx);
            }
        }
        if (result.isEmpty()) {
            throw new ValidationException("AI tidak menghasilkan transaksi yang valid");
        }
        return result;
    }

    private AiGeneratedTransaction toTransaction(Object item) {
        if (!(item instanceof Map<?, ?> map)) {
            return null;
        }
        Object description = map.get("description");
        Object amount = map.get("amount");
        TransactionType type = parseType(map.get("type"));
        if (!(description instanceof String text) || text.isBlank() || !(amount instanceof Double number)
                || number <= 0 || type == null) {
            return null;
        }
        return new AiGeneratedTransaction(text.trim(), Math.round(number), type);
    }

    private TransactionType parseType(Object raw) {
        String value = raw instanceof String text ? text.trim().toUpperCase(Locale.ROOT) : "";
        return switch (value) {
            case "INCOME", "PEMASUKAN" -> TransactionType.INCOME;
            case "EXPENSE", "PENGELUARAN" -> TransactionType.EXPENSE;
            default -> null;
        };
    }

    private static String httpPost(String url, String apiKey, String body) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(60))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + apiKey)
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();
        HttpResponse<String> response = HttpClient.newHttpClient()
                .send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() / 100 != 2) {
            throw new IOException("HTTP " + response.statusCode());
        }
        return response.body();
    }
}
