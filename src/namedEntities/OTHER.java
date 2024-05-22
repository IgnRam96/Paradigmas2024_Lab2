package namedEntities;

import java.util.List;

public class OTHER extends NamedEntity{
    // private String description;

    public OTHER(String id, List<String> List) {
        super(List, id);
    }

    // public String getDescription(){
    //     return id;
    // }

    public void print(){
        System.out.println(id + ": " + amount);
    }
}