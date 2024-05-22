package namedEntities;

import java.util.List;

public class PERSON extends NamedEntity{
    private String name;

    public PERSON(String name, List<String> List) {
        super(List);
        this.name = name;
    }

    public String getName(){
        return name;
    }

    public void print(){
        System.out.println(name + ":" + amount);
    }
}