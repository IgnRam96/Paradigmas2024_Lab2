import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;

import feed.Article;
import utils.Config;
import utils.FeedsData;
import utils.DiccionaryData;
import utils.JSONParser;
import utils.UserInterface;
import namedEntities.heuristics.CapitalizedWordHeuristic;
import namedEntities.NamedEntity;
import namedEntities.UtilsNamedEntities;
import namedEntities.PERSON;
import namedEntities.LOCATION;
import namedEntities.ORGANIZATION;
import namedEntities.OTHER;

public class App {

    public static void main(String[] args) {

        List<FeedsData> feedsDataArray = new ArrayList<>();
        try {
            feedsDataArray = JSONParser.parseJsonFeedsData("src/data/feeds.json");
        } catch (IOException e) {
            e.printStackTrace();
            System.exit(1);
        }

        UserInterface ui = new UserInterface();
        Config config = ui.handleInput(args);
        
        run(config, feedsDataArray);
    }

    private static void addOrIncrease(NamedEntity newNamedEntity,List<NamedEntity> entidadesNombradas){
        Boolean found = false;
        for(NamedEntity entidadNombrada : entidadesNombradas) {
            if(newNamedEntity.equals(entidadNombrada)){
                entidadNombrada.addAmount();
                found = true;
                break;
            } 
        }
        if(!found){
           entidadesNombradas.add(newNamedEntity); 
        }
    }

    private static void run(Config config, List<FeedsData> feedsDataArray) {

        if (feedsDataArray == null || feedsDataArray.size() == 0) {
            System.out.println("No feeds data found");
            return;
        }

        List<Article> allArticles = new ArrayList<>();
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
        if (config.getPrintFeed()) {
            for(Article article : allArticles){
                article.print();
            }
        }

        if (config.getComputeNamedEntities()) {
            // TODO: complete the message with the selected heuristic name
            if(config.getHeuristic().equals("CapitalizedWordHeuristic")) {
                System.out.println("Computing named entities using " + config.getHeuristic());
            } 
            // TODO: compute named entities using the selected heuristic
            List<String> candidatos = new ArrayList<String>();
            for(Article article : allArticles){
                String Concatenado = article.getTitle() + article.getDescription();
                CapitalizedWordHeuristic capitalizedWordHeuristic = new CapitalizedWordHeuristic();
                List<String> heuristica = capitalizedWordHeuristic.extractCandidates(Concatenado);
                candidatos.addAll(heuristica);
            }

            List<DiccionaryData> diccionaryList = new ArrayList<DiccionaryData>();
            try {
                diccionaryList = JSONParser.parseJsonDiccionaryData("src/data/dictionary.json");
            } catch (Exception e) {
                e.printStackTrace();
            }

            List<NamedEntity> entidadesNombradas = new ArrayList<NamedEntity>();
            // Boolean found = false;
            for(String candidato : candidatos){
                for(DiccionaryData dictionaryEntry : diccionaryList){
                    List<String> keywords = dictionaryEntry.getKeywords();
                    for(String keyword : keywords){
                        if(candidato.equals(keyword)){
                            List<String> topics = new ArrayList<String>();
                            if(dictionaryEntry.getTopics().equals(null)){
                                topics.add("OTHER");
                            } else {
                                topics = dictionaryEntry.getTopics();
                            }

                            switch(dictionaryEntry.getCategory()){
                                case "PERSON":
                                    PERSON newNamedEntity = new PERSON(dictionaryEntry.getLabel(), topics);
                                    addOrIncrease(newNamedEntity,entidadesNombradas);
                                    break;
                                case "LOCATION":
                                    LOCATION newNamedEntity1 = new LOCATION(dictionaryEntry.getLabel() ,topics);
                                    addOrIncrease(newNamedEntity1,entidadesNombradas);
                                    break;
                                case "ORGANIZATION":
                                    ORGANIZATION newNamedEntity2 = new ORGANIZATION(dictionaryEntry.getLabel(), topics);
                                    addOrIncrease(newNamedEntity2,entidadesNombradas);
                                    break;
                                default:
                                    OTHER newNamedEntity3 = new OTHER(dictionaryEntry.getLabel(), topics);
                                    addOrIncrease(newNamedEntity3,entidadesNombradas);
                                    break;
                            }   
                        }
                    }
                }
            }

            // TODO: Print stats
            System.out.println("-".repeat(80));
            System.out.println("\nStats: \n");

            UtilsNamedEntities utilsNE = new UtilsNamedEntities();
            HashMap<String,List<NamedEntity>> categorias = new HashMap<String,List<NamedEntity>>();
            
            for (String cat : utilsNE.getCategories()){
                List<NamedEntity> list = new ArrayList<NamedEntity>();
                categorias.put(cat, list);
            }
            
            for(NamedEntity entidadNombrada : entidadesNombradas){
                switch(entidadNombrada.getClass().getSimpleName()){
                    case "PERSON":
                        categorias.get("PERSON").add(entidadNombrada);
                        break;
                    case "LOCATION":
                        categorias.get("LOCATION").add(entidadNombrada);
                        break;
                    case "ORGANIZATION":
                        categorias.get("ORGANIZATION").add(entidadNombrada);
                        break;
                    default:
                        categorias.get("OTHER").add(entidadNombrada);
                        break;
                }
            }
            System.out.println("Category: PERSON");
            for(NamedEntity entidadNombrada : categorias.get("PERSON")){
                entidadNombrada.print();
            }
            
            System.out.println("-".repeat(80));
        }
    }

    // TODO: Maybe relocate this function where it makes more sense
    private static void printHelp(List<FeedsData> feedsDataArray) {
        System.out.println("Usage: make run ARGS=\"[OPTION]\"");
        System.out.println("Options:");
        System.out.println("  -h, --help: Show this help message and exit");
        System.out.println("  -f, --feed <feedKey>:                Fetch and process the feed with");
        System.out.println("                                       the specified key");
        System.out.println("                                       Available feed keys are: ");
        for (FeedsData feedData : feedsDataArray) {
            System.out.println("                                       " + feedData.getLabel());
        }
        System.out.println("  -ne, --named-entity <heuristicName>: Use the specified heuristic to extract");
        System.out.println("                                       named entities");
        System.out.println("                                       Available heuristic names are: ");
        // TODO: Print the available heuristics with the following format
        System.out.println("                                       <name>: <description>");
        System.out.println("  -pf, --print-feed:                   Print the fetched feed");
        System.out.println("  -sf, --stats-format <format>:        Print the stats in the specified format");
        System.out.println("                                       Available formats are: ");
        System.out.println("                                       cat: Category-wise stats");
        System.out.println("                                       topic: Topic-wise stats");
    }

}
