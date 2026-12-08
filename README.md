# Pixel-Sprout-
Pixel Sprout is an educational pixel-style game where the player controls a tiny plant seedling. As the sprout moves, it encounters water-drop obstacles. Each time the sprout touches one, an educational question automatically appears. Correct answers allow the sprout to grow into a bigger plant. 
# 🌱 Pixel Sprout: Grow Through Knowledge

An Educational Pixel-Style Game developed using Java for the Object-Oriented Programming and Data Structures course at Laguna State Polytechnic University – Siniloan Campus.

## 📖 About the Game

**Pixel Sprout: Grow Through Knowledge** is an educational pixel-style game where players control a tiny plant seedling in a pixelated world.

As the sprout moves, it encounters water-drop obstacles. Whenever the sprout touches a water drop, an educational question automatically appears. Players must answer the questions correctly to help the sprout grow into a bigger plant.

Correct answers allow the sprout to grow, while incorrect answers cause the plant to dry. The game ends when the sprout reaches its final growth stage.

## 🎮 Game Mechanics

- Control a sprout in a pixelated environment.
- Encounter water-drop obstacles while playing.
- Answer educational questions triggered by obstacles.
- Correct answer: The sprout grows.
- Wrong answer: The plant dries.
- Reach the final growth stage to complete the game.

## ✨ Features

- **Pixel Art Theme** – A pixel-style visual environment.
- **Sprout Growth System** – The plant grows as players answer correctly.
- **Water Drop Obstacles** – Obstacles that trigger educational questions.
- **Educational Question System** – Questions designed to test players' knowledge.
- **Multithreading** – Uses separate threads for:
  - Game Loop
  - Question Thread
  - Timer Thread
  - Background Thread

## 🛠️ Technologies Used

- Java
- Java Swing
- Object-Oriented Programming (OOP)
- Data Structures
- Multithreading

## 🧩 Object-Oriented Programming Concepts

### 1. Encapsulation
The game state, including the sprout, obstacles, running status, and grid settings, is declared private to prevent direct modification from external classes. Question data is also stored in a private inner class called `QA`, while the `QUESTIONS` list is private to restrict external access.

### 2. Abstraction
Methods such as `draw()` and `activate()` hide the implementation details of displaying and interacting with obstacles and the sprout. The `ask()` method provides a simplified way to select random questions and display question dialogs without exposing the internal logic.

### 3. Inheritance
`WaterDrop` and `Sun` inherit from the `Obstacle` class, allowing them to reuse common behaviors such as position tracking and drawing. `TextQuestion` extends the `Question` class and overrides its `ask()` method.

### 4. Polymorphism
Obstacles are stored using `Obstacle` references, allowing the game to call methods such as `activate()` and `draw()` on different subclasses, including `WaterDrop` and `Sun`, without needing to know their exact types.

Similarly, `TextQuestion` can be used wherever a `Question` object is expected, while its overridden `ask()` method executes its own specific behavior.

## 📚 Data Structures

### List / Array

- **CopyOnWriteArrayList** – Stores dynamic obstacles and allows safe iteration and modification across threads.
- **Immutable List** – Stores the collection of educational questions.
- **String Array (`String[]`)** – Stores the available answer options for each question.

## 📁 Project Structure

The project contains the following Java source files:

```text
CODE PIXEL SPROUT/
│
├── res/
│
├── GameFrame.java
├── GamePanel.java
├── KeyHandler.java
├── Main.java
├── MenuPanel.java
├── OverlayPanel.java
├── Player.java
├── Question.java
├── QuestionManager.java
├── QuizDialog.java
├── QWaterDrop.java
├── Sound.java
├── Sprout.java
└── WaterDrop.java
```

## 🚀 How to Run

1. Install the Java Development Kit (JDK).
2. Install Visual Studio Code or another Java-compatible IDE.
3. Clone or download this repository.
4. Open the project folder in your IDE.
5. Run `Main.java` to start the game.

*Note: Make sure the required resource files inside the `res` folder are included.*

## 👥 Developers

Developed by BSIT students of Laguna State Polytechnic University – Siniloan Campus, College of Computer Studies.

- Ademe, John Ashley
- Agda, Marc Ver
- Frankie, Roseanne Faith
- Grullo, Bernard Joseph
- Lina, Krystel Anne
- Libarnes, Rommel Jireh
- Rementilla, Iya Jhamae

## 🎓 Academic Information

**Institution:** Laguna State Polytechnic University – Siniloan Campus

**College:** College of Computer Studies

**Course:** Bachelor of Science in Information Technology (BSIT)

**Subject:** Object-Oriented Programming and Data Structures

**Project Type:** Final Project

**Academic Year:** 2026

**Presented to:** Jayson Llanes and Glaizzes of CCS

---

*Pixel Sprout: Grow Through Knowledge – Learn, Grow, and Reach Your Final Stage!* 🌱
