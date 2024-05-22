package namedEntities;

import java.util.ArrayList;
import java.util.List;
import java.lang.Object;

// Lista de Topics: POLITICS, SPORTS, ECONOMY, HEALTH, TECHNOLGY, CULTURE, SCIENCE, ENTERTAINMENT, OTHER

public class NamedEntity {
    protected String id;
    protected Integer amount;
    private List<String> Topic;

    public NamedEntity(List<String> List, String id) {
        this.id = id;
        amount = 1;
        Topic = new ArrayList<String>();
        Topic.addAll(List);
    }
    
    public void addAmount(){
        amount++;
    }

    public String getId(){
        return id;
    }

    public Integer getAmount(){
        return amount;
    }

    public List<String> getTopic(){
        return Topic;
    }

    public String getCategory(){
        return this.getClass().getSimpleName();
    }

    public void print(){
        System.out.println(id + ": " + amount);
    }
}
