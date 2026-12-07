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
**Actor:** Vocabulary learner.  
**Precondition:** None.  
**Trigger:** The learner searches for a word on the Discover screen.  
**Success outcome:** The learner sees the word's definitions, and the word is added to their vocabulary library,
where it stays between sessions.

#### Main Flow
1.	The learner enters a word.
2.	The system looks up the word in the online dictionary.
3.	The system displays the word with its definitions, grouped by part of speech.
4.	The learner chooses to save the word.
5.	The system adds the word to the learner's vocabulary library.
6.	The system confirms that the word was saved.

#### Extensions
- At step 1, if the learner submits an empty search, the system asks them to enter a word.
- At step 2, if the word is not found, the system says no definition was found, and the learner can search for another word.
- At step 2, if the dictionary can't be reached, the system says the definition couldn't be retrieved, and the learner can search again to retry.
- At step 5, if the word is already in the library, the system tells the learner it is already saved, and the library is not changed.
- At step 5, if the word can't be saved, the system tells the learner the word wasn't saved.


### Use Case 2: Flashcard Study
**Actor:** Vocabulary learner.  
**Precondition:** The learner has at least 1 saved word.  
**Trigger:** The learner opens the Flashcards screen.  
**Success outcome:** The learner reviews their saved words one card at a time, seeing each word and then its
definitions. The saved words are not changed.

#### Main Flow
1.	The system loads the learner's saved words and shuffles them into a deck.
2.	The system displays the word on the current card.
3.	The learner attempts to recall its meaning.
4.	The learner flips the card, and the system displays the word's definitions, grouped by part of speech.
5.	The learner moves to the next card. Steps 2 to 5 repeat.
6.	The session continues until the learner leaves the Flashcards screen.

#### Extensions
- At step 1, if the learner has no saved words, the system tells them to save words in Discover first.
- At step 4, the learner can flip the card again to return to the word.
- At step 5, if the learner is on the last card, the system returns to the first card.
- If the learner leaves and reopens the Flashcards screen, the system reloads the saved words (including any newly saved ones) and starts a new shuffled deck.

  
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
**Actor:** Vocabulary learner.  
**Precondition:** None.  
**Trigger:** The learner opens the Learning Analytics screen.  
**Success outcome:** The learner sees up-to-date statistics on their vocabulary and quiz performance, along with an
insight to guide their learning. The saved words and quiz results are not changed.

#### Main Flow
1.	The system retrieves the number of saved words and all completed quiz results.
2.	The system calculates the vocabulary total, overall quiz accuracy, and quiz performance over time.
3.	The system displays the calculated statistics and progress visualizations.
4.	The system generates an insight based on the learner's performance.
5.	The learner reviews their progress and identifies areas for improvement.

#### Extensions
- At step 1, if the learner has not completed any quizzes, the system shows the vocabulary total and suggests taking a quiz instead of showing quiz statistics.
- At step 1, if the learner has no saved words, the system suggests saving words in Discover.
- The system recalculates the statistics each time the learner opens the screen, so newly saved words and completed quizzes are included.

---
## Minimal Viable Product (MVP)
| Team Member | MVP Use Case |
|-------------|--------------|
| Maria Sidorovych| UC1 — Discover and Save Vocabulary
| Zihan Chen | UC2 — Flashcard Study
| Edvart Kjoell | UC3 — Vocabulary Quiz
| Maria Sidorovych | UC4 — Learning Analytics & Insights

---
## Entities
### Entity 1
**Deck** - Represents a deck of flashcards (primarily a place to store words and operate them as a collection).

### Entity 2
**Definition Group** - Represents the definitions of a word for one part of speech.

### Entity 3
**Quiz Result** - Represents a completed quiz, and contains the score, number of questions, and time completed.

### Entity 4
**Quiz Question** - Represents a multiple choice question.

### Entity 5
**Word** - Represents a word and the meaning of it

---
## API Usage
**API Name:** Free Dictionary API

**Documentation:** [(https://dictionaryapi.dev/)]

**How it is used in the program:** 
The application will retrieve word definitions and available supplementary vocabulary information from the Free Dictionary API. The retrieved information will allow learners to discover unfamiliar words and save them for later study. Saved vocabulary will be reusable in flashcard sessions, quizzes, and adaptive review.

### Data Persistence
The app stores data in local JSON files in the `data/` folder:
- `data/saved-vocabulary.json`: the learner's saved words and their definitions
- `data/quiz-results.json`: completed quiz results (score, number of questions, date and time)

---
## Design Diagrams

To keep the diagrams clear and readable, we have focused on the
Vocabulary Quiz (UC3) use case rather than illustrating the entire
application. This example demonstrates how we apply Clean Architecture
principles throughout our project, including the relationships between
components and the flow of control.

### UML Class Diagram
<img width="2948" height="986" alt="image" src="https://github.com/user-attachments/assets/bb5cb54c-5d72-472c-82cb-d51330330f01" />

---

### Sequence Diagrams
<img width="2812" height="1375" alt="image" src="https://github.com/user-attachments/assets/5ecec523-81c9-4eeb-97e2-dda0b5d85b70" />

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
