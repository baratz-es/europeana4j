package com.digibis.europeana4j.adv;

import com.digibis.europeana4j.EuropeanaConnection;
import com.digibis.europeana4j.EuropeanaQueryInterface;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;

/**
 * This class is used to work with EuropeanaSearchTerm
 * 
 * @author Cosmin Coman
 */
public class EuropeanaComplexQuery implements EuropeanaQueryInterface {
    
    EuropeanaSearchTerm sreachTerms = null;
    
    /**
     * Returns the Europeana search terms query string
     * 
     * @return the searchTerms argument of the url
     */
    public EuropeanaComplexQuery(EuropeanaSearchTerm sreachTerms) {
        this.sreachTerms = sreachTerms;
    }
    
    public String getSearchTerms() {
        return sreachTerms.toString();
    }

    /**
     * Returns the full Europeana query url
     * 
     * @param connection
     * @return
     * @throws UnsupportedEncodingException 
     */
    public String getQueryUrl(EuropeanaConnection connection) throws UnsupportedEncodingException {
        return getQueryUrl(connection, 1);
    }

    /**
     * Returns the full Europeana query url
     * 
     * @param connection
     * @param offset
     * @return
     * @throws UnsupportedEncodingException 
     */
    public String getQueryUrl(EuropeanaConnection connection, long offset) throws UnsupportedEncodingException {
        String terms = this.sreachTerms.toString();
        StringBuilder url = new StringBuilder();
        url.append(connection.getEuropeanaUri()).append("?searchTerms=").append(URLEncoder.encode(terms, "UTF-8"));
        url.append("&startPage=").append(offset);
        url.append("&wskey=").append(connection.getApiKey());
        //System.err.println(url);
        return url.toString();
    }

}
