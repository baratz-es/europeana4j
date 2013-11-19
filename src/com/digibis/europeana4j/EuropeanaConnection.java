/*
 * EuropeanaConnection.java - europeana4j
 * (C) 2011 Digibis S.L.
 */
package com.digibis.europeana4j;

import com.digibis.europeana4j.adv.EuropeanaComplexQuery;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.util.logging.Logger;

import com.google.gson.Gson;
import java.util.logging.Level;

/**
 * The EuropeanaConnection class is the main access point to the Europeana API,
 * allowing to make querys and obtain the results in different formats.
 *
 * @author Andrés Viedma Peláez
 */
public class EuropeanaConnection {

    private static final Logger log = Logger.getLogger(EuropeanaConnection.class.getName());
    private String apiKey;
    //v1 uri
    //private String europeanaUri = "http://api.europeana.eu/api/opensearch.json";
    //v2 uri
    private String europeanaUri = "http://www.europeana.eu/api/v2/search.json";
    private HttpConnector http = new HttpConnector();

    /**
     * Create a new connection to the Europeana API.
     *
     * @param apiKey API Key provided by Europeana to access the API
     */
    public EuropeanaConnection(String apiKey) {
        this.apiKey = apiKey;
    }

    public EuropeanaConnection() {
    }

    /**
     * Execute a query to Europeana returning a limited set of results
     *
     * @param search
     * @param offset
     * @return The results as a EuropeanaResults object
     * @throws IOException
     */
    public EuropeanaResults search(EuropeanaQueryInterface search, long offset) throws IOException {
        String json = this.searchJsonPage(search, 12, offset);

        // Load results object from JSON
        Gson gson = new Gson();
        EuropeanaResults res = gson.fromJson(json, EuropeanaResults.class);

        return res;
    }

    /**
     * Execute a query to Europeana returning a limited set of results
     *
     * @param search
     * @param limit
     * @param offset
     * @return
     * @throws IOException
     */
    public EuropeanaResults search(EuropeanaQueryInterface search, long limit, long offset) throws IOException {
        String json = this.searchJsonPage(search, limit, offset);
        Gson gson = new Gson();
        EuropeanaResults res = gson.fromJson(json, EuropeanaResults.class);
        while ((res.getItemCount() < limit) && (res.getItemCount() < res.getTotalResults())) {
            offset = res.getItemCount ();
            json = this.searchJsonPage(search, limit, offset);
            EuropeanaResults res2 = gson.fromJson(json, EuropeanaResults.class);;
            res.acumulate (res2);
        }
        return res;
    }

    /**
     * Execute a query to Europeana returning a limited set of results
     *
     * @param search
     * @return The results as a EuropeanaResults object
     * @throws IOException
     */
    public EuropeanaResults search(EuropeanaQueryInterface search) throws IOException {
        EuropeanaResults results = search(search, EuropeanaComplexQuery.DEFAULT_OFFSET);
        return results;
    }

    /**
     * Execute a query to Europeana and return one results page as JSON
     *
     * @param search
     * @param limit
     * @param offset
     * @return The results as a JSON string
     * @throws IOException
     */
    public String searchJsonPage(EuropeanaQueryInterface search, long limit, long offset) throws IOException {
        String cadenaBusq = search.getSearchTerms();
//      String url = this.europeanaUri + "?searchTerms="
//              + URLEncoder.encode(cadenaBusq, "UTF-8");
//      url += "&startPage=" + startPage;
//      url += "&wskey=" + this.getApiKey();
        String url = search.getQueryUrl(this, limit, offset);
        // Execute Europeana API request
        String jSON = this.getJSONResult(url);

        // Workaround to Bug in Europeana JSON response: quotes not escaped
        StringBuilder buf = new StringBuilder();
        BufferedReader inJson = new BufferedReader(new StringReader(jSON));
        String jsonLine = inJson.readLine();
        while (jsonLine != null) {
            int iSep = jsonLine.indexOf("\": \"");
            if (iSep < 0) {
                buf.append(jsonLine);
            } else {
                boolean end = false;
                while ((!jsonLine.endsWith("\"") && !jsonLine.endsWith("\","))
                        || jsonLine.endsWith("\": \"")) {
                    String nextLine = inJson.readLine();
                    end = (nextLine == null);
                    if (!end) {
                        jsonLine += nextLine;
                    }
                }

                buf.append(jsonLine.substring(0, iSep));
                buf.append("\": \"");
                int iLastQuote = jsonLine.lastIndexOf('"');
                String fieldValue = jsonLine.substring(iSep + 4, iLastQuote);
                if (fieldValue.contains("\"") && !fieldValue.contains("\\\"")) {
                    fieldValue = fieldValue.replace("\"", "\\\"");
                }
                buf.append(fieldValue);
                buf.append(jsonLine.substring(iLastQuote));
            }

            jsonLine = inJson.readLine();
        }
        jSON = buf.toString();

        // Namespaces are removed
        jSON = jSON.replace("europeana:", "");
        jSON = jSON.replace("enrichment:", "");

        return jSON;
    }

