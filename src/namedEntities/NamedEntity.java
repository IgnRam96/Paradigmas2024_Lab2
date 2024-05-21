package namedEntities;

import java.util.List;

// Lista de Topics: POLITICS, SPORTS, ECONOMY, HEALTH, TECHNOLGY, CULTURE, SCIENCE, ENTERTAINMENT, OTHER

public class NamedEntity {
    private List<String> Topic;

    public NamedEntity(List<String> List) {
        Topic.addAll(List);
    }

    public List<String> getTopic() {
        return Topic;
    }
}

class PERSON extends NamedEntity{
    private String name;

    public PERSON(String name, List<String> List) {
        super(List);
        this.name = name;
    }
}

class LOCATION extends NamedEntity{
    private String place;

    public LOCATION(String place, List<String> List) {
        super(List);
        this.place = place;
    }
    
}

class ORGANIZATION extends NamedEntity{
    private String orgName;

    public ORGANIZATION(String orgName, List<String> List) {
        super(List);
        this.orgName = orgName;
    }
}

class OTHER extends NamedEntity{
    private String description;

    public OTHER(String description, List<String> List) {
        super(List);
        this.description = description;
    }
}