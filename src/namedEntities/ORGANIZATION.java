package namedEntities;

import java.util.List;

public class ORGANIZATION extends NamedEntity{
    private String orgName;

    public ORGANIZATION(String orgName, List<String> List) {
        super(List);
        this.orgName = orgName;
    }

    public String getOrgName(){
        return orgName;
    }

    public void print(){
        System.out.println(orgName + ":" + amount);
    }
}