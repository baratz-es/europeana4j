/*
 * EuropeanaConnection.java - europeana4j
 * (C) 2011 Digibis S.L.
 */

package com.digibis.europeana4j;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.net.URLEncoder;
import java.util.logging.Logger;

import com.google.gson.Gson;


/**
 * The EuropeanaConnection class is the main access point to the Europeana API,
 * allowing to make querys and obtain the results in different formats. 
 * 
 * @author Andrés Viedma Peláez
 */
public class EuropeanaConnection
{
    private Logger log = Logger.getLogger (EuropeanaConnection.class.getName());
    
    private String apiKey;
    private String europeanaUri = "http://api.europeana.eu/api/opensearch.json";
    
    private HttpConnector http = new HttpConnector();

    
    /**
     * Create a new connection to the Europeana API.
     * 
     * @param apiKey    API Key provided by Europeana to access the API
     */
    public EuropeanaConnection (String apiKey)
    {
        this.apiKey = apiKey;
    }
    
    public EuropeanaConnection()
    {
    }
    
    /**
     * Execute a query to Europeana, returning a maximum number of results.
     * 
     * @param search        Query to perform
     * @param maxResults    Maximum number of result records
     * @return      The results as a EuropeanaResults object
     */
    public EuropeanaResults search (EuropeanaQuery search, long maxResults)
            throws IOException
    {
        int pag = 1;
        EuropeanaResults res = this.searchPage (search, pag);
        while ((res.getItemCount() < maxResults) && (res.getItemCount() < res.getTotalResults())) {
            pag++;
            EuropeanaResults res2 = this.searchPage (search, pag);
            res.acumulate (res2);
        }
        return res;
    }

    
    /**
     * Execute a query to Europeana and return one results page
     * 
     * @param search        Query to perform
     * @param maxResults    Results page to return
     * @return      The results as a EuropeanaResults object
     */
    public EuropeanaResults searchPage (EuropeanaQuery search, long startPage)
            throws IOException
    {
        String json = this.searchJsonPage (search, startPage);
        
        // Load results object from JSON
        Gson gson = new Gson();
        EuropeanaResults res = (EuropeanaResults) gson.fromJson (json, EuropeanaResults.class);
        
        return res;
    }


    /**
     * Execute a query to Europeana and return one results page as JSON
     * 
     * @param search        Query to perform
     * @param maxResults    Results page to return
     * @return      The results as a JSON string
     */
    public String searchJsonPage (EuropeanaQuery search, long startPage)
            throws IOException
    {
        String cadenaBusq = search.getQueryString();
        String url = this.europeanaUri + "?searchTerms=" + URLEncoder.encode (cadenaBusq, "UTF-8");
        url += "&startPage=" + startPage;
        url += "&wskey=" + this.apiKey;
        
        // Execute Europeana API request
        String jSON = this.getJSONResult (url);
        
        // Workaround to Bug in Europeana JSON response: quotes not escaped
        StringBuffer buf = new StringBuffer();
        BufferedReader inJson = new BufferedReader (new StringReader (jSON));
        String jsonLine = inJson.readLine();
        while (jsonLine != null) {
            int iSep = jsonLine.indexOf ("\": \"");
            if (iSep < 0) {
                buf.append (jsonLine);
            } else {
                boolean end = false;
                while ((!jsonLine.endsWith ("\"") && !jsonLine.endsWith ("\","))
                            || jsonLine.endsWith ("\": \"")) {
                    String nextLine = inJson.readLine();
                    end = (nextLine == null);
                    if (!end)  jsonLine += nextLine;
                }
                
                buf.append (jsonLine.substring (0, iSep));
                buf.append ("\": \"");
                int iLastQuote = jsonLine.lastIndexOf ("\"");
                String fieldValue = jsonLine.substring (iSep + 4, iLastQuote);
                if (fieldValue.contains ("\"") && !fieldValue.contains ("\\\"")){
                    fieldValue = fieldValue.replace ("\"", "\\\"");
                }
                buf.append (fieldValue);
                buf.append (jsonLine.substring (iLastQuote));
            }
            
            jsonLine = inJson.readLine();
        }
        jSON = buf.toString();
        
        // Namespaces are removed
        jSON = jSON.replace ("europeana:", "");
        jSON = jSON.replace ("enrichment:", "");
        
        return jSON;
    }

    
    /**
     * Gets additional information about an item.
     * 
     * @param item  An Europeana item, as returned by a search.
     * @return returns the XML content as String.
     */
    public String getSRWRecordAsString (EuropeanaItem item)
            throws IOException
    {
        String res = null;

        if (item != null) {
            String url = item.getSRWURL();
            if (url != null) {    
                // If URL contains querystring then the apikey is added like a new parameter
                if (url.indexOf ('?') != -1)
                    url += "&wskey=" + this.apiKey;
                // Otherwise, the apikey is the complete querystring 
                else
                    url += "?wskey=" + this.apiKey;
                
                // Call the url
                log.fine ("Call to Europeana API: " + url);
                res = http.getURLContent (url);
            }
        }
        
        return res;
    }
    
    private String getJSONResult (String url)
            throws IOException
    {
        log.fine ("Call to Europeana API: " + url);
        String res = http.getURLContent (url);
        return res;
    }

    
    /**
     * Returns the Europeana API URI for JSON calls. 
     */
    public String getEuropeanaUri ()
    {
        return europeanaUri;
    }

    /**
     * Modifies the Europeana API URI for JSON calls. The default value
     * points to the 
     */
    public void setEuropeanaUri (String europeanaUri)
    {
        this.europeanaUri = europeanaUri;
    }
    
}
