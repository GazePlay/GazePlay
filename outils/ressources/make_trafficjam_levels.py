"""Makes the parkings of "Embouteillage" (Traffic Jam, name code RushHour; gazeplay-games: data/rushHour/levels.txt),
made for GazePlay Learning in November 2026 in place of 33 parkings of unknown source. Same license as GazePlay Learning
(GPL-3.0-or-later).

A parking is 6 x 6 boxes; the red car is on the third line and leaves by the right side. Random parkings are drawn; for
each one, every position its vehicles can reach is explored, with the fewest moves to bring the red car to the exit (a
move: one vehicle slid by as many boxes as wanted). (Until 3/12/2026, 30 parkings of each level, easy: 3 to 8 moves,
normal: 9 to 16, hard: 17 to 27, made by changing parkings a little at a time until they got harder.)

Each line of the file: <fewest moves> <36 characters, line by line from the top>, "." an empty box, "A" the red car,
the other letters the other vehicles (a vehicle of 2 boxes is a car, of 3 boxes a truck or a bus).

Since 3/12/2026 (D12, maintainer's request), the levels are the fewest moves themselves, 2, 3, 4 or 5 (the move of
the red car counted): the parkings of more than 5 moves are removed, those of 2 to 5 moves kept, and parkings of 3, 4
and 5 moves are added (their own seed) until 15 of each; each line is then <fewest moves> <36 characters>:

python make_trafficjam_levels.py <levels.txt>

The 30 parkings of 2 moves are those of the former very easy level (26/11/2026, point 63 of the tester's feedback): a
single vehicle in the way of the red car, among 3 to 6 vehicles, made with their own seed (made again when the file
has fewer).
"""
import random
import sys
from collections import deque

SIZE = 6
EXIT_LINE = 2
PER_LEVEL = 30


class Vehicle:
    def __init__(self, horizontal, length, fixed):
        # fixed: the line of a horizontal vehicle, the column of a vertical one
        self.horizontal = horizontal
        self.length = length
        self.fixed = fixed

    def cells(self, position):
        if self.horizontal:
            return [(self.fixed, position + k) for k in range(self.length)]
        return [(position + k, self.fixed) for k in range(self.length)]


def bits(vehicle, position):
    mask = 0
    for line, column in vehicle.cells(position):
        mask |= 1 << (line * SIZE + column)
    return mask


def moves_from(vehicles, state):
    """The positions reached by sliding one vehicle by one box or more."""
    taken = 0
    for vehicle, position in zip(vehicles, state):
        taken |= bits(vehicle, position)
    for index, (vehicle, position) in enumerate(zip(vehicles, state)):
        free = taken & ~bits(vehicle, position)
        for way in (-1, 1):
            moved = position + way
            while 0 <= moved <= SIZE - vehicle.length and not (bits(vehicle, moved) & free):
                yield state[:index] + (moved,) + state[index + 1:]
                moved += way


def solved(state):
    return state[0] == SIZE - 2


def explore(vehicles, start, limit=60000):
    """Every position reachable from the start, and the fewest moves from each one to the exit (None if unsolvable or
    too large)."""
    neighbors = {}
    queue = deque([start])
    neighbors[start] = None
    while queue:
        state = queue.popleft()
        following = list(moves_from(vehicles, state))
        neighbors[state] = following
        for other in following:
            if other not in neighbors:
                neighbors[other] = None
                queue.append(other)
                if len(neighbors) > limit:
                    return None
    goals = [state for state in neighbors if solved(state)]
    if not goals:
        return None
    distance = {state: 0 for state in goals}
    queue = deque(goals)
    while queue:
        state = queue.popleft()
        for other in neighbors[state]:
            if other not in distance:
                distance[other] = distance[state] + 1
                queue.append(other)
    return distance


def text(vehicles, state):
    grid = ['.'] * (SIZE * SIZE)
    for index, (vehicle, position) in enumerate(zip(vehicles, state)):
        for line, column in vehicle.cells(position):
            grid[line * SIZE + column] = chr(ord('A') + index)
    return ''.join(grid)


VERY_EASY_SEED = 20261126


