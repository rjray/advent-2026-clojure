# Breakdown of Files

Jump to day: [1](#day01clj)&nbsp;|&nbsp;[2](#day02clj)&nbsp;|&nbsp;[3](#day03clj)&nbsp;|&nbsp;[4](#day04clj)&nbsp;|&nbsp;[5](#day05clj)&nbsp;|&nbsp;[6](#day06clj)&nbsp;|&nbsp;[7](#day07clj)&nbsp;|&nbsp;[8](#day08clj)&nbsp;|&nbsp;[9](#day09clj)&nbsp;|&nbsp;[10](#day10clj)&nbsp;|&nbsp;[11](#day11clj)&nbsp;|&nbsp;[12](#day12clj)

Here is a breakdown of the various files in this directory. Files with names of
the form `dayNN.clj` represent the code actually used to solve the problems
(with some tweaking done using a static analysis plug-in for Leiningen). Files
with `bis` in the name are modified/tuned versions of the given original day.
(If you see comments in a file, I can usually promise you they were added after
the fact.)

The numbers in parentheses in the descriptions of the files represent the rank
I had for when my solutions were submitted and accepted. Time, if given, is a
rough estimate of how long it took to solve both halves.

A given day and part can be run via:

```
lein run DAY PART
```

where `DAY` is a number from 1-25 and `PART` is 1 or 2. If there is a "bis"
version of a day, that can be run via:

```
lein run -b DAY PART
```

## [day01.clj](day01.clj)

Day 1 (7:50).

Felt good to get both parts right the first time, for a change. Clojure-fu is
hella rusty, though... had to look up `sort-by` syntax.

## [day01bis.clj](day01bis.clj)

Well, as I went to sleep on day 1, it really annoyed me that I had duplicated
6 lines of code simply because one part required `reverse` and the other part
didn't. This is, after all, functional programming. Rewrote it to have one
singular function for the algorithm logic and two calls into that, each of
which supplies a function to be used in the algorithmic flow. According to
[sloc](https://github.com/flosse/sloc), this is 3 source-lines shorter than the
original. According to my tastes, it's much clearer.

## [day02.clj](day02.clj)

Day 2 (1:12:01/11:57:56).

Got started late due to some non-programming, non-work responsibilities.

Part 1 was infuriating to me, because I seemed to have temporarily forgotten
how to do modulo arithmetic. Realizing that I needed a special-case for modulo
values of zero took _way_ too long to understand.

Part 2, I guess by this time I was just too worn out from the day's work and
having to record some musical parts for a group project. I just couldn't seem
to get anywhere at all in the moment. So I stopped myself and went to sleep.
When I looked at it this morning, it became clear that one didn't need to
actually "run" the program in this case once you knew how many of each color
you had and what order to process them in.

## [day03.clj](day03.clj)

Day 3 (1:47:56/22:16:12).

Part 1 went... okay. I didn't get started until about 52 minutes into the
unlock, but it still took longer than I would have liked. Too much time
over-thinking the algorithm.

Part 2, I just couldn't seem to wrap my head around. Finally got a hint on
reddit that led me to the algebra I needed for the solution. Then, a dumb bug
kept me at it almost 30 minutes longer than it needed to be. But I didn't
stay up to fret on it, I went to bed after reading the part 2 description. And
I spent most of the day at work, so I can't say for certain how much time I
actually spent on part 2.

## [day04.clj](day04.clj)

Day 4 (1:51:26/1:57:09).

Part 1 was a challenge, as I couldn't really match this problem to any
algorithms that I knew by name. Which meant I couldn't really google it very
well, either. I finally got a hint of sorts from a reddit thread, and was able
to get a working solution. It took way too long to debug, though, because I had
accidentally inserted an infinite-loop error at one point.

Part 2 was a relief, because I could basically use part 1 as-is, with the
exception of turning all the lines of input into a single line first. It _did_
run much longer than I would have liked, though. There is probably a way to
optimize it, but I'm going to take the win and call it a night.

## [day04bis.clj](day04bis.clj)

Bothered by some made-in-haste inefficiencies, and the fact that it took part
2 too long to run for my tastes, I did some playing around here. Clarified a
couple of the doc strings, but mainly I replaced a `loop` construct with a
`for` list-comprehension. It seems to have trimmed about 30% (ish) off of the
run-time for part 2. But it made part 1 a little slower; I guess the savings
over the `loop` has to be amortized over more iterations to really show up.
Part 1 does 4021 smallish strings while part 2 does a single 20,000-character
string.

## [day05.clj](day05.clj)

Day 5 (12:42:50/13:28:14).

Part 1 was probably hugely over-engineered, to be honest. But I feel confident
that it would work correctly with any of the varied inputs the AoC has for this
given puzzle. It just used the combinatorics package generate all sequences of
1-3 buttons and applied them in turn. `distinct` was used to eliminate any
duplicates.

Part 2 was not the curveball I was expecting. We were to determine all the
numbers that could appear on the display from unlimited press combinations of
the buttons, with the limit that the display would only display up to 4 digits
and would not change at all if a button caused the value to exceed 9999. For
this, I used the `PersistentQueue` class from Clojure and implemented a BFS.
Any numbers above 9999 were discarded, and when the queue was empty the set of
numbers that had been seen were summed up.

## [day06.clj](day06.clj)

Day 6 (12:08:00/--).

As of this update, I have only completed part 1.

Part 1 was to take the data (which describes an undirected graph) and find the
node that would be in the dead-center when the graph was converted to a
two-dimensional grid. This was done with something similar to a topological
sort, though my first attempt at that algorithm failed because the graph being
undirected kept the algorithm from working. Got it working eventually, though,
and got part 1 done. This was started on Saturday night, but not finished until
I was able to sleep on it a bit.

This was the first day in which I wasn't able to complete both parts within the
24-hour window. So I have no idea what the total time of effort was for part 2.

I had looked at a number of approaches to part 2. Most were centered around
laying out the grid, determining if the three reference points were on the
coordinates they needed to be, then rotating or flipping as needed until they
were. In the end, I chose to emulate an approach in which the three reference
points are placed at their required locations, then a series of calculations
were done based on distances to the top-left and top-right corners. In the
end, the answer for part 2 came out in just under 89% of the time that part 1
had taken.

## [day07.clj](day07.clj)

Day 7 (1:09:48/--).

Part 1 was not that hard, it was mostly designing a suitable recursive
algorithm for gradually evaluating the various map-points as they get
referenced. I spent more time on getting good parsing of the data than I
actually did on the puzzle itself, I think.

Part 2 was a lot harder, as the goal is to determine the location of a
map-point that isn't directly defined. From reading on reddit and such, I think
the answer lies in expressing the map-points as a system of linear equations
then using Gaussian Elimination to reduce the system to the point where we've
solved for the `X`.

I gradually got a version of a GE algorithm converted to Clojure, but it wasn't
working at all. I traced things left and right, and things just seemed to be
calculated correctly. Except for not yielding a solution for `X`. Finally, I
took a Python solution that also used the GE algorithm and started dumping
intermediate values from both programs for direct comparison. Even that wasn't
helping me at first, as things were certainly diverging but it wasn't clear
_where_ the diverging started.

Out of frustration, I took it to the point of noting each line of input as it
was processed into the system of linear equations. And therein I found the
problem: building the linear equations was sensitive to the order in which the
lines were processed. In part 1, I had parsed the input into a map structure
with the text-token as the key and solved the part using that map. I
(naturally) reused that sequence of steps for part 2, but iterating over the
map contents didn't operate in the same order as insertion into the map had
been done.

To fix this, I did something I almost never do: I ret-con'd the part 1 code.
To allow for part 1 to continue using a map while also letting part 2 use a
list, I changed the way the data was built. I had started with this:

``` clojure
(defn- parse-content
  [content]
  ;; "parse-regexps" is a table of regular expressions for parsing
  (loop [[[re func] & rem] parse-regexps]
    (if (nil? re)
      (throw (AssertionError. "Bad string"))
      (let [m (re-matches re content)]
        (if m
          (func m)
          (recur rem))))))

(defn- ->map
  [lines]
  (reduce (fn [result line]
            (let [[_ k v] (re-matches #"([A-Z]+)\s(.*)" line)]
              (assoc result k (parse-content v))))
          {} lines))

(defn part-1
  [input]
  (->> input
       ;; "u/to-lines" is a utility that splits a block of text on \n
       u/to-lines
       ->map
       find-shovel
       ((partial apply format "%d,%d"))))
```

I replaced the above with this:

``` clojure
(defn- ->pair
  [line]
  (let [[_ k v] (re-matches #"([A-Z]+)\s(.*)" line)] [k (parse-content v)]))

(defn part-1
  [input]
  (->> input
       u/to-lines
       (map ->pair)
       (into {})
       find-shovel
       ((partial apply format "%d,%d"))))
```

This results in the same map structure getting passed to `find-shovel`, and
also allows me to do this for part 2:

``` clojure
(defn part-2
  [input]
  (-> input
      u/to-lines
      (->> (map ->pair))
      ->system-of-le
      (get-in ["X" 1])
      (->> (map int))
      ((partial apply format "%d,%d"))))
```

With this, the `->system-of-le` function gets the original sequence of pairs
instead of a map.

(The `->` macro was necessary in order to get the order of arguments needed
for the `(get-in ["X" 1])` form. That made it necessary to get creative with
`->>` to handle mapping lines to `->pair` and turning the BigInt values from
the linear equations into regular integers for `format`.)

## [day08.clj](day08.clj)

Day 8 (1:14:13/12:19:49).

As with most days this year, I didn't get started right as the puzzle opened.
I think for this one I was almost exactly one hour behind, so part 1 would have
been closer to just 15 minutes' effort.

For part 1, I just took a brute-force approach of building up the string for
each iteration of _N_, until I had the characters needed for the password of
the requested length. It ran in about 6ms.

For part 2, naturally the "twist" involved a ridiculously-higher offset number.
I looked at this for a while right after finishing part 1, and thought of a
couple of approaches. But it was late, I was tired, and I wanted to read a few
chapters of the book I'm currently on. (The non-tech-book I'm currently on.)

This morning, I took a fresh look and realized that neither of my ideas were
feasible. The first would have been to maintain a sliding-window of enough
characters for the next step-value (_N_) to extend the string while dropping
all characters that wouldn't been needed at all. Viable, but tricky if the
password itself crossed a step-boundary.

The second idea was to try to do something with lazy sequences, `drop`-ing the
first `x-1` characters and then using `take` to get the requested number of
actual password characters. This _might_ have been viable, but I wasn't clear
on how to create the sequence in such as way as to not have to have all 10e13
previous characters still in memory. I believe it is possible to do this with
a lazy-seq, but I don't yet know how.

So I did a shallow skim of reddit posts, not looking at language or code but
instead on their thoughts and hints. A user (`jad2192`) pointed out the
recurrence relation in the progress of the steps, and how to use the quadratic
formula to solve for the step _N_ you would need for determining the required
characters.

This was pretty straightforward to code, with the only bug I initially had
being that I forgot to adjust for zero-indexing when applying the "start" value
from the puzzle input. When run, this part took about 6.5ms. For fun, I used
the same approach to re-run part 1, and it then ran in about 5.6ms.

## [day09.clj](day09.clj)

Day 9 (--/--).

Day 9. At this point in AoC, I was so woefully behind schedule that I can't
even remember when I started working on this. But I can say that it is
currently 10:22AM on December 13, well after the completion of this year's
challenge.

I wasn't sure how to approach part 1 initially. I did some googling on
graph-related algorithms and searches. This was fairly different from most of
these cases, since you didn't have the value at most nodes, you were actually
looking for the value to put into most nodes. And said values propagated to the
derivation of later nodes. Eventually, some of the hints from the reddit thread
got me moving on it. I had to come up with ways to parameterize valid
"movement" directions for a given cell based on the value(s) in adjacent cells.
Calculating a correct adjacency matrix took several iterations to actually get
to work. In the end, most of the debugging was focused on why the algorithm
seemed to try to fill the entire field instead of stopping once the only
remaining cells still had multiple candidates. Sadly, that was just a Boolean
logic error that prevented it from stopping in those cases. By the time I had
an answer for part 1, we were well past the day 9 window.

As I expected, part 2 centered around filling in the whole field of cells. This
didn't seem daunting at first, because like I said above the original code for
part 1 had done that. But it wasn't going to be easy, because the "tricky"
part was that the whole circuit had to be a single loop; no sub-graphs. That
meant applying a sort of graph-cut approach. Again, I did some reading and
took in hints from reddit.

And somewhere in there, it all went pear-shaped.

The algorithms I read, all were based on mutating data in the processing. And
since I'm trying to adhere to functional programming principles, I had to make
them work without direct mutations. It took what felt like forever. It was,
frankly, a borderline obsession towards the end. Every bug I dealt with was
local to the `graph-cut` function or the functions it called. I got into more
than one infinite-loop situation, and countless cases of JVM-level exceptions.
In the end, I was down to large numbers of print statements to trace the
progression of various values. Finally, I realized that I was making changes
to the graph itself in one of the ancillary functions but not returning the
changed graph. So the changes were being discarded. Fixing that (and the
subsequent niggling bugs caused by the fix) eventually gave me a working
solution.

Now, I'll look at other Clojure solutions that are almost certainly going to be
half the length of mine, or shorter still.

## [day10.clj](day10.clj)

Day 10 (--/--).

(Started on 12/15.)

Part 1 went fairly quickly; because each robot is in its own section with only
one safe-spot, there was no need to worry about a robot trying to find the
distance to another robot's spot. Using a basic BFS was enough, mapping the
function over the robots in each region and mapping that process over all of
the regions.

Part 2, naturally, was more difficult than simply applying a similar BFS
approach to a set of states based on the current positions of all robots in a
region. General consensus on reddit seemed to be to approach it with an A*
search, using the reverse distances (safe-spot to robot) as a basis for the
heuristic.

This took a while, as I needed to remember how my existing min/max heap module
worked. Taking some cues from a Python version that used the
[heapq](https://docs.python.org/3/library/heapq.html) module, I knew that a
min-heap was the way to go. So, I needed to remember how to do A* with a
min-heap, and in a functional language. As it turns out, I've had to do this
before in previous AoC years. Not that the code from those years was any more
readable, but it gave me something to start with.

In the end, it took longer to remember how to do A* than it took to remember
how to utilize the [heap](heap.clj) code. And it ran right the first time!

## [day11.clj](day11.clj)

Day 11 (--/--).

(Started around 12/19 or so, majority of the work done on 12/21.)

Part 1 was another machine-emulation problem, and went pretty easily. The
machine in question only had a very small number of operations and emulating
it only took about 9 lines code (not counting the conversion of the text lines
to an instruction representation).

You never know what the twist will be for part 2, and I had thought it would
be something based on recognizing loops, etc. Rather, it was a sort of inverse
of the initial problem; the "code" actually takes the location ID and returns
the item-number stored there. So the task is to find _all_ location ID values
that would produce the desired item-number. However, a location ID can be
negative, and there is no upper or lower bound.

Unfortunately for me, I had no real idea what mathematical algorithm I would
need for this. Nor did I know, really, what to google for in this case. Turning
to reddit, the consensus seemed to be a process of identifying bounds-ranges
within which the desired value would appear. And the approaches varied a bit
from person to person, but the one that caught my eye was a dynamic programming
approach. I find DP algorithms a challenge to implement in a functional
programming way, so I chose this one for the practice.

Coding it was a little ugly in places, mostly due to a number of nested if-else
blocks. Once I had it coded (using a Python adaptation as a guide) I fixed a
couple of small bugs that I had introduced. But the first time I ran it, it ran
for several minutes before I stopped it. There is no reason why a DP algorithm
should take that long. I had made a mistake in the way I memoized the core
solver function, so none of the repeated calls were being cached. Once I fixed
it, it produced an answer in less than 40ms. But there was a problem...

At one point, I had run the Python code on my input, because I (naively) was
wondering if maybe it _should_ take a while to run (it produced the answer
almost instantly). Because of this, I knew what the correct answer was, and my
code had produced a *significantly* smaller value.

It took a few iterations, but I finally realized that I was using the maximum
and minimum integer values for positive/negative infinity. Those were not
nearly adequate. So I replaced them with `Long/MAX_VALUE` and `Long/MIN_VALUE`
and tried again. I got a `long overflow` execution error. So, I used `bigint`
to cast those values into `BigInt` and tried _again_. This time I got a value
that matched the Python code.

I had a moment of doubt as to whether I should count part 2 of this day as
being right on the first submission. In the end I am taking it that way simply
because I was 100% sure that the initial answer was significantly too low. The
gap between it and part 1 was not nearly large-enough for AoC.

## [day12.clj](day12.clj)

Day 12 (--/--).

This is not done. I gave an answer that I got from running the code referenced
in the block-comment at the top of this file. I will go back and debug this,
but I can't right now.
