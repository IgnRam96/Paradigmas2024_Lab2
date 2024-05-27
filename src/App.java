import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import javax.tools.DocumentationTool.Location;

import utils.Config;
import utils.FeedsData;
import utils.JSONParser;
import utils.UserInterface;
import namedEntities.NamedEntity;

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
        Config config = ui.handleInput(args, feedsDataArray);
        
        run(config, feedsDataArray);
    }

    private static void run(Config config, List<FeedsData> feedsDataArray) {

        if(config.getPrintHelp()){
            UtilsApp utilsApp = new UtilsApp();
            utilsApp.printHelp(feedsDataArray);
        } else {
            if (feedsDataArray == null || feedsDataArray.size() == 0) {
                System.out.println("No feeds data found");
                return;
            }
    
            UtilsApp utilsApp = new UtilsApp();
            utilsApp.buildArticles(config, feedsDataArray);
            utilsApp.printArticles(config, feedsDataArray);
    
    
            List<NamedEntity> entidadesNombradas = new ArrayList<NamedEntity>();
            entidadesNombradas = utilsApp.computedNamedEntities(config, feedsDataArray);
            // Estrella, añadimos latitud y longitud a las provincias de Argentina  
            if (entidadesNombradas != null && config.getComputeNamedEntities()) {
                LatYLong latYLong = new LatYLong();
                latYLong.extractCandidates(entidadesNombradas);
            }
            // Printeamos Stats
            if (entidadesNombradas != null && config.getComputeNamedEntities()) {
                utilsApp.printStats(config, entidadesNombradas);
            }
        }
    }
}
