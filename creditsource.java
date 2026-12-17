//package creditsource;

import java.util.Scanner;

public class creditsource {// add other countries and make link for offline website

    private static void printSubscores(String bureauName, double p, double o, double h, double m, double n, double weightedIndex, int numCreditCards) {
        System.out.println("\n--- " + bureauName + " Category Breakdown (0 to 100) ---");
        System.out.printf("  Payment History (P)  : %.1f / 100%n", p);
        System.out.printf("  Amounts Owed (O)     : %.1f / 100 (Cards: %d)%n", o, numCreditCards);
        System.out.printf("  History Length (H)   : %.1f / 100%n", h);
        System.out.printf("  Credit Mix (M)       : %.1f / 100%n", m);
        System.out.printf("  New Credit (N)       : %.1f / 100%n", n);
        System.out.printf("  Weighted Index (W)   : %.2f / 100%n", weightedIndex);
    }

    // Maps a 0-100 weighted index onto [minScore, maxScore]
    private static long mapToScale(double weightedIndex, int minScore, int maxScore) {
        double scaled = minScore + ((weightedIndex / 100.0) * (maxScore - minScore));
        return Math.round(scaled);
    }

    public static double fico(
            int late30, int late60, int late90, int derogatory,
            int numCreditCards, double cardBalance, double cardLimit, double loanRemaining, double loanOriginal,
            double oldestMonths, double avgMonths,
            int hasCards, int hasLoan,
            int inquiries12m, int recencyPenalty,
            int minScore, int maxScore) {

        // FICO subscore equations (P, O, H, M, N)
        double p = Math.max(0.0, 100.0 - (35.0 * late30) - (55.0 * late60) - (75.0 * late90) - (85.0 * derogatory));

        double u = (cardLimit > 0.0) ? Math.max(0.0, 100.0 - ((cardBalance / cardLimit) * 100.0)) : 55.0;
        double l = (loanOriginal > 0.0) ? Math.max(0.0, 100.0 - ((loanRemaining / loanOriginal) * 25.0)) : 75.0;
        double o = (0.75 * u) + (0.25 * l);

        double h = ((Math.min(oldestMonths, 96.0) / 96.0) * 50.0) + ((Math.min(avgMonths, 72.0) / 72.0) * 50.0);
        double m = 30.0 + (32.5 * (hasCards + hasLoan));
        double n = Math.max(0.0, 100.0 - (7.0 * inquiries12m) - recencyPenalty);

        // FICO weights: P=35%, O=30%, H=15%, M=10%, N=10%
        double weightedIndex = (0.35 * p) + (0.30 * o) + (0.15 * h) + (0.10 * m) + (0.10 * n);
        printSubscores("FICO", p, o, h, m, n, weightedIndex, numCreditCards);

        return mapToScale(weightedIndex, minScore, maxScore);
    }

    public static double experian(
            int late30, int late60, int late90, int derogatory,
            int numCreditCards, double cardBalance, double cardLimit, double loanRemaining, double loanOriginal,
            double oldestMonths, double avgMonths,
            int hasCards, int hasLoan,
            int inquiries12m, int recencyPenalty,
            int minScore, int maxScore) {

        // Experian subscore equations (slightly heavier late-payment & revolving balance weight)
        double p = Math.max(0.0, 100.0 - (38.0 * late30) - (58.0 * late60) - (78.0 * late90) - (88.0 * derogatory));

        double u = (cardLimit > 0.0) ? Math.max(0.0, 100.0 - ((cardBalance / cardLimit) * 100.0)) : 55.0;
        double l = (loanOriginal > 0.0) ? Math.max(0.0, 100.0 - ((loanRemaining / loanOriginal) * 25.0)) : 75.0;
        double o = (0.80 * u) + (0.20 * l);

        double h = ((Math.min(oldestMonths, 96.0) / 96.0) * 50.0) + ((Math.min(avgMonths, 72.0) / 72.0) * 50.0);
        double m = 30.0 + (32.5 * (hasCards + hasLoan));
        double n = Math.max(0.0, 100.0 - (6.0 * inquiries12m) - recencyPenalty);

        // Experian weights: P=36%, O=29%, H=15%, M=10%, N=10%
        double weightedIndex = (0.36 * p) + (0.29 * o) + (0.15 * h) + (0.10 * m) + (0.10 * n);
        printSubscores("Experian", p, o, h, m, n, weightedIndex, numCreditCards);

        return mapToScale(weightedIndex, minScore, maxScore);
    }

