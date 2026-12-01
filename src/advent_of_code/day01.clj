(ns advent-of-code.day01
  (:require [advent-of-code.utils :as u]))

(defn part-1
  "Day 01 Part 1"
  [input]
  (->> input
       u/parse-out-longs
       (group-by identity)
       (sort-by #(count (last %)))
       reverse
       (take 3)
       (map first)
       (apply *)))

(defn part-2
  "Day 01 Part 2"
  [input]
  (->> input
       u/parse-out-longs
       (group-by identity)
       (sort-by #(count (last %)))
       (take 3)
       (map first)
       (apply *)))
