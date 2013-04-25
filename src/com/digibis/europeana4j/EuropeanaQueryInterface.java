package com.digibis.europeana4j;

import java.io.UnsupportedEncodingException;

/**
 *
 * @author Cosmin Coman
 */
public interface EuropeanaQueryInterface {

    /**
     * Returns the Europeana search terms query string
     * 
     * @return the searchTerms argument of the url
     */
    public String getSearchTerms();

    /**
     * Returns the full Europeana query url
     * 
     * @param connection
     * @return
     * @throws UnsupportedEncodingException 
     */
    public String getQueryUrl(EuropeanaConnection connection) throws UnsupportedEncodingException;

    /**
     * Returns the full Europeana query url
     * 
     * @param connection
     * @param offset
     * @return
     * @throws UnsupportedEncodingException 
     */
    public String getQueryUrl(EuropeanaConnection connection, long offset) throws UnsupportedEncodingException;
}
