(ns advent-of-code.day10
  (:require [advent-of-code.utils :as u]
            [advent-of-code.heap :as h]))

(def ^:private dirs [[0 1] [1 0] [0 -1] [-1 0]])
(def ^:private movable #{\. \S \@})
(def ^:private not-in (comp not contains?))
(def ^:private INF Integer/MAX_VALUE)

(defn- min-dist
  "Use a BFS to find the minimum distance from `robot` to any `S` cell"
  [grid robot]
  (let [queue (u/pqueue [robot])]
    (loop [queue queue, dist {robot 0}]
      (let [point (peek queue), queue (pop queue)]
        (cond
          (nil? point)        0
          (= (grid point) \S) (dist point)
          :else
          (let [next-dist (inc (dist point))
                next-spcs (filter #(and (movable (get grid %))
                                        (not-in dist %))
                                  (map (partial u/vadd point) dirs))]
            (recur (into queue next-spcs)
                   (into dist (map vector next-spcs (repeat next-dist))))))))))

(defn- create-grid
  "From the seq of lines, create the grid representation of the field"
  [lines]
  (into {}
        (for [[y line] (map-indexed vector lines)
              [x ch]   (map-indexed vector line)]
          (vector [y x] ch))))

(defn- field-setup
  "Set up the field from `lines`, taking note of robots"
  [lines]
  (let [y      (count lines)
        x      (count (first lines))
        grid   (create-grid lines)
        robots (for [y (range y), x (range x) :when (= \@ (grid [y x]))]
                 [y x])]
    (list grid robots)))

(defn- min-steps
  "Find the total minimum steps for getting all robots to a safe square"
  [lines]
  (let [[grid robots] (field-setup lines)]
    (apply + (map #(min-dist grid %) robots))))

(defn part-1
  "Day 10 Part 1"
  [input]
  (->> input
       u/to-blocks
       (map u/to-lines)
       (map min-steps)
       (apply *)))

;; For part 2, I need a pretty distinctly different approach from part 1.
;; Solving the puzzle will need an A* search, though I'll use BFS to establish
;; distances between robots and all squares, and safe spots and all squares.
;; These will be needed for the A* heuristics. Because of this, I can't really
;; use any of the existing defn's from above.

(defn- derive-field
  "Take the text-block and create the grid-map, robots list, etc."
  [block]
  (let [upd-map {\. :grid, \@ :robots, \S :safes}
        field   (reduce (fn [fld [y row]]
                          (reduce (fn [fld' [x ch]]
                                    (if (= ch \#)
                                      fld'
                                      (update-in fld'
                                                 [(upd-map ch)] conj [y x])))
                                  fld (map-indexed vector row)))
                        {:grid #{}, :robots [], :safes []}
                        (map-indexed vector (u/to-lines block)))]
    (update-in (update-in field [:grid] into (:robots field))
               [:grid] into (:safes field))))

(defn- get-dists
  "Get the distances from the given cell to all other reachable cells"
  [grid cell]
  ;; This is a BFS very similar to the above, but we aren't looking for one
  ;; specific target, we want distances to all other reachable spots.
  (let [queue (u/pqueue [cell])]
    (loop [queue queue, dists {cell 0}]
      (let [point (peek queue), queue (pop queue)]
        (if (nil? point)
          dists
          (let [dist  (inc (dists point))
                cells (filter #(and (get grid %) (not-in dists %))
                              (map (partial u/vadd point) dirs))]
            (recur (into queue cells)
                   (into dists (map vector cells (repeat dist))))))))))

(defn- link-robots-to-safes
  "Map the robots to corresponding safe spots"
  [field dists]
  ;; Technically, for the given data I could just map them 1-1. But for sake of
  ;; practice, pretend we can't assume that.
  (into {} (map (fn [[r dist-map]]
                  (vector r (first (filter (fn [s] (contains? dist-map s))
                                           (:safes field)))))
                dists)))

(defn- lower-bound
  "Return the lower-bound value for distances of the robots from safe cells.
  This is the maximum of distances over the list of robots."
  [dists robots state]
  (apply max (map #(get-in dists [%1 %2]) robots state)))

(defn- multi-move
  "Calculate the next state based on the given movement direction. If all state
  values would become nil due to walls, etc., return nil."
  [grid state dir]
  (if (every? #(not-in grid %) (map #(u/vadd % dir) state))
    nil
    (mapv (fn [x]
            (let [new (u/vadd x dir)]
              (if (contains? grid new) new x))) state)))

(defn- find-steps
  "Find the count of steps needed to get all robots to their corresponding safe
  spot on the same step. Uses an A* algorithm with a lower-bounds heuristic
  based on the distances for both the robots and the safe cells."
  [field safes-dists r-to-s-map]
  (let [start     (:robots field)
        end       (map r-to-s-map start)
        heuristic (partial lower-bound safes-dists start)
        move      (partial multi-move (:grid field))
        queue     (h/min-heap (list {:key [(heuristic start) 0], :data start}))]
    (loop [queue queue, h-score {start 0}, tie-break 0]
      (let [{[score _] :key, state :data} (h/root queue)
            queue                         (h/delete queue)]
        (cond
          (nil? score)  INF
          (= state end) (h-score state)

          (> score
             (+ (get h-score state INF)
                (heuristic state)))
          (recur queue h-score tie-break)

          :else
          (let [choices (filter identity (map #(move state %) dirs))
                pairs   (for [[offset choice] (map-indexed vector choices)
                              :let [break'    (+ tie-break offset 1)
                                    new-score (inc (get h-score state INF))]
                              :when (< new-score (get h-score choice INF))]
                          (list [choice new-score]
                                {:key [(+ new-score (heuristic choice)) break']
                                 :data choice}))]
            (recur (reduce h/insert queue (map last pairs))
                   (into h-score (map first pairs))
                   (+ tie-break (count choices)))))))))

(defn- min-broadcast-steps
  "Determine the minimum number of broadcast steps needed to get all robots to
  a safe cell."
  [block]
  (let [field   (derive-field block)
        r-dists (into {} (map #(vector % (get-dists (:grid field) %))
                              (:robots field)))
        r->s    (link-robots-to-safes field r-dists)
        s-dists (into {} (map #(vector % (get-dists (:grid field) (r->s %)))
                              (:robots field)))]
    (find-steps field s-dists r->s)))

(defn part-2
  "Day 10 Part 2"
  [input]
  (->> input
       u/to-blocks
       (map min-broadcast-steps)
       (apply *)))
