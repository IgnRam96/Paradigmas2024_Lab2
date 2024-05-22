package namedEntities;

import java.util.List;

public class LOCATION extends NamedEntity{
    private String place;

    public LOCATION(String place, List<String> List) {
        super(List);
        this.place = place;
    }
    
    public String getPlace(){
        return place;
    }

    public void print(){
        System.out.println(place + ":" + amount);
    }
}