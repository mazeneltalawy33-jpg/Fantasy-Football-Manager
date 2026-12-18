# Fantasy Football Manager

A desktop fantasy football app written in Java (Swing) for my Data Structures course. You build a squad of 11 players within a 100M budget, manage transfers, and simulate gameweeks.

All the data structures are written from scratch (no built-in Stack, Queue or LinkedList).

## What it does

- Add, edit, delete and search players, filter by position
- Build a squad with a formation (4-3-3, 4-4-2, ...), a captain (x2 points) and a vice captain
- Rules: 100M budget, exactly 11 players, max 3 players from the same club
- Transfer requests wait in a queue until you approve or reject them
- Undo for buying, selling, adding and deleting players
- Leaderboard (top points and best value), and a side-by-side player comparison
- Gameweek simulation with random points
- Data is saved to a text file and loaded when the app starts

## Data structures used

| Structure | Where I use it |
|-----------|----------------|
| Singly linked list | Storing players and the squad |
| Queue | Pending transfer requests |
| Stack | Change log and undo |
| Arrays | Sorting and displaying players |
| Insertion sort, merge sort | Sorting players by points, price, value and name |

## Project structure

- Main.java: starts the app
- GameManager.java: game rules and logic
- Player.java, PlayerLinkedList.java, ActionStack.java, Action.java, PendingQueue.java: data and data structures
- Sorter.java: sorting algorithms
- MainFrame.java, PitchPanel.java, ComparePanel.java, Theme.java: GUI

## How to run

You need JDK 17 or newer.

    javac *.java
    java Main

The first run creates fantasy_data.txt with sample players.
