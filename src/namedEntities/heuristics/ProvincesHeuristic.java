package namedEntities.heuristics;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URL;

public class ProvincesHeuristic {

    public List<String> extractCandidates(String text) {
        List<String> candidates = new ArrayList<>();

        text = Normalizer.normalize(text, Normalizer.Form.NFD);
        text = text.replaceAll("\\p{M}", "");

        Pattern pattern = Pattern.compile("[A-Z][a-z]+(?:\\s[A-Z][a-z]+)*");

        Matcher matcher = pattern.matcher(text);

        while (matcher.find()) {
            candidates.add(matcher.group());
        }

        List<String> provincesCandidates = new ArrayList<>();
        try {
            provincesCandidates = fetchApiData(candidates);
        } catch (Exception e) {
            e.printStackTrace();
        }

        return provincesCandidates;
    }

    public static List<String> fetchApiData(List<String> candidates)
            throws MalformedURLException, IOException, Exception {

        URL url = new URL("https://apis.datos.gob.ar/georef/api/provincias");
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();

        connection.setRequestMethod("GET");
        connection.setRequestProperty("Content-Type", "application/json");

        // Si todos los grupos usan el mismo user-agent, el servidor puede bloquear las
        // solicitudes.
        // connection.setRequestProperty("User-agent", "lab_paradigmas");
        // Si es pagina 12 usar el de arriba
        connection.setRequestProperty("Grupo29", "lab_paradigmas");
        connection.setConnectTimeout(5000);
        connection.setReadTimeout(5000);

        int status = connection.getResponseCode();
        if (status != 200) {
            throw new Exception("HTTP error code: " + status);
        } else {
            BufferedReader in = new BufferedReader(new InputStreamReader(connection.getInputStream()));
            String inputLine;
            StringBuffer content = new StringBuffer();
            while ((inputLine = in.readLine()) != null) {
                content.append(inputLine);
            }

            List<String> provinceList = new ArrayList<>();

            JSONObject jsonObject = new JSONObject(content.toString());
            JSONArray jsonArray = jsonObject.getJSONArray("provincias");
            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject provinceObject = jsonArray.getJSONObject(i);
                String province = provinceObject.getString("nombre");
                provinceList.add(province);
            }

            List<String> provinceCandidates = new ArrayList<>();

            for (String candidate : candidates) {
                for (String province : provinceList) {
                    if (province.equals(candidate)) {
                        provinceCandidates.add(candidate);
                    }
                }
            }

            in.close();
            connection.disconnect();

            return provinceCandidates;
        }
    }
}
