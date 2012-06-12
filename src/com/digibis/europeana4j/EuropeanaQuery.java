/*
 * EuropeanaQuery.java - europeana4j
 * (C) 2011 Digibis S.L.
 */

package com.digibis.europeana4j;


/**
 * The EuropeanaQuery is an encapsulated query to a EuropeanaConnection
 * object.
 * 
 * @author Andres Viedma Pelaez
 */
public class EuropeanaQuery
{
    private String wholeSubQuery;
    
    private String generalTerms;
    private String provider;
    private String dataProvider;
    private String notProvider;
    private String notDataProvider;
    private String creator;
    private String title;
    private String date;
    private String subject;
    private String type;
    private String country;
    private String language;
    
    /**
     * Creates an empry query.
     */
    public EuropeanaQuery ()
    {
    }

    /**
     * Creates a query with a query string.
     */
    public EuropeanaQuery (String query)
    {
        this.wholeSubQuery = query;
    }

    /**
     * Restricts by a subquery (a whole subquery with operators and fields is allowed)
     */
    public void setWholeSubQuery (String cadenaLibre)
    {
        this.wholeSubQuery = cadenaLibre;
    }
    public String getWholeSubQuery ()
    {
        return wholeSubQuery;
    }

    /**
     * Restricts by general terms, to be searched in every field.
     */
    public void setGeneralTerms (String terminosTodosCampos)
    {
        this.generalTerms = terminosTodosCampos;
    }
    public String getGeneralTerms ()
    {
        return generalTerms;
    }


    /**
     * Restricts by provider.
     */
    public void setProvider (String provider)
    {
        this.provider = provider;
    }
    public String getProvider ()
    {
        return provider;
    }

    
    /**
     * Restricts by data provider.
     */
    public void setDataProvider (String dataProvider)
    {
        this.dataProvider = dataProvider;
    }
    public String getDataProvider ()
    {
        return dataProvider;
    }

    /**
     * Restricts by creator.
     */
    public void setCreator (String creator)
    {
        this.creator = creator;
    }
    public String getCreator ()
    {
        return creator;
    }

    /**
     * Restricts by title.
     */
    public void setTitle (String title)
    {
        this.title = title;
    }
    public String getTitle ()
    {
        return title;
    }

    /**
     * Restricts by date.
     */
    public void setDate (String date)
    {
        this.date = date;
    }
    public String getDate ()
    {
        return date;
    }

    /**
     * Restricts by subject.
     */
    public void setSubject (String subject)
    {
        this.subject = subject;
    }

    public String getSubject ()
    {
        return subject;
    }
    
    /**
     * Restricts by type.
     */
    public void setType (String type)
    {
        this.type = type;
    }
    public String getType ()
    {
        return type;
    }

    /**
     * Restricts by provider country.
     */
    public void setCountry(String country) {
        this.country = country;
    }
    public String getCountry() {
		return country;
	}

    /**
     * Restricts by provider language.
     */
    public void setLanguage(String language) {
        this.language = language;
    }
	public String getLanguage() {
		return language;
	}

    /**
     * Returns the Europeana query string.
     */
    public String getQueryString()
    {
        StringBuffer buf = new StringBuffer();

        if(this.wholeSubQuery!=null && this.wholeSubQuery.trim ().length ()>0){
            buf.append (this.wholeSubQuery);
        }
        this.addBusquedaCampo (buf, "text", this.generalTerms);
        this.addBusquedaCampo (buf, "creator", this.creator);
        this.addBusquedaCampo (buf, "title", this.title);
        this.addBusquedaCampo (buf, "date", this.date);
        this.addBusquedaCampo (buf, "subject", this.subject);
        this.addBusquedaCampo (buf, "TYPE", this.type);
        this.addBusquedaCampo (buf, "DATA_PROVIDER", this.dataProvider, false, true);
        this.addBusquedaCampo (buf, "PROVIDER", this.provider, false, true);
        this.addBusquedaCampo (buf, "DATA_PROVIDER", this.notDataProvider, true, true);
        this.addBusquedaCampo (buf, "PROVIDER", this.notProvider, true, true);
        this.addBusquedaCampo (buf, "COUNTRY", this.country, false, true);
        this.addBusquedaCampo (buf, "LANGUAGE", this.language, false, true);
        
        return buf.toString();
    }
    
    private void addBusquedaCampo (StringBuffer buf, String campo, String valor)
    {
        this.addBusquedaCampo (buf, campo, valor, false, false);
    }
    private void addBusquedaCampo (StringBuffer buf, String campo, String valor, boolean not, boolean forzarComillas)
    {
        if (valor == null)  return;
        
        valor = valor.trim();
        if (valor.length() == 0)  return;

        if (not) {
            buf.append (" NOT ");
        } else if (buf.length() > 0) {
            buf.append (" AND ");
        }
        
        if (campo != null) {
            buf.append (campo);
            buf.append (": ");
        }
        
        buf.append ("(");
        
        if (forzarComillas && !valor.startsWith ("\"")) {
            buf.append ("\"");
            buf.append (valor);
            buf.append ("\"");
        } else {
            buf.append (valor);
        }
        buf.append (")");
    }


    /**
     * Restricts by provider negatively (not this provider).
     */
    public void setNotProvider (String notProvider)
    {
        this.notProvider = notProvider;
    }
    public String getNotProvider ()
    {
        return notProvider;
    }


    /**
     * Restricts by data provider negatively (not this data provider).
     */
    public void setNotDataProvider (String notDataProvider)
    {
        this.notDataProvider = notDataProvider;
    }
    public String getNotDataProvider ()
    {
        return notDataProvider;
    }
    
}
