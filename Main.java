import com.sun.net.httpserver.*;//have to change
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

public class Main {
    public static void main(String[] args) throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        server.createContext("/calculate", exchange -> {
            exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
            exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "POST, OPTIONS");
            exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "*");
            if (exchange.getRequestMethod().equalsIgnoreCase("OPTIONS")) {
                exchange.sendResponseHeaders(200, -1);
                exchange.close();
                return;
            }
            try {
                String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                String[] p = body.split(",");
                int countryChoice = Integer.parseInt(p[0].trim());
                int late30 = Integer.parseInt(p[1].trim());
                int late60 = Integer.parseInt(p[2].trim());
                int late90 = Integer.parseInt(p[3].trim());
                int derogatory = Integer.parseInt(p[4].trim());
                int numCreditCards = Integer.parseInt(p[5].trim());
                double cardBalance = Double.parseDouble(p[6].trim());
                double cardLimit = Double.parseDouble(p[7].trim());
                double loanRemaining = Double.parseDouble(p[8].trim());
                double loanOriginal = Double.parseDouble(p[9].trim());
                double oldestMonths = Double.parseDouble(p[10].trim());
                double avgMonths = Double.parseDouble(p[11].trim());
                int inquiries12m = Integer.parseInt(p[12].trim());
                int newestMonths = Integer.parseInt(p[13].trim());

                int hasCards = (numCreditCards > 0) ? 1 : 0;
                int hasLoan = (loanOriginal > 0 || loanRemaining > 0) ? 1 : 0;
                int recencyPenalty = 0;
                if (newestMonths < 6) recencyPenalty = 12;
                else if (newestMonths < 12) recencyPenalty = 5;

                String countryName = "United States";
                int ficoMin=300, ficoMax=850, expMin=300, expMax=850, tuMin=300, tuMax=850, eqMin=300, eqMax=850;
                switch (countryChoice) {
                    case 2: countryName="India"; tuMin=300; tuMax=900; eqMin=300; eqMax=900; break;
                    case 3: countryName="Canada"; tuMin=300; tuMax=900; eqMin=300; eqMax=900; break;
                    case 4: countryName="United Kingdom"; expMin=0; expMax=999; break;
                    case 5: countryName="Australia"; eqMin=0; eqMax=1200; break;
                    default: countryName="United States"; break;
                }

                // Same conditional logic as YOUR new main()
                int ficoScore = -1, experianScore = -1, transunionScore = -1, equifaxScore = -1;
                if (countryChoice == 1) {
                    ficoScore = (int) creditsource.fico(late30,late60,late90,derogatory,numCreditCards,cardBalance,cardLimit,loanRemaining,loanOriginal,oldestMonths,avgMonths,hasCards,hasLoan,inquiries12m,recencyPenalty,ficoMin,ficoMax);
                } else if (countryChoice == 2 || countryChoice == 3) {
                    transunionScore = (int) creditsource.transunion(late30,late60,late90,derogatory,numCreditCards,cardBalance,cardLimit,loanRemaining,loanOriginal,oldestMonths,avgMonths,hasCards,hasLoan,inquiries12m,recencyPenalty,tuMin,tuMax);
                    equifaxScore = (int) creditsource.equifax(late30,late60,late90,derogatory,numCreditCards,cardBalance,cardLimit,loanRemaining,loanOriginal,oldestMonths,avgMonths,hasCards,hasLoan,inquiries12m,recencyPenalty,eqMin,eqMax);
                } else if (countryChoice == 4) {
                    experianScore = (int) creditsource.experian(late30,late60,late90,derogatory,numCreditCards,cardBalance,cardLimit,loanRemaining,loanOriginal,oldestMonths,avgMonths,hasCards,hasLoan,inquiries12m,recencyPenalty,expMin,expMax);
                    ficoScore = (int) creditsource.fico(late30,late60,late90,derogatory,numCreditCards,cardBalance,cardLimit,loanRemaining,loanOriginal,oldestMonths,avgMonths,hasCards,hasLoan,inquiries12m,recencyPenalty,ficoMin,ficoMax);
                } else if (countryChoice == 5) {
                    equifaxScore = (int) creditsource.equifax(late30,late60,late90,derogatory,numCreditCards,cardBalance,cardLimit,loanRemaining,loanOriginal,oldestMonths,avgMonths,hasCards,hasLoan,inquiries12m,recencyPenalty,eqMin,eqMax);
                    ficoScore = (int) creditsource.fico(late30,late60,late90,derogatory,numCreditCards,cardBalance,cardLimit,loanRemaining,loanOriginal,oldestMonths,avgMonths,hasCards,hasLoan,inquiries12m,recencyPenalty,ficoMin,ficoMax);
                }

                String json = String.format(
                    "{\"country\":\"%s\",\"countryChoice\":%d,\"fico\":%d,\"experian\":%d,\"transunion\":%d,\"equifax\":%d,\"ficoMin\":%d,\"ficoMax\":%d,\"expMin\":%d,\"expMax\":%d,\"tuMin\":%d,\"tuMax\":%d,\"eqMin\":%d,\"eqMax\":%d}",
                    countryName, countryChoice, ficoScore, experianScore, transunionScore, equifaxScore,
                    ficoMin,ficoMax,expMin,expMax,tuMin,tuMax,eqMin,eqMax
                );
                byte[] res = json.getBytes(StandardCharsets.UTF_8);
                exchange.getResponseHeaders().add("Content-Type", "application/json");
                exchange.sendResponseHeaders(200, res.length);
                exchange.getResponseBody().write(res);
            } catch (Exception e) {
                e.printStackTrace();
                String err = "{\"error\":\"" + e.getMessage() + "\"}";
                byte[] res = err.getBytes(StandardCharsets.UTF_8);
                exchange.sendResponseHeaders(500, res.length);
                exchange.getResponseBody().write(res);
            }
            exchange.close();
        });
        server.setExecutor(null);
        server.start();
        System.out.println("Backend running on http://localhost:8080/calculate");
    }
}
