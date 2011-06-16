/*
 * PruebaEuropeana.java - hackaton2011
 * (C) 2011 Digibis S.L.
 */


package com.digibis.europeana4j.test;

import java.io.File;
import java.util.List;

import com.digibis.europeana4j.EuropeanaConnection;
import com.digibis.europeana4j.EuropeanaQuery;
import com.digibis.europeana4j.EuropeanaResults;
import com.digibis.europeana4j.ThumbnailsAccessor;
import com.google.gson.Gson;


/**
 * @author Administrador
 */
public class Europeana4jMain
{
    public static void main (String [] args)
    {
        try {
            long ms0 = System.currentTimeMillis();
            
            EuropeanaQuery busq = new EuropeanaQuery();
            busq.setGeneralTerms ("women");
            busq.setType ("IMAGE");
            busq.setProvider ("Hispana");
            EuropeanaConnection europeana = new EuropeanaConnection ("QYLCOXOPNF");
            //EuropeanaResults res = europeana.searchPage (busq, 10);
            EuropeanaResults res = europeana.search (busq, 1000);
//            ThumbnailsAccessor thumber = new ThumbnailsAccessor (europeana);
//            File dir = new File ("C:\\Proj\\Java\\hackaton2011\\test\\thumbs_women");
//            List itemsOk = thumber.copyThumbnails (busq, dir, 1000);
//            System.out.println ("*** Elementos generados: " + itemsOk.size());

            Gson gson = new Gson();
            System.out.println (gson.toJson (res));
            
            long t = System.currentTimeMillis() - ms0;
            System.out.println ("*** OK!: " + (t / 1000d) + " seg.");
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
