(ns advent-of-code.day04
  (:require [advent-of-code.utils :as u]
            [clojure.string :as str]))

(defn- cost-fits?
  "Determine if `cost` matches the minimum size needed for `code`"
  [code cost]
  (let [slots (reduce (fn [slots [i c]]
                        (update-in slots [(mod i cost)] conj c))
                      (vec (repeat cost #{}))
                      (map-indexed vector code))]
    (loop [[vals & vs] slots]
      (let [vals (disj vals \?)]
        (cond
          (> (count vals) 1) false
          (nil? vs)          true
          :else              (recur vs))))))

(defn- min-cost
  "Calculate the minimum cost to print the given barcode"
  [code]
  (let [size (count code)]
    (loop [cost 1]
      (cond
        (= cost (inc size))    (throw (AssertionError. "No solution found"))
        (cost-fits? code cost) cost
        :else                  (recur (inc cost))))))

(defn part-1
  "Day 04 Part 1"
  [input]
  (->> input
       u/to-lines
       (map min-cost)
       (apply +)))

(defn part-2
  "Day 04 Part 2"
  [input]
  (-> input
      (str/replace "\n" "")
      min-cost))
