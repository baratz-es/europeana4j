package com.digibis.europeana4j.adv;

import com.digibis.europeana4j.EuropeanaConnection;
import com.digibis.europeana4j.EuropeanaQuery;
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

    public String getQueryUrl(EuropeanaConnection connection) throws UnsupportedEncodingException {
        return getQueryUrl(connection, EuropeanaQuery.DEFAULT_OFFSET);
    }

    public String getQueryUrl(EuropeanaConnection connection, long offset) throws UnsupportedEncodingException {
        return getQueryUrl(connection, 12, offset);
    }

    public String getQueryUrl(EuropeanaConnection connection, long limit, long offset) throws UnsupportedEncodingException {
        String seachTerms = this.sreachTerms.toString();
        StringBuilder url = new StringBuilder();
        url.append(connection.getEuropeanaUri()).append("?query=").append(URLEncoder.encode(seachTerms, "UTF-8"));
        url.append("&rows=").append(limit);
        //given the fact that normal programmers use 0 as default offset, we make a check
        if (offset<=0) {
            offset = 1;
        }
        url.append("&start=").append(offset);
        url.append("&wskey=").append(connection.getApiKey());
        //System.err.println(url);
        return url.toString();
    }

}
