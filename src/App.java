import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import feed.Article;
import utils.Config;
import utils.FeedsData;
import utils.DiccionaryData;
import utils.JSONParser;
import utils.UserInterface;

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

    private static void run(Config config, List<FeedsData> feedsDataArray) {

        if (feedsDataArray == null || feedsDataArray.size() == 0) {
            System.out.println("No feeds data found");
            return;
        }

        List<Article> allArticles = new ArrayList<>();
        if (config.getPrintFeed()) {
            System.out.println("Printing feed(s) ");
            Boolean found = false;
            for (FeedsData feedData : feedsDataArray){
                if (feedData.getLabel().equals(config.getFeedKey())) {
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
            if (!found) {
                System.out.println("Feed key not found");
            }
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
            // List<String> candidatos = new ArrayList<String>();
            // for(Article article : allArticles){
            //     String Concatenado = article.getTitle() + article.getDescription();
            //     candidatos = CapitalizedWordHeuristic(Concatenado);
            // }
            try {
                List<DiccionaryData> diccionaryList = JSONParser.parseJsonDiccionaryData("src/data/dictionary.json");
            } catch (Exception e) {
                e.printStackTrace();
            }

            // List<namedEntities>
            // for(String candidato : candidatos){
                
            // }

            // TODO: Print stats
            System.out.println("\nStats: ");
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
