/*
 * EuropeanaConnection.java - europeana4j
 * (C) 2011 Digibis S.L.
 */

package com.digibis.europeana4j;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.StringReader;
import java.net.URLEncoder;
import java.util.logging.Logger;

import org.apache.commons.httpclient.DefaultHttpMethodRetryHandler;
import org.apache.commons.httpclient.Header;
import org.apache.commons.httpclient.HttpClient;
import org.apache.commons.httpclient.HttpException;
import org.apache.commons.httpclient.methods.GetMethod;
import org.apache.commons.httpclient.methods.PostMethod;
import org.apache.commons.httpclient.params.HttpMethodParams;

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
    
    private static final int REINTENTOS_CONEXION = 3;
    private static final int TIMEOUT_CONNECTION = 40000;
    private static final int PETICION_CORRECTA_INICIO = 200;    
    private static final int PETICION_CORRECTA_FIN = 299;    

    private String apiKey;
    private String europeanaUri = "http://api.europeana.eu/api/opensearch.json";
    private HttpClient httpClient = null;

    
    public EuropeanaConnection (String apiKey)
    {
        this.apiKey = apiKey;
    }
    
    public EuropeanaConnection()
    {
    }
    
    public EuropeanaResults search (EuropeanaQuery search, long maxResults)
            throws HttpException, IOException
    {
        int pag = 1;
        EuropeanaResults res = this.searchPage (search, pag);
        while ((res.getItemCount() < maxResults) && (res.getItemCount() < res.getTotalResults())) {
            pag++;
            EuropeanaResults res2 = this.searchPage (search, pag);
            res.acumular (res2);
        }
        return res;
    }
    
    public EuropeanaResults searchPage (EuropeanaQuery search, long startPage)
            throws HttpException, IOException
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
                fieldValue = fieldValue.replace ("\"", "\\\"");
                buf.append (fieldValue);
                buf.append (jsonLine.substring (iLastQuote));
            }
            
            jsonLine = inJson.readLine();
        }
        jSON = buf.toString();
        
        // Namespaces are removed
        jSON = jSON.replace ("europeana:", "");
        jSON = jSON.replace ("enrichment:", "");

        // Load results object from JSON
        Gson gson = new Gson();
        EuropeanaResults res = (EuropeanaResults) gson.fromJson (jSON, EuropeanaResults.class);
        
        return res;
    }
    
    /**
     * Realiza una búsqueda en Europeana con los términos y clave pasados
     * @param terminos
     * @param claveEuropeana
     * @return
     * @throws HttpException
     * @throws IOException
     */
    private String getJSONResult (String url)
            throws HttpException, IOException
    {
        String retorno = null;
        
        log.fine ("Call to Europeana API: " + url);

        //Se configuran los parámetros http, reintentos, timeout, etc..
        HttpClient client = this.getHttpClient (REINTENTOS_CONEXION, TIMEOUT_CONNECTION);
        
        PostMethod consulta = new PostMethod(url);
        client.executeMethod (consulta);

        //Y por último, sólo se dejará importar la imagen si efectivamente la petición
        //ha devuelto un 2xx de correcto
        if(consulta.getStatusCode ()>= PETICION_CORRECTA_INICIO && consulta.getStatusCode ()<=PETICION_CORRECTA_FIN){
            retorno = consulta.getResponseBodyAsString ();
        }
        consulta.releaseConnection();
            
        return retorno;
    }

    
    public boolean writeURLContent (String url, OutputStream out)
        throws HttpException, IOException
    {
        return writeURLContent (url, out, null);
    }
    
    public boolean writeURLContent (String url, OutputStream out, String tipoMime)
            throws HttpException, IOException
    {
        HttpClient client = this.getHttpClient (REINTENTOS_CONEXION, TIMEOUT_CONNECTION);
        GetMethod consulta = new GetMethod (url);
        client.executeMethod (consulta);
        
        Header tipoMimeHead = consulta.getResponseHeader ("Content-Type");
        String tipoMimeResp = "";
        if (tipoMimeHead != null)  tipoMimeResp = tipoMimeHead.getValue();
        
        if (consulta.getStatusCode ()>= PETICION_CORRECTA_INICIO && consulta.getStatusCode ()<=PETICION_CORRECTA_FIN
                && ((tipoMime == null) || ((tipoMimeResp != null) && tipoMimeResp.contains (tipoMime)))) {
            InputStream in = consulta.getResponseBodyAsStream();
            
            // Copy input stream to output stream
            byte[] b = new byte [4 * 1024];
            int read;
            while ((read = in.read(b)) != -1) {
                out.write(b, 0, read);
            }
            
            consulta.releaseConnection();
            return true;
        } else {
            return false;
        }
    }
    
    private boolean silentWriteURLContent (String url, OutputStream out, String mimeType)
    {
        try {
            return this.writeURLContent (url, out, mimeType);
            
        } catch (Exception e) {
            return false;
        }
    }
    
    public boolean writeItemThumbnail (EuropeanaItem item, OutputStream out, boolean useTypeThumb)
            throws HttpException, IOException
    {
        String mime = "image";
        boolean bOk = this.silentWriteURLContent (item.getThumbnailURL(), out, mime);
        if (!bOk)  bOk = this.silentWriteURLContent (item.getOriginalThumbnailURL(), out, mime);
        if (!bOk && useTypeThumb)
            return this.writeURLContent (item.getOriginalThumbnailURL(), out, mime);
        else
            return bOk;
    }
    
    public String getItemThumbnailURL (EuropeanaItem item, boolean useTypeThumb)
    {
        String mime = "image";
        OutputStream out = new OutputStream() {
            @Override
            public void write (int b)
                    throws IOException
            {
            }
        };
        
        boolean bOk = this.silentWriteURLContent (item.getThumbnailURL(), out, mime);
        if (bOk)  return item.getThumbnailURL();
        
        bOk = this.silentWriteURLContent (item.getOriginalThumbnailURL(), out, mime);
        if (bOk)  return item.getOriginalThumbnailURL();

        return (useTypeThumb? item.getThumbnailOrTypeURL() : null);
    }

    /**
     * Configura los parámetros de la conexión HTTP
     * @param client
     * @param reintentosConexion
     * @param timeoutConexion
     * @return
     */
    private HttpClient getHttpClient (int reintentosConexion, int timeoutConexion)
    {
        if (this.httpClient == null) {
            HttpClient client = new HttpClient();
            
            //Se configura el número de reintentos
            client.getParams().setParameter(HttpMethodParams.RETRY_HANDLER, 
                    new DefaultHttpMethodRetryHandler(reintentosConexion, false));
            
            //Se comprueban las propiedades proxy del sistema. Si están rellenas, se rellena
            String proxyHost = System.getProperty ("http.proxyHost");
            if ((proxyHost != null) && (proxyHost.length() > 0)){
                String proxyPortSrt = System.getProperty ("http.proxyPort");
                if (proxyPortSrt == null)  proxyPortSrt = "8080";
                int proxyPort = Integer.parseInt (proxyPortSrt);
                
                client.getHostConfiguration().setProxy (proxyHost, proxyPort);                        
            }
    
            //Se configura el timeout de la conexion. Primero se intenta asignar los parámetros
            //pasados. Si están vacíos, se pone el parámetro por defecto
            boolean bTimeout = false;
            String connectTimeOut = System.getProperty ("sun.net.client.defaultConnectTimeout");
            if ((connectTimeOut != null) && (connectTimeOut.length() > 0)){
                client.getParams().setIntParameter ("sun.net.client.defaultConnectTimeout",Integer.parseInt (connectTimeOut));
                bTimeout = true;
            }
            String readTimeOut = System.getProperty ("sun.net.client.defaultReadTimeout");
            if ((readTimeOut != null) && (readTimeOut.length() > 0)){
                client.getParams().setIntParameter ("sun.net.client.defaultReadTimeout",Integer.parseInt (readTimeOut));
                bTimeout = true;
            }
            if (!bTimeout){
                client.getParams().setIntParameter (HttpMethodParams.SO_TIMEOUT,timeoutConexion);            
            }
            
            this.httpClient = client;
        }
        return this.httpClient;
    }

    public String getEuropeanaUri ()
    {
        return europeanaUri;
    }

    public void setEuropeanaUri (String europeanaUri)
    {
        this.europeanaUri = europeanaUri;
    }
    
}
