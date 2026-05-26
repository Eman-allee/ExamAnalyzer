import java.io.*;
public class ExamAnalyzer {

    static final String ANSWER_KEY = "ABDCACBDABCDDACBBACDABCCA";
    static final int MAX_STUDENTS = 100;

    public static void main(String[] args) {

        String[] studentIds      = new String[MAX_STUDENTS];  // e.g. "S001"
        String[] studentAnswers  = new String[MAX_STUDENTS];  // 25-char answer string
        int[]    correctCounts   = new int[MAX_STUDENTS];     // number of correct answers
        double[] percentages     = new double[MAX_STUDENTS];  // percentage score

        System.out.println("===========================================");
        System.out.println("  Smart Online Certification Exam Analyzer");
        System.out.println("===========================================\n");

        int totalStudents = readAndGrade("responses.txt",
                studentIds, studentAnswers,
                correctCounts, percentages);

        if (totalStudents == 0) {
            System.out.println("No valid records found. Exiting.");
            return;
        }


        System.out.println("\n--- All Student Results ---");
        displayResults(studentIds, correctCounts, percentages, totalStudents);

        saveReport("exam_report.txt", studentIds, correctCounts, percentages, totalStudents);
        saveBackup("exam_backup.dat", studentIds, studentAnswers, correctCounts, percentages, totalStudents);

        System.out.println("\n--- Restored Records from Backup ---");
        String[] rIds      = new String[MAX_STUDENTS];
        String[] rAnswers  = new String[MAX_STUDENTS];
        int[]    rCorrect  = new int[MAX_STUDENTS];
        double[] rPercent  = new double[MAX_STUDENTS];
        int restoredCount = restoreBackup("exam_backup.dat", rIds, rAnswers, rCorrect, rPercent);
        displayResults(rIds, rCorrect, rPercent, restoredCount);

        showStatistics(percentages, totalStudents);

        // BONUS: Sort by score (descending) and save failed students
        sortDescending(studentIds, studentAnswers, correctCounts, percentages, totalStudents);
        System.out.println("\n--- Sorted Results (Highest to Lowest) ---");
        displayResults(studentIds, correctCounts, percentages, totalStudents);
        saveFailedStudents("failed_students.txt", studentIds, correctCounts, percentages, totalStudents);

        System.out.println("\nProgram completed successfully.");
    }


    static int readAndGrade(String filename,
                            String[] ids, String[] answers,
                            int[] correct, double[] percent) {
        int count = 0;

        try {
            BufferedReader reader = new BufferedReader(new FileReader(filename));
            String line;
            int lineNum = 0;

            while ((line = reader.readLine()) != null) {
                lineNum++;
                line = line.trim();

                if (line.isEmpty()) continue;           // skip blank lines
                if (count >= MAX_STUDENTS) {
                    System.out.println("WARNING: Reached max student limit (" + MAX_STUDENTS + "). Stopping.");
                    break;
                }


                String[] parts = line.split("\\s+");
                if (parts.length != 2) {
                    System.out.println("WARNING Line " + lineNum + ": wrong format, so skipping -> " + line);
                    continue;
                }

                String id  = parts[0];
                String ans = parts[1].toUpperCase();
                if (ans.length() != 25) {
                    System.out.println("WARNING: " + id + " has " + ans.length() + " chars (need 25), skipping!!!.");
                    continue;
                }

                if (!ans.matches("[ABCD]+")) {
                    System.out.println("WARNING: " + id + " has invalid characters, skipping.");
                    continue;
                }

                int c = gradeAnswers(ans);
                double p = (c / 25.0) * 100.0;

                ids[count]     = id;
                answers[count] = ans;
                correct[count] = c;
                percent[count] = p;

                System.out.printf("Graded: %-10s  Correct: %2d/25  Score: %.1f%%%n", id, c, p);
                count++;
            }

            reader.close();

        } catch (FileNotFoundException e) {
            System.out.println("ERROR: File not found!!! " + filename);
        } catch (IOException e) {
            System.out.println("ERROR: Could not read file!!! " + e.getMessage());
        }

        return count;
    }

    static int gradeAnswers(String studentAnswers) {
        int correct = 0;
        for (int i = 0; i < 25; i++) {
            if (studentAnswers.charAt(i) == ANSWER_KEY.charAt(i)) {
                correct++;
            }
        }
        return correct;
    }


    static void displayResults(String[] ids, int[] correct,
                               double[] percent, int count) {
        for (int i = 0; i < count; i++) {
            System.out.printf("ID: %-10s | Correct: %2d/25 | Score: %.1f%%%n",
                    ids[i], correct[i], percent[i]);
        }
    }

