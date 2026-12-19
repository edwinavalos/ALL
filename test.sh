#!/bin/bash
set -eu
cd "$(dirname "$0")"
mkdir -p build/tests
javac --release 8 -d build/tests src/number-dots/DotLayout.java src/*/Game.java src/maze/Boards.java src/maze/Rating.java tests/*.java
for test in local.numberdots.LayoutTest local.inkthree.GameTest local.pipparcels.PuzzleTest local.snake.SnakeTest local.maze.MazeTest; do
  java -ea -cp build/tests "$test"
done