def very_easy(count=PER_LEVEL):
    """The parkings of the very easy level (tester's feedback of 23/11/2026, point 63: the easy level was not easy):
    a single vehicle to move away for the red car to leave (2 moves), among 3 to 6 vehicles, the counts of vehicles
    spread; their own seed, so that the other levels do not change."""
    rnd = random.Random(VERY_EASY_SEED)
    found = {}
    by_count = {}
    tries = 0
    while len(found) < count and tries < 200000:
        tries += 1
        others = rnd.randint(3, 6)
        vehicles = [Vehicle(True, 2, EXIT_LINE)]
        positions = [rnd.randint(0, 2)]
        taken = bits(vehicles[0], positions[0])
        attempts = 0
        while len(vehicles) < others + 1 and attempts < 200:
            attempts += 1
            horizontal = rnd.random() < 0.5
            length = 3 if rnd.random() < 0.25 else 2
            fixed = rnd.randrange(SIZE)
            if horizontal and fixed == EXIT_LINE:
                continue
            vehicle = Vehicle(horizontal, length, fixed)
            position = rnd.randint(0, SIZE - length)
            mask = bits(vehicle, position)
            if not mask & taken:
                vehicles.append(vehicle)
                positions.append(position)
                taken |= mask
        if len(vehicles) < others + 1:
            continue
        start = tuple(positions)
        distance = explore(vehicles, start, 30000)
        # Exactly one vehicle in the way: it moves, then the red car leaves
        if distance is None or distance.get(start) != 2:
            continue
        # The counts of vehicles spread: at most a quarter of the parkings with the same count
        if by_count.get(others, 0) >= (count + 3) // 4:
            continue
        grid = text(vehicles, start)
        if grid not in found:
            found[grid] = 2
            by_count[others] = by_count.get(others, 0) + 1
    return found


MOVES = (2, 3, 4, 5)
# At least 10 parkings of each number of moves (maintainer's request of 3/12/2026, D12): 15 of 3, 4 and 5 moves
PER_MOVES = 15
BY_MOVES_SEED = 20261203


def by_moves(target, found, count=PER_MOVES):
    """Parkings whose fewest moves are exactly target, added to found (grid: moves) until it has count of them: random
    parkings of 4 to 9 vehicles, of which a position at this distance from the exit is kept; at most one by parking
    drawn, so that they are not alike. Their own seed, the same at each run."""
    rnd = random.Random(BY_MOVES_SEED + target)
    tries = 0
    while sum(1 for moves in found.values() if moves == target) < count and tries < 100000:
        tries += 1
        others = rnd.randint(3, 8)
        vehicles = [Vehicle(True, 2, EXIT_LINE)]
        positions = [rnd.randint(0, 3)]
        taken = bits(vehicles[0], positions[0])
        attempts = 0
        while len(vehicles) < others + 1 and attempts < 200:
            attempts += 1
            horizontal = rnd.random() < 0.5
            length = 3 if rnd.random() < 0.25 else 2
            fixed = rnd.randrange(SIZE)
            if horizontal and fixed == EXIT_LINE:
                continue
            vehicle = Vehicle(horizontal, length, fixed)
            position = rnd.randint(0, SIZE - length)
            mask = bits(vehicle, position)
            if not mask & taken:
                vehicles.append(vehicle)
                positions.append(position)
                taken |= mask
        distance = explore(vehicles, tuple(positions), 30000)
        if distance is None:
            continue
        states = sorted(state for state, moves in distance.items() if moves == target)
        if not states:
            continue
        grid = text(vehicles, rnd.choice(states))
        if grid not in found:
            found[grid] = target


def main():
    """Keeps the parkings of 2 to 5 moves of the file (3/12/2026, D12: the levels by moves replace the levels very easy
    to hard; those of more than 5 moves are removed), adds parkings of 3, 4 and 5 moves until 15 of each, and writes the
    file again: <fewest moves> <36 boxes>."""
    path = sys.argv[1]
    with open(path, encoding='utf-8') as file:
        lines = [line.split() for line in file.read().splitlines() if line and not line.startswith('#')]
    found = {}
    for parts in lines:
        moves, grid = int(parts[-2]), parts[-1]
        if moves in MOVES:
            found[grid] = moves
    if sum(1 for moves in found.values() if moves == 2) < PER_LEVEL:
        for grid in very_easy():
            found.setdefault(grid, 2)
    for target in MOVES[1:]:
        by_moves(target, found)
    with open(path, 'w', encoding='utf-8', newline='\n') as file:
        file.write('# Parkings of "Embouteillage", made by outils/ressources/make_trafficjam_levels.py: '
                   '<fewest moves> <36 boxes, line by line from the top>\n')
        for grid, moves in sorted(found.items(), key=lambda item: (item[1], sum(c != '.' for c in set(item[0])),
                                                                   item[0])):
            file.write(f'{moves} {grid}\n')
    print({moves: sum(1 for value in found.values() if value == moves) for moves in MOVES})


main()
