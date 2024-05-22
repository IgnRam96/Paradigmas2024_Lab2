package namedEntities;

import java.util.List;

public class PERSON extends NamedEntity{
    // private String name;

    public PERSON(String id, List<String> List) {
        super(List, id);
    }

    // public String getName(){
    //     return name;
    // }

    public void print(){
        System.out.println(id + ": " + amount);
    }
}