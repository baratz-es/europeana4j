/*
 * ThumbnailsAccessor.java - europeana4j
 * (C) 2011 Digibis S.L.
 */

package com.digibis.europeana4j;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

import org.apache.commons.lang.StringUtils;


/**
 * A ThumbnailsAccesor is a tool that makes easier the handling of
 * thumbnails of the Europeana items.
 * 
 * @author Andrés Viedma Peláez
 */
public class ThumbnailsAccessor
{
    private final static Logger log = Logger.getLogger (ThumbnailsAccessor.class.getName());
    
    private EuropeanaConnection europeana = new EuropeanaConnection();
    
    
    public ThumbnailsAccessor ()
    {
    }

    public ThumbnailsAccessor (EuropeanaConnection europeana)
    {
        this.europeana = europeana;
    }

    
    public List<EuropeanaItem> copyThumbnails (EuropeanaQuery search, File dir, int maxResults)
            throws IOException
    {
        EuropeanaResults res = europeana.search (search, maxResults);
        
        List<EuropeanaItem> items = res.getAllItems();
        List<EuropeanaItem> itemsOk = new ArrayList<EuropeanaItem> (items.size());
        for (int i=0; i < items.size(); i++) {
            EuropeanaItem item = (EuropeanaItem) items.get(i);
            String id = item.getObjectIdentifier();
            if (!StringUtils.isEmpty (id)) {
                String nombreFich = id + ".jpg";
                File fich = new File (dir, nombreFich);
                FileOutputStream out = new FileOutputStream (fich);
                try {
                    if (i % 10 == 0)  log.info ("Copying thumbnail: " + (i + 1) + " / " + items.size());
                    europeana.writeItemThumbnail (item, out, false);
                    
                } finally {
                    out.close();
                }
                
                fich = new File (dir, nombreFich);
                if (fich.length () < 100) {
                    fich.delete();
                } else if (fich.exists()) {
                    itemsOk.add (item);
                }
            }
        }
        
        log.info ("Copying finished OK, thumbnails generated: " + itemsOk.size());
        return itemsOk;
    }

    
    public List<EuropeanaItem> fillThumbnailURLs (List<EuropeanaItem> items, boolean onlyValid)
    {
        List<EuropeanaItem> res = items;
        if (onlyValid)  res = new ArrayList<EuropeanaItem> (items.size());
        
        for (int i=0; i<items.size(); i++) {
            EuropeanaItem item = (EuropeanaItem) items.get(i);
            String url = this.europeana.getItemThumbnailURL (item, false);
            item.setSavedBestThumbnail (url);
            if (onlyValid && item.hasBestThumbnailSaved())  res.add (item);
        }
        return res;
    }
    
}
