package namedEntities;

import java.util.ArrayList;
import java.util.List;

// Lista de Topics: POLITICS, SPORTS, ECONOMY, HEALTH, TECHNOLGY, CULTURE, SCIENCE, ENTERTAINMENT, OTHER

public class NamedEntity {
    private List<String> Topic;
    protected Integer amount;
    
    public NamedEntity(List<String> List) {
        Topic = new ArrayList<String>();
        Topic.addAll(List);
        amount = 1;
    }
    
    public void addAmount(){
        amount++;
    }

    public Integer getAmount(){
        return amount;
    }

    public List<String> getTopic() {
        return Topic;
    }

    public void print(){
        System.out.println(amount);
    }
}
