/*
 * EuropeanaResults.java - hackaton2011
 * (C) 2011 Digibis S.L.
 */


package com.digibis.europeana4j;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.apache.commons.lang.ArrayUtils;

/**
 * @author Administrador
 */
public class EuropeanaResults
{
    private String link;
    private String description;
    private long totalResults;
    private long startIndex;
    private long itemsPerPage;
    private EuropeanaItem[] items;
    

    public EuropeanaResults ()
    {
    }
    
    /**
     * @return Devuelve el valor de link.
     */
    public String getLink ()
    {
        return link;
    }
    
    /**
     * @param link Nuevo valor para link.
     */
    public void setLink (String link)
    {
        this.link = link;
    }
    
    /**
     * @return Devuelve el valor de description.
     */
    public String getDescription ()
    {
        return description;
    }
    /**
     * @param description Nuevo valor para description.
     */
    public void setDescription (String description)
    {
        this.description = description;
    }
    /**
     * @return Devuelve el valor de totalResults.
     */
    public long getTotalResults ()
    {
        return totalResults;
    }
    /**
     * @param totalResults Nuevo valor para totalResults.
     */
    public void setTotalResults (long totalResults)
    {
        this.totalResults = totalResults;
    }
    /**
     * @return Devuelve el valor de startIndex.
     */
    public long getStartIndex ()
    {
        return startIndex;
    }
    /**
     * @param startIndex Nuevo valor para startIndex.
     */
    public void setStartIndex (long startIndex)
    {
        this.startIndex = startIndex;
    }
    /**
     * @return Devuelve el valor de itemsPerPage.
     */
    public long getItemsPerPage ()
    {
        return itemsPerPage;
    }
    /**
     * @param itemsPerPage Nuevo valor para itemsPerPage.
     */
    public void setItemsPerPage (long itemsPerPage)
    {
        this.itemsPerPage = itemsPerPage;
    }
    /**
     * @return Devuelve el valor de items.
     */
    /*
    public EuropeanaItem[] getItems()
    {
        return (EuropeanaItem[]) items.toArray (new EuropeanaItem[0]);
    }
    */
    
    /**
     * @param items Nuevo valor para items.
     */
    public void setItems (EuropeanaItem[] items)
    {
        this.items = items;
    }
    
    public List getAllItems()
    {
        return (this.items == null? Collections.EMPTY_LIST : Arrays.asList (this.items));
    }
    
    public long getItemCount()
    {
        return (this.items == null? 0 : this.items.length);
    }
    
    public void acumular (EuropeanaResults res2)
    {
        this.items = (EuropeanaItem[]) ArrayUtils.addAll (this.items, res2.items);
    }
}
