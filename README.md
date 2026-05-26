# 📋 Smart Online Certification Exam Analyzer

A Java console application that reads student exam responses from a file, grades them against an answer key, displays results, generates reports, and identifies failed students.

📌 Features

- Reads and validates student responses from a text file
- Grades each student against a 25-question answer key
- Displays score and correct count for every student
- Saves a formatted exam report to a `.txt` file
- Creates and restores a backup of all records
- Shows exam statistics (highest score, average, students below 50%)
- Sorts students by score (highest to lowest)
- Saves a separate file listing all failed students


🗂️ Project Structure

```
ExamAnalyzer/
├── ExamAnalyzer.java       # Main source file
├── responses.txt           # Input file with student answers
├── exam_report.txt         # Generated: full results report
├── exam_backup.dat         # Generated: pipe-delimited backup
└── failed_students.txt     # Generated: list of students who scored below 50%
```

 2. Prepare Input File

Create a file named `responses.txt` in the same directory. Each line should have a student ID and their 25-character answer string (A/B/C/D only), separated by a space:

```
S001 ABDCACBDABCDDACBBACDABCCA
S002 ABCDABCDABCDABCDABCDABCDA
S003 AACCBDBDABCDDACBBACDABCCA
```


 📄 Input Format

| Field       | Description                              | Example                     |
|-------------|------------------------------------------|-----------------------------|
| Student ID  | Any alphanumeric identifier              | `S001`                      |
| Answers     | Exactly 25 characters, only A/B/C/D     | `ABDCACBDABCDDACBBACDABCCA` |

Lines that are blank, wrongly formatted, have the wrong length, or contain invalid characters are **skipped with a warning**.


📊 Output Files

| File                  | Contents                                         |
|-----------------------|--------------------------------------------------|
| `exam_report.txt`     | Formatted table of all students and scores       |
| `exam_backup.dat`     | Pipe-delimited backup for all graded records     |
| `failed_students.txt` | List of students who scored below 50%            |


🔑 Answer Key

```
ABDCACBDABCDDACBBACDABCCA
```
*(25 questions — positions 1 through 25)*


📈 Statistics Shown

🏆 Highest score
📊 Average score
❌ Number of students scoring below 50%


🛠️ Built With

- **Java** (Standard Edition)
- `java.io` — BufferedReader, PrintWriter, FileWriter, FileReader


👤 Author

> Submitted as a programming assessment project.  
> Feel free to fork, modify, or build on top of it.