    public static double transunion(
            int late30, int late60, int late90, int derogatory,
            int numCreditCards, double cardBalance, double cardLimit, double loanRemaining, double loanOriginal,
            double oldestMonths, double avgMonths,
            int hasCards, int hasLoan,
            int inquiries12m, int recencyPenalty,
            int minScore, int maxScore) {

        // TransUnion / CIBIL subscore equations (stronger credit-mix spread)
        double p = Math.max(0.0, 100.0 - (35.0 * late30) - (55.0 * late60) - (75.0 * late90) - (85.0 * derogatory));

        double u = (cardLimit > 0.0) ? Math.max(0.0, 100.0 - ((cardBalance / cardLimit) * 100.0)) : 55.0;
        double l = (loanOriginal > 0.0) ? Math.max(0.0, 100.0 - ((loanRemaining / loanOriginal) * 25.0)) : 75.0;
        double o = (0.70 * u) + (0.30 * l);

        double h = ((Math.min(oldestMonths, 96.0) / 96.0) * 50.0) + ((Math.min(avgMonths, 72.0) / 72.0) * 50.0);
        double m = 25.0 + (35.0 * (hasCards + hasLoan));
        double n = Math.max(0.0, 100.0 - (7.0 * inquiries12m) - recencyPenalty);

        // TransUnion weights: P=35%, O=25%, H=15%, M=15%, N=10%
        double weightedIndex = (0.35 * p) + (0.25 * o) + (0.15 * h) + (0.15 * m) + (0.10 * n);
        printSubscores("TransUnion", p, o, h, m, n, weightedIndex, numCreditCards);

        return mapToScale(weightedIndex, minScore, maxScore);
    }

    public static double equifax(
            int late30, int late60, int late90, int derogatory,
            int numCreditCards, double cardBalance, double cardLimit, double loanRemaining, double loanOriginal,
            double oldestMonths, double avgMonths,
            int hasCards, int hasLoan,
            int inquiries12m, int recencyPenalty,
            int minScore, int maxScore) {

        // Equifax subscore equations (stronger recent inquiry penalty)
        double p = Math.max(0.0, 100.0 - (35.0 * late30) - (55.0 * late60) - (75.0 * late90) - (85.0 * derogatory));

        double u = (cardLimit > 0.0) ? Math.max(0.0, 100.0 - ((cardBalance / cardLimit) * 100.0)) : 55.0;
        double l = (loanOriginal > 0.0) ? Math.max(0.0, 100.0 - ((loanRemaining / loanOriginal) * 25.0)) : 75.0;
        double o = (0.75 * u) + (0.25 * l);

        double h = ((Math.min(oldestMonths, 96.0) / 96.0) * 50.0) + ((Math.min(avgMonths, 72.0) / 72.0) * 50.0);
        double m = 30.0 + (32.5 * (hasCards + hasLoan));
        double n = Math.max(0.0, 100.0 - (8.0 * inquiries12m) - recencyPenalty);

        // Equifax weights: P=35%, O=25%, H=15%, M=10%, N=15%
        double weightedIndex = (0.35 * p) + (0.25 * o) + (0.15 * h) + (0.10 * m) + (0.15 * n);
        printSubscores("Equifax", p, o, h, m, n, weightedIndex, numCreditCards);

        return mapToScale(weightedIndex, minScore, maxScore);
    }

