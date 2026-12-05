(ns advent-of-code.day04bis
  (:require [advent-of-code.utils :as u]
            [clojure.string :as str]))

(defn- cost-fits?
  "Determine if `cost` works as a solution for replicating `code`"
  [code cost]
  (let [slots (reduce (fn [slots [i c]]
                        (update slots (mod i cost) conj c))
                      (vec (repeat cost #{}))
                      (map-indexed vector code))]
    (loop [[vals & vs] slots]
      (cond
        (> (count (disj vals \?)) 1) false
        (nil? vs)                    true
        :else                        (recur vs)))))

(defn- min-cost
  "Calculate the minimum number of instructions to print the given barcode"
  [code]
  (first
   (for [cost (range 1 (inc (count code))) :when (cost-fits? code cost)]
     cost)))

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
