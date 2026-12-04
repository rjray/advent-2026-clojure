(ns advent-of-code.day03
  (:require [advent-of-code.utils :as u]
            [clojure.math.combinatorics :as comb]))

(defn- is-square?
  "Does `p` align with corresponding trees in `row`?"
  [p row]
  (and (seq row) (= \# (row (first p))) (= \# (row (last p)))))

(defn- all-squares
  "Find the number of squares that start at the given row"
  [row rows]
  (let [trees (for [i (range (count row)) :when (= (row i) \#)] i)
        pairs (comb/combinations trees 2)
        rows  (vec rows)]
    (loop [[p & ps] pairs, found 0]
      (if (nil? p)
        found
        (let [gap (dec (apply - (reverse p)))
              is? (if (is-square? p (get rows gap nil)) 1 0)]
          (recur ps (+ found is?)))))))

(defn- count-squares
  "Count all squares in the given field"
  [field]
  (loop [[row & rows] field, squares 0]
    (if (nil? rows)
      squares
      (recur rows (+ squares (all-squares row rows))))))

(defn part-1
  "Day 03 Part 1"
  [input]
  (->> input
       u/to-matrix
       count-squares))

(defn- is-a-square?
  "Determine if the given corner-point is a square, using `a` and `b`"
  [field [y x] a b]
  ;; We know that [y x] and one other are trees. Only check the other two.
  (and (= \# (get-in field [(+ y b) (- x a)]))
       (= \# (get-in field [(+ y a b) (+ x b (- a))]))))

(defn- find-squares
  "Find all squares for which the given point is the upper-left corner"
  [field trees y x]
  (let [height (count field)]
    (apply + (for [y' (range y height)
                   x' (drop-while #(<= % x) (trees y'))
                   :let [a (- y' y), b (- x' x)]]
               (if (is-a-square? field [y x] a b) 1 0)))))

(defn- find-for-one-row
  "Determine all the squares for which the upper-left corner is in this row"
  [field trees y]
  (let [xs              (trees y)
        find-from-point (partial find-squares field trees)]
    (apply + (for [x xs] (find-from-point y x)))))

(defn- count-all-squares
  "Count all squares in the field, including rotations"
  [field]
  (let [trees   (mapv #(keep-indexed (fn [i x] (when (= x \#) i)) %) field)
        find-fn (partial find-for-one-row field trees)]
    (apply + (map find-fn (range (dec (count field)))))))

(defn part-2
  "Day 03 Part 2"
  [input]
  (->> input
       u/to-matrix
       count-all-squares))
