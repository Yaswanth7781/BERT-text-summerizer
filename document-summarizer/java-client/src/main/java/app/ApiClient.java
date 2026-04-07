package app;

import org.json.JSONObject;
import org.apache.hc.client5.http.classic.methods.HttpPost;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.CloseableHttpResponse;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.io.entity.StringEntity;
import org.apache.hc.core5.http.io.entity.EntityUtils;

public class ApiClient {

    private static final String API_URL = "http://127.0.0.1:8000/summarize";

    public static String summarize(String text) throws Exception {

        JSONObject payload = new JSONObject();
        payload.put("text", text);

        HttpPost request = new HttpPost(API_URL);
        request.setHeader("Content-Type", "application/json");
        request.setEntity(new StringEntity(payload.toString()));

        try (CloseableHttpClient client = HttpClients.createDefault();
             CloseableHttpResponse response = client.execute(request)) {

            String json = EntityUtils.toString(response.getEntity());
            JSONObject res = new JSONObject(json);

            return res.getString("summary");
        }
    }
}
