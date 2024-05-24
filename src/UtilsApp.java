import java.util.List;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;

import feed.Article;

import namedEntities.LOCATION;
import namedEntities.NamedEntity;
import namedEntities.ORGANIZATION;
import namedEntities.OTHER;
import namedEntities.PERSON;
import namedEntities.UtilsNamedEntities;

import utils.Config;
import utils.DiccionaryData;
import utils.FeedsData;
import utils.JSONParser;

@SuppressWarnings("unchecked")

public class UtilsApp {
    private List<Article> allArticles;

    public UtilsApp() {
        allArticles = new ArrayList<>();
    }

    public void buildArticles(Config config, List<FeedsData> feedsDataArray){
        System.out.println("Printing feed(s) ");
        Boolean found = false;
        for (FeedsData feedData : feedsDataArray){
            for (Integer i = 0; i < config.getFeedKey().size(); i++) {
                if (feedData.getLabel().equals(config.getFeedKey().get(i))) {
                        System.out.println("Fetching feed " + feedData.getLabel());
                    try {
                        String feedXML = feed.FeedParser.fetchFeed(feedData.getUrl());
                        List<Article> articles = feed.FeedParser.parseXML(feedXML);
                        allArticles.addAll(articles);
                        found = true;
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }
        }
        if (!found) {
            System.out.println("Feed key not found");
        }
    }

    public void printArticles(Config config, List<FeedsData> feedsDataArray){
        if (config.getPrintFeed()) {
            for(Article article : allArticles){
                article.print();
            }
        }
    }

    public List<NamedEntity> computedNamedEntities(Config config, List<FeedsData> feedsDataArray){
        List<NamedEntity> entidadesNombradas = new ArrayList<NamedEntity>();
        
        if (config.getComputeNamedEntities()) {
            UtilsNamedEntities listUtils = new UtilsNamedEntities();

            List<String> candidatos = new ArrayList<String>();
            if(listUtils.getHeuristics().contains(config.getHeuristic())){
                int index = listUtils.getHeuristics().indexOf(config.getHeuristic());
                String classPath = "namedEntities.heuristics." + listUtils.getHeuristics().get(index);
                try{
                    Class<?> clazz = Class.forName(classPath);
                    for(Article article : allArticles){
                        Object instance = clazz.getDeclaredConstructor().newInstance();
                        Method heuristicMethod = clazz.getMethod("extractCandidates", String.class);
                        String Concatenado = article.getTitle() + article.getDescription();
                        Object result = heuristicMethod.invoke(instance, Concatenado);
                        if(result instanceof List<?>){
                            candidatos.addAll((List<String>)result);
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            List<DiccionaryData> diccionaryList = new ArrayList<DiccionaryData>();
            try {
                diccionaryList = JSONParser.parseJsonDiccionaryData("src/data/dictionary.json");
            } catch (Exception e) {
                e.printStackTrace();
            }

            for(String candidato : candidatos){
                Integer aux;
                Boolean inDictionary = false;
                for(DiccionaryData dictionaryEntry : diccionaryList){
                    List<String> keywords = dictionaryEntry.getKeywords();
                    for(String keyword : keywords){
                        if(keyword.equals(candidato)){
                            inDictionary = true;
                            break;
                        }
                    }
                    
                    if(inDictionary){
                        aux = isInListNamedEntity(dictionaryEntry.getLabel(), entidadesNombradas, "ANY");
                        if(!aux.equals(-1) && dictionaryEntry.getCategory().equals(entidadesNombradas.get(aux).getClass().getSimpleName())) {
                            entidadesNombradas.get(aux).addAmount();
                            break;
                        } else {
                            List<String> topics = new ArrayList<String>();
                            boolean unknownTopics = false;
                            for(String topic : dictionaryEntry.getTopics()){
                                if(listUtils.getTopics().contains(topic)){
                                    topics.add(topic);
                                } else {
                                    unknownTopics = true;
                                }
                            }
                            if(unknownTopics && !topics.contains("OTHER")){
                                topics.add("OTHER");
                            }
                            
                            if(dictionaryEntry.getTopics().equals(null)){
                                topics.add("OTHER");
                            }
                            switch(dictionaryEntry.getCategory()){
                                case "PERSON":
                                    entidadesNombradas.add(new PERSON(dictionaryEntry.getLabel(), topics, 0));
                                    break;
                                case "LOCATION":
                                    entidadesNombradas.add(new LOCATION(dictionaryEntry.getLabel() ,topics, 0, 0));
                                    break;
                                case "ORGANIZATION":
                                    entidadesNombradas.add(new ORGANIZATION(dictionaryEntry.getLabel(), topics, ""));
                                    break;
                                default:
                                    entidadesNombradas.add(new OTHER(dictionaryEntry.getLabel(), topics));
                                    break;
                            }  
                        }
                        break;
                    }
                }
                if(!inDictionary){
                    aux = isInListNamedEntity(candidato, entidadesNombradas, "OTHER");
                    if(aux.equals(-1)){
                        entidadesNombradas.add(new OTHER(candidato, List.of("OTHER")));
                    } else {
                        entidadesNombradas.get(aux).addAmount();
                    }
                }
            }
        }

        return entidadesNombradas;
    }

    public void printStats(Config config, List<NamedEntity> entidadesNombradas){
        if (config.getStatsFormat() != null) { 
            if (config.getStatsFormat().equals("cat")) {
                System.out.println("-".repeat(80));
                System.out.println("Stats format: " + config.getStatsFormat());
        
                UtilsNamedEntities utilsNE = new UtilsNamedEntities();
                HashMap<String,List<NamedEntity>> categorias = new HashMap<String,List<NamedEntity>>();
                
                for (String cat : utilsNE.getCategories()){
                    List<NamedEntity> list = new ArrayList<NamedEntity>();
                    categorias.put(cat, list);
                }
                
                for(NamedEntity entidadNombrada : entidadesNombradas){
                    categorias.get(entidadNombrada.getClass().getSimpleName()).add(entidadNombrada);
                    // switch(entidadNombrada.getClass().getSimpleName()){
                    //     case "PERSON":
                    //         categorias.get("PERSON").add(entidadNombrada);
                    //         break;
                    //     case "LOCATION":
                    //         categorias.get("LOCATION").add(entidadNombrada);
                    //         break;
                    //     case "ORGANIZATION":
                    //         categorias.get("ORGANIZATION").add(entidadNombrada);
                    //         break;
                    //     default:
                    //         categorias.get("OTHER").add(entidadNombrada);
                    //         break;
                    // }
                }
                
                for (String cat : utilsNE.getCategories()){
                    System.out.println("Category: " + cat);
                    for(NamedEntity entidadNombrada : categorias.get(cat)){
                        entidadNombrada.print();
                    }
                    System.out.println("-".repeat(80));
                }    
            } else if (config.getStatsFormat().equals("topic")) {
                System.out.println("-".repeat(80));
                System.out.println("Stats format: " + config.getStatsFormat());
                
                UtilsNamedEntities utils = new UtilsNamedEntities();
                HashMap<String,List<NamedEntity>> topics = new HashMap<String,List<NamedEntity>>();
                
                for (String topic : utils.getTopics()){
                    List<NamedEntity> lista = new ArrayList<NamedEntity>();
                    topics.put(topic, lista);
                }
                for(NamedEntity entidadNombrada : entidadesNombradas){
                    for (Integer i = 0; i < entidadNombrada.getTopic().size() ; i++){
                        topics.get(entidadNombrada.getTopic().get(i)).add(entidadNombrada);
                        // switch(entidadNombrada.getTopic().get(i)){
                        //     case "POLITICS":
                        //         topics.get("POLITICS").add(entidadNombrada);
                        //         break;
                        //     case "SPORTS":
                        //         topics.get("SPORTS").add(entidadNombrada);
                        //         break;
                        //     case "ECONOMY":
                        //         topics.get("ECONOMY").add(entidadNombrada);
                        //         break;
                        //     case "HEALTH":
                        //         topics.get("HEALTH").add(entidadNombrada);
                        //         break;
                        //     case "TECHNOLOGY":
                        //         topics.get("TECHNOLOGY").add(entidadNombrada);
                        //         break;
                        //     case "CULTURE":
                        //         topics.get("CULTURE").add(entidadNombrada);
                        //         break;
                        //     case "SCIENCE":
                        //         topics.get("SCIENCE").add(entidadNombrada);
                        //         break;
                        //     case "ENTERTAINMENT":
                        //         topics.get("ENTERTAINMENT").add(entidadNombrada);
                        //         break;
                        //     default:
                        //         topics.get("OTHER").add(entidadNombrada);
                        //         break;
                        // }
                    }
                }
                for (String topic : utils.getTopics()){
                    System.out.println("Topic: " + topic);
                    for(NamedEntity entidadNombrada : topics.get(topic)){
                        entidadNombrada.print();
                    }
                    System.out.println("-".repeat(80));
                } 
            } 
        }
    }

    private static Integer isInListNamedEntity(String id, List<NamedEntity> namedEntities, String cat){
        for(NamedEntity namedEntity : namedEntities){
            if(namedEntity.getId().equals(id) && (namedEntity.getClass().getSimpleName().equals(cat) || cat.equals("ANY"))){
                return namedEntities.indexOf(namedEntity);
            }
        }
        return -1;
    }
}
