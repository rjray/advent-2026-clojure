(ns advent-of-code.day01bis
  (:require [advent-of-code.utils :as u]))

;; Generic fn to get the desired three and multiply them
(defn- take-and-mul
  "From the data and using the given `func`, find the three numbers and
  multiply them."
  [data func]
  (->> data
       (group-by identity)
       (sort-by #(count (last %)))
       (func 3)
       (map first)
       (apply *)))

(defn part-1
  "Day 01 Part 1"
  [input]
  (take-and-mul (u/parse-out-longs input) take-last))

(defn part-2
  "Day 01 Part 2"
  [input]
  (take-and-mul (u/parse-out-longs input) take))
