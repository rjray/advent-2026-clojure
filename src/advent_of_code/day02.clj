(ns advent-of-code.day02
  (:require [advent-of-code.utils :as u]))

(def ^:private colors {\r 0, \o 1, \y 2, \g 3, \b 4, \v 5})

(defn- step-dist
  "Distance in steps between two waypoints"
  [w1 w2]
  (let [steps (mod (- w2 w1) 6)]
    (if (zero? steps) 6 steps)))

(defn- run-prog
  "Run the given program on the field of repeating waypoints"
  [program]
  (loop [[c & cs] program, pos 0, dist 0]
    (if (nil? c)
      dist
      (let [steps (step-dist pos (colors c))]
        (recur cs
               (mod (+ pos steps) 6)
               (+ dist steps))))))

(defn part-1
  "Day 02 Part 1"
  [input]
  (run-prog (first (u/to-lines input))))

(defn- max-dist
  "Find the waypoint in the keys of `steps` that is farthest from `pos`"
  [steps pos]
  (first (sort #(compare (last %2) (last %1))
               (map #(list % (step-dist (colors pos) (colors %)))
                    (keys steps)))))

(defn- calculate
  "Reorder the program steps to maximize distance"
  [program]
  (let [all-steps (reduce (fn [acc c]
                            (update-in acc [c] (fnil inc 0)))
                          {} program)]
    (loop [steps all-steps, pos \r, total 0]
      (if (empty? steps)
        total
        (let [[color dist] (max-dist steps pos)]
          (recur (dissoc steps color)
                 color
                 (+ total dist (* 6 (dec (steps color))))))))))

(defn part-2
  "Day 02 Part 2"
  [input]
  (calculate (first (u/to-lines input))))
