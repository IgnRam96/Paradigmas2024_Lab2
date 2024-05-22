package namedEntities;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;


public class UtilsNamedEntities {

    private List<String> Topics;
    private List<String> Categories;

    public UtilsNamedEntities() {
        Topics = new ArrayList<String>();
        Topics = Arrays.asList("POLITICS", "SPORTS", "ECONOMY", "HEALTH", "TECHNOLGY", "CULTURE", "SCIENCE", "ENTERTAINMENT", "OTHER");
        Categories = new ArrayList<String>();
        Categories = Arrays.asList("PERSON", "LOCATION", "ORGANIZATION", "OTHER");
    }
    
    public List<String> getTopics() {
        return Topics;
    }

    public List<String> getCategories() {
        return Categories;
    }
    
}