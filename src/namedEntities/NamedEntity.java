package namedEntities;

import java.util.List;

// superclase NamedEntity

public class NamedEntity {
}

//subclase Categories

class Categories extends NamedEntity{
}

class PERSON extends Categories{
    private String name;

    public PERSON(String name) {
        this.name = name;
    }
}

class LOCATION extends Categories{
    private String place;

    public LOCATION(String place, String lat, String lon) {
        this.place = place;
    }
    
}

class ORGANIZATION extends Categories{
    private String orgName;

    public ORGANIZATION(String orgName) {
        this.orgName = orgName;
    }
}

class OTHER extends Categories{
    private String description;

    public OTHER(String description) {
        this.description = description;
    }
}

//subclase Topics

class Topics extends NamedEntity{
    public List<String> POLITICS;
    public List<String> SPORTS;
    public List<String> ECONOMY;
    public List<String> HEALTH;
    public List<String> TECHNOLGY;
    public List<String> CULTURE;
    public List<String> SCIENCE;
    public List<String> ENTERTAINMENT;
    public List<String> OTHER;
}
