package namedEntities;

import java.util.List;

public class ORGANIZATION extends NamedEntity{
    // private String orgName;

    public ORGANIZATION(String id, List<String> List) {
        super(List, id);
    }

    // public String getOrgName(){
    //     return orgName;
    // }

    public void print(){
        System.out.println(id + ": " + amount);
    }
}