    public static void main(String[] args) {
        System.out.println("============================================================");
        System.out.println("  Multi-Bureau & Multi-Country Credit Score Calculator");
        System.out.println("============================================================");
        Scanner sc = new Scanner(System.in);

        // --- Country Selection First ---
        System.out.println("\nSelect Country:");
        System.out.println("  1. United States (300 - 850)");
        System.out.println("  2. India         (300 - 900)");
        System.out.println("  3. Canada        (300 - 900)");
        System.out.println("  4. United King.  (0 - 999 Experian / 300 - 850 FICO)");
        System.out.println("  5. Australia     (0 - 1200 Equifax CCR / 300 - 850 FICO)");
        System.out.print("Enter country choice (1-5): ");
        int countryChoice = sc.nextInt();

        String countryName;
        int ficoMin = 300, ficoMax = 850;
        int expMin = 300, expMax = 850;
        int tuMin = 300, tuMax = 850;
        int eqMin = 300, eqMax = 850;

        switch (countryChoice) {
            case 2:
                countryName = "India";
                tuMin = 300; tuMax = 900;
                eqMin = 300; eqMax = 900;
                break;
            case 3:
                countryName = "Canada";
                tuMin = 300; tuMax = 900;
                eqMin = 300; eqMax = 900;
                break;
            case 4:
                countryName = "United Kingdom";
                expMin = 0; expMax = 999;
                break;
            case 5:
                countryName = "Australia";
                eqMin = 0; eqMax = 1200;
                break;
            case 1:
            default:
                countryName = "United States";
                break;
        }

        System.out.println("\nSelected Country: " + countryName);

        // --- Payment History Inputs ---
        System.out.println("\n[1/4] Payment History");
        System.out.println("  - 30-day late: payments reported 30–59 days past due.");
        System.out.print("    Enter count: ");
        int late30 = sc.nextInt();

        System.out.println("  - 60-day late: payments reported 60–89 days past due.");
        System.out.print("    Enter count: ");
        int late60 = sc.nextInt();

        System.out.println("  - 90+ day late: payments reported 90 or more days past due.");
        System.out.print("    Enter count: ");
        int late90 = sc.nextInt();

        System.out.println("  - Major derogatory mark: severe negative events (bankruptcy, charge-off, foreclosure, or collections).");
        System.out.print("    Enter (1 = Yes, 0 = No): ");
        int derogatory = sc.nextInt();

        // --- Amounts Owed Inputs (Per-Card Balance & Limit) ---
        System.out.println("\n[2/4] Amounts Owed (Credit Cards & Installment Loans)");
        System.out.print("  Number of credit cards you currently have: ");
        int numCreditCards = sc.nextInt();
        if (numCreditCards < 0) {
            numCreditCards = 0;
        }

        double cardBalance = 0.0;
        double cardLimit = 0.0;

        for (int i = 1; i <= numCreditCards; i++) {
            System.out.println("  -- Card #" + i + " --");
            System.out.print("    Current balance (money owed): ");
            cardBalance += sc.nextDouble();
            System.out.print("    Credit limit (max borrowable amount): ");
            cardLimit += sc.nextDouble();
        }

        int hasCards = (numCreditCards > 0) ? 1 : 0;

        System.out.println("  - Installment loans: fixed-payment loans (auto, student, or personal loans).");
        System.out.print("    Remaining loan balance (0 if none): ");
        double loanRemaining = sc.nextDouble();
        System.out.print("    Original loan amount (0 if none): ");
        double loanOriginal = sc.nextDouble();

        int hasLoan = (loanOriginal > 0.0 || loanRemaining > 0.0) ? 1 : 0;

        // --- Length of History Inputs ---
        System.out.println("\n[3/4] Length of Credit History");
        System.out.print("  Oldest credit account age (in months): ");
        double oldestMonths = sc.nextDouble();

        System.out.print("  Total number of credit accounts: ");
        int totalAccounts = sc.nextInt();
        if (totalAccounts < 0) {
            totalAccounts = 0;
        }

        double totalAccountAgeMonths = 0.0;
        for (int i = 1; i <= totalAccounts; i++) {
            System.out.print("    Account #" + i + " age (in months): ");
            totalAccountAgeMonths += sc.nextDouble();
        }

        double avgMonths = (totalAccounts > 0) ? (totalAccountAgeMonths / totalAccounts) : 0.0;
        System.out.printf("  -> Calculated average account age: %.1f months%n", avgMonths);

        // --- New Credit Inputs ---
        System.out.println("\n[4/4] New Credit");
        System.out.println("  - Hard inquiries: lender credit checks (\"hard pulls\") from credit applications in the past 12 months.");
        System.out.print("    Enter count: ");
        int inquiries12m = sc.nextInt();

        System.out.print("  Newest credit account age (in months): ");
        int newestMonths = sc.nextInt();

        int recencyPenalty = 0;
        if (newestMonths < 6) {
            recencyPenalty = 12;
        } else if (newestMonths < 12) {
            recencyPenalty = 5;
        }

        System.out.println("\n============================================================");
        System.out.println("  Results for " + countryName);

        if (countryChoice == 1) {
            double ficoScore = fico(
                    late30, late60, late90, derogatory,
                    numCreditCards, cardBalance, cardLimit, loanRemaining, loanOriginal,
                    oldestMonths, avgMonths, hasCards, hasLoan, inquiries12m, recencyPenalty,
                    ficoMin, ficoMax
            );
            System.out.printf("    FICO       (%d-%d) : %d%n", ficoMin, ficoMax, (int) ficoScore);
        } else if (countryChoice == 2 || countryChoice == 3) {
            double transunionScore = transunion(
                    late30, late60, late90, derogatory,
                    numCreditCards, cardBalance, cardLimit, loanRemaining, loanOriginal,
                    oldestMonths, avgMonths, hasCards, hasLoan, inquiries12m, recencyPenalty,
                    tuMin, tuMax
            );
            double equifaxScore = equifax(
                    late30, late60, late90, derogatory,
                    numCreditCards, cardBalance, cardLimit, loanRemaining, loanOriginal,
                    oldestMonths, avgMonths, hasCards, hasLoan, inquiries12m, recencyPenalty,
                    eqMin, eqMax
            );
            System.out.printf("    TransUnion (%d-%d) : %d%n", tuMin, tuMax, (int) transunionScore);
            System.out.printf("    Equifax    (%d-%d) : %d%n", eqMin, eqMax, (int) equifaxScore);
        } else if (countryChoice == 4) {
            double experianScore = experian(
                    late30, late60, late90, derogatory,
                    numCreditCards, cardBalance, cardLimit, loanRemaining, loanOriginal,
                    oldestMonths, avgMonths, hasCards, hasLoan, inquiries12m, recencyPenalty,
                    expMin, expMax
            );
            double ficoScore = fico(
                    late30, late60, late90, derogatory,
                    numCreditCards, cardBalance, cardLimit, loanRemaining, loanOriginal,
                    oldestMonths, avgMonths, hasCards, hasLoan, inquiries12m, recencyPenalty,
                    ficoMin, ficoMax
            );
            System.out.printf("    Experian   (%d-%d) : %d%n", expMin, expMax, (int) experianScore);
            System.out.printf("    FICO       (%d-%d) : %d%n", ficoMin, ficoMax, (int) ficoScore);
        } else if (countryChoice == 5) {
            double equifaxScore = equifax(
                    late30, late60, late90, derogatory,
                    numCreditCards, cardBalance, cardLimit, loanRemaining, loanOriginal,
                    oldestMonths, avgMonths, hasCards, hasLoan, inquiries12m, recencyPenalty,
                    eqMin, eqMax
            );
            double ficoScore = fico(
                    late30, late60, late90, derogatory,
                    numCreditCards, cardBalance, cardLimit, loanRemaining, loanOriginal,
                    oldestMonths, avgMonths, hasCards, hasLoan, inquiries12m, recencyPenalty,
                    ficoMin, ficoMax
            );
            System.out.printf("    Equifax    (%d-%d) : %d%n", eqMin, eqMax, (int) equifaxScore);
            System.out.printf("    FICO       (%d-%d) : %d%n", ficoMin, ficoMax, (int) ficoScore);
        }

        System.out.println("============================================================");
        sc.close();
    }
}
