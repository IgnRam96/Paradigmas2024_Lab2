package namedEntities;

import java.util.List;

public class LOCATION extends NamedEntity{
    // private String place;

    public LOCATION(String id, List<String> List) {
        super(List, id);
    }
    
    // public String getPlace(){
    //     return place;
    // }

    public void print(){
        System.out.println(id + ": " + amount);
    }
}