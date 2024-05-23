package namedEntities;

import java.util.List;

public class LOCATION extends NamedEntity{
    private float latitud;
    private float longitud;

    public LOCATION(String id, List<String> List, float latitud, float longitud) {
        super(id, List);
        this.latitud = latitud;
        this.longitud = longitud;
    }
    
    public float getLatitud(){
        return latitud;
    }

    public float getLongitud(){
        return longitud;
    }

    public void print(){
        System.out.println("\t" + id + " (" + amount + ")" + ", located at " + "(" + latitud + "," + longitud + ")");
    }
}