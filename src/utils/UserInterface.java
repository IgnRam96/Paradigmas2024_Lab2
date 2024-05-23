package utils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class UserInterface {

    private HashMap<String, String> optionDict;

    private List<Option> options;

    public UserInterface() {
        options = new ArrayList<Option>();
        options.add(new Option("-h", "--help", 0));
        options.add(new Option("-f", "--feed", 1));
        options.add(new Option("-ne", "--named-entity", 1));
        options.add(new Option("-pf", "--print-feed", 0));
        options.add(new Option("-sf", "--stats-format", 1));

        optionDict = new HashMap<String, String>();
    }

    public Config handleInput(String[] args) {
        for (Integer i = 0; i < args.length; i++) {
            for (Option option : options) {
                if (option.getName().equals(args[i]) || option.getLongName().equals(args[i])) {
                    if (option.getnumValues() == 0) {
                        optionDict.put(option.getName(), null);
                    } else {
                        if (i + 1 < args.length && !args[i + 1].startsWith("-")) {
                            optionDict.put(option.getName(), args[i + 1]);
                            if (option.getName().equals("-f") && i+2 < args.length && !args[i + 2].startsWith("-")){
                                optionDict.put("-f2", args[i+2]); // HARDCODEADO
                            }
                            i++;
                        } else {
                            if (option.getName().equals("-sf")) {
                                optionDict.put(option.getName(), "cat");
                            } else if (option.getName().equals("-ne")){
                                optionDict.put(option.getName(), null);
                            } else if (option.getName().equals("-f")){
                                optionDict.put(option.getName(), "lmgral");
                                optionDict.put("-f2", "lmnoti");
                                // Aca podriamos agregar los de p12 pero como andan mal no los pongo, se supone q van aca.
                            } else {
                                System.out.println("Invalid inputs");
                                System.exit(1);
                            }
                        }
                    }
                }
            }
        }

        Boolean printFeed = optionDict.containsKey("-pf");
        Boolean computeNamedEntities = optionDict.containsKey("-ne");
        
        String heuristic = optionDict.get("-ne");
        
        List<String> feedKey = new ArrayList<>();
        feedKey.add(optionDict.get("-f"));
        
        if (optionDict.containsKey("-f2")){
            feedKey.add(optionDict.get("-f2"));
        }

        String sf = optionDict.get("-sf");
        
        if (computeNamedEntities){
            if (heuristic == null) {
                computeNamedEntities = false;
                printFeed = true;
            }
        }
        
        if (optionDict.containsKey("-sf")){
            if (sf == null) {
                return new Config(printFeed, computeNamedEntities, feedKey, heuristic, "cat");
            } else if ((sf.equals("cat"))){
                return new Config(printFeed, computeNamedEntities, feedKey, heuristic, "cat");
            } else if (sf.equals("topic")){
                return new Config(printFeed, computeNamedEntities, feedKey, heuristic, "topic");
            } else {
                System.out.println("Invalid inputs");
                System.exit(1);
                return null;
            }
        } else {
            return new Config(printFeed, computeNamedEntities, feedKey, heuristic, null);
        }
    }
}