    static void saveReport(String filename, String[] ids,
                           int[] correct, double[] percent, int count) {
        try {
            PrintWriter writer = new PrintWriter(new FileWriter(filename));

            writer.println("===========================================");
            writer.println("             EXAM REPORT");
            writer.println("===========================================");
            writer.printf("%-12s %-12s %-10s%n", "Student ID", "Correct", "Score %");
            writer.println("-------------------------------------------");

            for (int i = 0; i < count; i++) {
                writer.printf("%-12s %-12d %.1f%%%n", ids[i], correct[i], percent[i]);
            }

            writer.println("-------------------------------------------");
            writer.println("Total Students: " + count);
            writer.close();

            System.out.println("\nReport saved to: " + filename);

        } catch (IOException e) {
            System.out.println("ERROR: Could not save report -> " + e.getMessage());
        }
    }


    static void saveBackup(String filename, String[] ids, String[] answers,
                           int[] correct, double[] percent, int count) {
        try {
            PrintWriter writer = new PrintWriter(new FileWriter(filename));

            for (int i = 0; i < count; i++) {
                writer.println(ids[i] + "|" + answers[i] + "|" + correct[i] + "|" + percent[i]);
            }

            writer.close();
            System.out.println("Backup saved to: " + filename);

        } catch (IOException e) {
            System.out.println("ERROR: Could not save backup!" + e.getMessage());
        }
    }


    static int restoreBackup(String filename, String[] ids, String[] answers,
                             int[] correct, double[] percent) {
        int count = 0;

        try {
            BufferedReader reader = new BufferedReader(new FileReader(filename));
            String line;

            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;

                String[] parts = line.split("\\|");   // split by pipe character

                if (parts.length != 4) {
                    System.out.println("WARNING: Skipping bad backup line!!" + line);
                    continue;
                }

                ids[count]     = parts[0];
                answers[count] = parts[1];
                correct[count] = Integer.parseInt(parts[2]);
                percent[count] = Double.parseDouble(parts[3]);
                count++;
            }

            reader.close();

        } catch (FileNotFoundException e) {
            System.out.println("ERROR! Backup file not found!! " + filename);
        } catch (IOException e) {
            System.out.println("ERROR! Could not read backup!! " + e.getMessage());
        } catch (NumberFormatException e) {
            System.out.println("ERROR!Corrupted data in backup file.");
        }

        return count;
    }


    static void showStatistics(double[] percent, int count) {
        double highest = percent[0];
        double total   = 0;
        int    below50 = 0;

        for (int i = 0; i < count; i++) {
            if (percent[i] > highest) {
                highest = percent[i];
            }
            total += percent[i];
            if (percent[i] < 50.0) {
                below50++;
            }
        }

        double average = total / count;

        System.out.println("\n--- Exam Statistics ---");
        System.out.printf("Highest Score : %.1f%%%n", highest);
        System.out.printf("Average Score : %.1f%%%n", average);
        System.out.printf("Below 50%%     : %d student(s)%n", below50);
    }


    // BONUS METHOD: sortDescending

    static void sortDescending(String[] ids, String[] answers,
                               int[] correct, double[] percent, int count) {
        for (int i = 0; i < count - 1; i++) {
            for (int j = 0; j < count - i - 1; j++) {
                if (percent[j] < percent[j + 1]) {
                    // Swap percentages
                    double tempD = percent[j];
                    percent[j]   = percent[j + 1];
                    percent[j + 1] = tempD;

                    // Swap correct counts
                    int tempI  = correct[j];
                    correct[j] = correct[j + 1];
                    correct[j + 1] = tempI;

                    // Swap IDs
                    String tempS = ids[j];
                    ids[j]       = ids[j + 1];
                    ids[j + 1]   = tempS;

                    // Swap answers
                    String tempA  = answers[j];
                    answers[j]    = answers[j + 1];
                    answers[j + 1] = tempA;
                }
            }
        }
    }


    // BONUS METHOD: saveFailedStudents

    static void saveFailedStudents(String filename, String[] ids,
                                   int[] correct, double[] percent, int count) {
        try {
            PrintWriter writer = new PrintWriter(new FileWriter(filename));

            writer.println("--- FAILED STUDENTS (Score below 50%) ---");
            int failCount = 0;

            for (int i = 0; i < count; i++) {
                if (percent[i] < 50.0) {
                    writer.printf("ID: %-10s | Correct: %2d/25 | Score: %.1f%%%n",
                            ids[i], correct[i], percent[i]);
                    failCount++;
                }
            }

            writer.println("\nTotal Failed: " + failCount);
            writer.close();

            System.out.println("Failed students saved to: " + filename);

        } catch (IOException e) {
            System.out.println("ERROR: Could not save failed students!! " + e.getMessage());
        }
    }
}