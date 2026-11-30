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
Main success scenario:
- The learner starts a vocabulary quiz.
- The application presents a word and several possible definitions.
- The learner selects an answer.
- The application indicates whether the answer is correct.
- The learner continues through the quiz.
- The application displays the final score.
- The application records the results for future review.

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
[Instructions for running the program.]
---
## Notes