    /**
     * Gets additional information about an item
     *
     * @param item An Europeana item, as returned by a search
     * @return returns the XML content as String
     * @throws IOException
     */
    public String getSRWRecordAsString(EuropeanaItem item) throws IOException {
//        String res = null;
//
//        if (item != null) {
//            String url = item.getSRWURL();
//            if (url != null) {
//                // If URL contains querystring then the apikey is added like a
//                // new parameter
//                if (url.indexOf('?') != -1) {
//                    url += "&wskey=" + this.getApiKey();
//                } // Otherwise, the apikey is the complete querystring
//                else {
//                    url += "?wskey=" + this.getApiKey();
//                }
//
//                // Call the url
//                log.log(Level.FINE, "Call to Europeana API: {0}", url);
//                res = http.getURLContent(url);
//            }
//        }
//
//        return res;
        return getSRWRecordAsString(item.getGuid());
    }

    /**
     * Gets additional information about an item
     *
     * @param europeanaGuid
     * @return
     * @throws IOException
     */
    public String getSRWRecordAsString(String europeanaGuid) throws IOException {
        String res = null;

        if (europeanaGuid != null) {
            String url = getSRWRecordQueryUrl(europeanaGuid);
            if (url != null) {
                // Call the url
                log.log(Level.FINE, "Call to Europeana API: {0}", url);
                res = http.getURLContent(url);
            }
        }

        return res;
    }

    public String getSRWRecordQueryUrl(String europeanaGuid) {
        String url = EuropeanaItem.getSRWURL(europeanaGuid);
        if (url != null) {
            // If URL contains querystring then the apikey is added like a
            // new parameter
            if (url.indexOf('?') != -1) {
                url += "&wskey=" + this.getApiKey();
            } // Otherwise, the apikey is the complete querystring
            else {
                url += "?wskey=" + this.getApiKey();
            }
        }
        return url;
    }

    public String getSRWRecordQueryUrl(EuropeanaItem item) {
        String url = getSRWRecordQueryUrl(item.getGuid());
        return url;
    }

    private String getJSONResult(String url) throws IOException {
        log.log(Level.FINE, "Call to Europeana API: {0}", url);
        String res = http.getURLContent(url);
        return res;
    }

    /**
     * Returns the Europeana API URI for JSON calls
     *
     * @return
     */
    public String getEuropeanaUri() {
        return europeanaUri;
    }

    /**
     * Modifies the Europeana API URI for JSON calls. The default value points
     * to the "http://api.europeana.eu/api/opensearch.json"
     *
     * @param europeanaUri
     */
    public void setEuropeanaUri(String europeanaUri) {
        this.europeanaUri = europeanaUri;
    }

    /**
     * @return the Europeana apiKey
     */
    public String getApiKey() {
        return apiKey;
    }

    /**
     * @param apiKey the Europeana apiKey to set
     */
    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
    }

    public String getRecordGuid(String id) {
        StringBuilder sb = new StringBuilder();
        sb.append("http://www.europeana.eu/portal/record").append(id).append(".html?utm_source=api&utm_medium=api&utm_campaign=").append(apiKey);
        return sb.toString();
    }
}
