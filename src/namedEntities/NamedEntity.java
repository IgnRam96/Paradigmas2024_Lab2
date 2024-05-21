package namedEntities;

import java.util.ArrayList;
import java.util.List;

// Lista de Topics: POLITICS, SPORTS, ECONOMY, HEALTH, TECHNOLGY, CULTURE, SCIENCE, ENTERTAINMENT, OTHER

public class NamedEntity {
    private List<String> Topic;
    private Integer amount;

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

    // public void print(){
    //     System.out.println("Category: " + title);
    //     System.out.println("Description: " + description);
    //     System.out.println("Publication Date: " + pubDate);
    //     System.out.println("Link: " + url);
    //     System.out.println("************************************");
    // }
}

// class PERSON extends NamedEntity{
//         private String name;

//         public PERSON(String name, List<String> List) {
//             super(List);
//             this.name = name;
//         }

//         public String getName(){
//             return name;
//         }
// }

// class LOCATION extends NamedEntity{
//         private String place;

//         public LOCATION(String place, List<String> List) {
//             super(List);
//             this.place = place;
//         }
        
//         public String getPlace(){
//             return place;
//         }
// }

// class ORGANIZATION extends NamedEntity{
//         private String orgName;

//         public ORGANIZATION(String orgName, List<String> List) {
//             super(List);
//             this.orgName = orgName;
//         }

//         public String getOrgName(){
//             return orgName;
//         }
// }

// class OTHER extends NamedEntity{
//         private String description;

//         public OTHER(String description, List<String> List) {
//             super(List);
//             this.description = description;
//         }

//         public String getDescription(){
//             return description;
//         }
// }
