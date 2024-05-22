package namedEntities;

import java.util.List;

public class OTHER extends NamedEntity{
    private String description;

    public OTHER(String description, List<String> List) {
        super(List);
        this.description = description;
    }

    public String getDescription(){
        return description;
    }

    public void print(){
        System.out.println(description + ":" + amount);
    }
}