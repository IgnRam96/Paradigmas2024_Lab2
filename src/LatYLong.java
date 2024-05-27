import java.util.List;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Arrays;

import namedEntities.LOCATION;
import namedEntities.NamedEntity;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;

public class LatYLong {
    public void extractCandidates(List<NamedEntity> namedEntitites) {
        List<LOCATION> candidates = new ArrayList<>();

        for (NamedEntity namedEntity : namedEntitites) {
            if (namedEntity.getClass().equals(LOCATION.class)) {
                candidates.add((LOCATION) namedEntity);
            }
        }
        namedEntitites.removeIf(namedEntity -> namedEntity.getClass().equals(LOCATION.class));

        List<LOCATION> provincesCandidates = new ArrayList<>();
        try {
            provincesCandidates = fetchApiData(candidates);
        } catch (Exception e) {
            e.printStackTrace();
        }
        namedEntitites.addAll(provincesCandidates);
    }

    public static List<LOCATION> fetchApiData(List<LOCATION> candidates)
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

            List<LOCATION> provinceList = new ArrayList<>();

            JSONObject jsonObject = new JSONObject(content.toString());
            JSONArray jsonArray = jsonObject.getJSONArray("provincias");
            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject provinceObject = jsonArray.getJSONObject(i);
                String province = provinceObject.getString("nombre");
                JSONObject centroideObject = provinceObject.getJSONObject("centroide");
                float lon = centroideObject.getFloat("lon");
                float lat = centroideObject.getFloat("lat");
                LOCATION location = new LOCATION(province, Arrays.asList("OTHER"), lat, lon);
                provinceList.add(location);
            }

            List<LOCATION> provinceCandidates = new ArrayList<>();

            for (LOCATION candidate : candidates) {
                for (LOCATION province : provinceList) {
                    if (province.getId().equals(candidate.getId())) {
                        candidate.setLatitud(province.getLatitud());
                        candidate.setLongitud(province.getLongitud());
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
