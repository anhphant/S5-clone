import java.io.*;
import java.util.*;
import ttp.Optimisation.Optimisation;
import ttp.TTPInstance;
import ttp.TTPSolution;
import ttp.Utils.Utils;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import ttp.Utils.drawTSP;

public class S5_CLI {
    public static void main(String[] args) {

        if (args.length < 2){
            args = new String[]{"a280_n279_bounded-strongly-corr_01.ttp", "s5.csv"};
        }

        String dir_data = "database/";
        String[] spl = args[0].split("_",2);
//        System.out.println(spl[0]);

        // TTP instance path
        final String inst = args[0];
        
        System.out.println(inst);
        File f = new File(dir_data + spl[0] + "-ttp/" + inst);
        TTPInstance instance = new TTPInstance(f);

        // output file
        final String outputFile;
        if (args.length >= 2)
            outputFile = "output/" + args[1];
        else
            outputFile = null;

        // log file
        final String logFile;
        if (outputFile != null){
            logFile = "output/solutions/" + args[0] + ".log";
        }else{
            logFile = null;
        }
        // runtime limit
        int runtimeLimit = 30*60; // 30mins
        if (args.length >= 3)
            runtimeLimit = Integer.parseInt(args[2]);

        // seed
        int seed = -1;
        if (args.length >=4) {
            seed = Integer.parseInt(args[3]);
        } else {
            seed = (int)(Math.random()*Integer.MAX_VALUE);
        }

        Utils.setRandomNumberSeed(seed);
        Optimisation.setRandomNumberSeed(seed);

        int maxRuntime = runtimeLimit * 1000;

        int[] tour= null;
        long startTime = System.currentTimeMillis();
//        System.out.print(f.getName()+": ");

        TTPSolution newSolution = new TTPSolution(Optimisation.linkernTour(instance.file.getPath(), instance.numberOfNodes+1), new int[instance.numberOfItems]);
        instance.evaluate(newSolution, false);

        ArrayList<Pair<TTPSolution, Long>> logs = new ArrayList<>();

       
        System.out.println("Systemout: " + maxRuntime);

        long minutes_passed = 1;
        long log_interval = 60 * 1000;
//      System.out.println("");
        logs.add(new Pair<>(newSolution, 0L));
        int updateCount = 0;
        int iter = 1;
        long starttime = System.currentTimeMillis();
        long currenttime = starttime;
        for(long lastDuration = 0L; currenttime < (startTime + maxRuntime) - lastDuration * 2D; lastDuration = currenttime - starttime)
        {
           
            starttime = System.currentTimeMillis();
            TTPSolution tempSolution = Optimisation.HT(instance, maxRuntime, true);
            System.out.println("##################Iteration: " + (iter) + " " + "obj: " + tempSolution.objectiveScore + " best_obj: " + newSolution.objectiveScore);
            if(newSolution == null || tempSolution.objectiveScore > newSolution.objectiveScore){
                newSolution = tempSolution;
                updateCount = 0;
            }
            else {
                updateCount++;
                if(updateCount >= 100) break;
            }
            currenttime = System.currentTimeMillis();
           if ((currenttime - startTime) / log_interval >= minutes_passed){
               //logs.add(new Pair<>(newSolution, (currenttime - startTime)));
               minutes_passed += (currenttime - startTime) / log_interval - minutes_passed + 1;
               System.out.println("Time: "+ (currenttime - starttime));
               //newSolution.printFullForCCode();
           }
           iter += 1;
        }
        currenttime = System.currentTimeMillis();
        logs.add(new Pair<>(newSolution, (currenttime - startTime)/1000));
        String results_line = inst + " " + Math.round(newSolution.objectiveScore) + " " + (currenttime - startTime)/1000.0 + " " + newSolution.travelTimeThOP;

        System.out.println(results_line);

        if (outputFile != null) {
//            newSolution.writeResult(outputFile);
            try {
                File file = new File(outputFile);
                if (!file.exists()) file.createNewFile();
                Files.write(Paths.get(outputFile), (results_line+"\n").getBytes(), StandardOpenOption.APPEND);
            } catch (IOException e) {
                e.printStackTrace();

            }
        }

        if (logFile != null){
            BufferedWriter writer = null;
            try {
                writer = new BufferedWriter(new FileWriter(logFile));
                for (Pair<TTPSolution, Long> log : logs) {
                    writer.write(log.y + "\r\n");
                    writer.write(log.x.answer() + "\n");
                }
                writer.flush();
                writer.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

//        newSolution.printFullForCCode();
    }
}
