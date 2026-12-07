# 207-VocabularyApp
A Java Swing vocabulary learning application

### Team Members
- Zihan Chen
- Maria Sidorovych
- Edvart Kjoell
---

## Project Description
### Domain
Desktop vocabulary learning application designed to help students expand their vocabulary and improve their long-term retention of unfamiliar words. Learners can discover word definitions, save vocabulary to a personal library, study using interactive flashcards, and assess their understanding through multiple-choice quizzes.

A key feature of the app is its learning analytics dashboard, which uses saved vocabulary and quiz results to provide insights into a learner's progress. The application tracks quiz performance over time, calculates learning statistics, and visualizes improvements through graphs and charts. This allows learners to better understand their strengths, identify areas for improvement, and monitor their vocabulary development. The goal is to provide a complete learning experience that combines vocabulary discovery, active recall, assessment, and progress analysis.

---
## User Stories
### User Story 1: Discover and Save Vocabulary

As a vocabulary learner, I want to search for unfamiliar words and save their definitions so I can build my personal vocabulary library.

### User Story 2: Flashcard Study

As a vocabulary learner, I want to study saved words using interactive flashcards so I can improve my ability to recall their meanings.

### User Story 3: Vocabulary Quiz

As a vocabulary learner, I want to complete multiple-choice quizzes using my saved words so I can assess my understanding and see my results.

### User Story 4: Learning Analytics & Insights

As a vocabulary learner, I want to view statistics, progress trends, and personalized insights based on my saved words and quiz results so I can understand how my vocabulary knowledge is improving.

---
## Use Cases
### Use Case 1: Discover and Save Vocabulary
Main success scenario:
- The learner opens the vocabulary discovery screen.
- The learner enters a word.
- The application displays its definition and available vocabulary information.
- The learner chooses to save the word.
- The application adds the word to the learner's vocabulary library.
- The application confirms that the word was saved.

### Use Case 2: Flashcard Study
Main success scenario:
- The learner opens the flashcard study screen.
- The application displays a vocabulary word.
- The learner attempts to recall its meaning.
- The learner reveals the definition.
- The learner moves to the next flashcard.
- The session continues until the learner finishes or exits.
  
### Use Case 3: Vocabulary Quiz
**Actor:** Vocabulary learner.  
**Precondition:** The learner has at least 4 saved words.  
**Trigger:** The learner starts a vocabulary quiz.  
**Success outcome:** The learner answers every question, sees whether each answer was correct and their final score,
and the result is saved for the learning analytics. The saved words are not changed.

#### Main Flow
1.	The system loads the learner's saved words.
2.	The system builds a set of multiple-choice questions, each with one word and several possible definitions, only one of which is correct.
3.	The system presents the first question.
4.	The learner selects an answer.
5.	The system indicates whether the answer was correct and updates the running score.
6.	The learner continues to the next question. Steps 3 to 6 repeat until all questions are answered.
7.	The system displays the final score.
8.	The system saves the quiz result (score, number of questions, and date and time).

#### Extensions
- At step 1, if the learner has fewer than 4 saved words, the system tells them to save at least 4 words before taking a quiz, and no quiz starts.
- At step 1, if the saved words can't be loaded, the system says so and the learner can start the quiz again to retry.
- At step 2, if the learner asks for more questions than they have saved words, the system makes one question per saved word.
- At step 8, if the result can't be saved, the system still shows the final score and tells the learner the result wasn't recorded.


### Use Case 4: Learning Analytics & Insights
Main success scenario:
- The learner opens the Learning Analytics Dashboard.
- The application retrieves saved vocabulary and completed quiz results.
- The application calculates vocabulary totals, overall accuracy, and quiz performance over time.
- The application displays the calculated statistics and progress visualizations.
- The application generates an insight based on the learner's performance.
- The learner reviews their progress and identifies areas for improvement.

---
## Minimal Viable Product (MVP)
| Team Member | MVP Use Case |
|-------------|--------------|
| Maria Sidorovych| UC1 — Discover and Save Vocabulary
| Zihan Chen | UC2 — Flashcard Study
| Edvart Kjoell | UC3 — Vocabulary Quiz
| Maria Sidorovych | UC4 — Adaptive Review
---
## Entities
### Entity 1
**Word** - Represents a word and the meaning of it 

### Entity 2
**Deck** - Represents a deck of flashcards (primarily a place to store words and operate them as a collection)
### Entity 3
**Quiz Result** - Represents the result from a quiz. 
(Add additional entities as needed.)
---
## API Usage
**API Name:** Free Dictionary API

**Documentation:** [(https://dictionaryapi.dev/)]

**How it is used in the program:** The application will retrieve word definitions and available supplementary vocabulary information from the Free Dictionary API. The retrieved information will allow learners to discover unfamiliar words and save them for later study. Saved vocabulary will be reusable in flashcard sessions, quizzes, and adaptive review.

### Data Persistence
The application is planned to use local JSON files to save and retrieve:
- Saved vocabulary words
- Quiz performance information
- Review progress for individual words

---
## Design Diagrams
### UML Class Diagram
### Sequence Diagrams

---
## How to Run

### Requirements
- **Java 17 or newer** (JDK). Check with `java -version`.
- **An internet connection** for the Discover screen, which looks up words in the
  [Free Dictionary API](https://dictionaryapi.dev/).

You don't need to install Gradle. The project includes the Gradle wrapper (`gradlew`).

### From the terminal
From the project folder:

**macOS / Linux**
    ./gradlew run

**Windows**
    gradlew.bat run

### From IntelliJ IDEA
1. Open the project folder in IntelliJ and wait for Gradle to finish importing.
2. Open `src/main/java/app/Main.java`.
3. Click the green ▶ next to `public static void main` and choose **Run 'Main.main()'**.

### Running the tests
    ./gradlew test

(`gradlew.bat test` on Windows.)

### Saved data
The app stores your data in the `data/` folder in the project:
- `data/saved-vocabulary.json`: words saved in Discover
- `data/quiz-results.json`: completed quiz results, used by Learning Analytics

These files are created automatically and are not committed to Git. To start fresh,
close the app and delete them.

### Getting started
1. Open **Discover**, search for words, and save at least 4 of them.
2. Practise them in **Flashcards**.
3. Take a **Quiz** (it needs at least 4 saved words).
4. Check your progress in **Analytics**.

## Notes
