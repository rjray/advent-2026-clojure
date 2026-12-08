(ns advent-of-code.day08
  (:require [advent-of-code.utils :as u]
            [clojure.string :as str]
            [clojure.math :as math]))

(defn- ->data
  "Convert the block of input text to the parameters"
  [text]
  (let [[seed start length] (map #(last (str/split % #": "))
                                 (u/to-lines text))]
    {:seed seed, :start (read-string start), :length (read-string length)}))

(defn- passwd
  "Find the password"
  [{:keys [seed start length]}]
  (let [min-len (dec (+ start length))]
    (loop [[n & ns] (range), string seed]
      (if (> (count string) min-len)
        (subs string (dec start) min-len)
        (let [new (apply str (reverse (subs string n (dec (* (inc n) 2)))))]
          (recur ns (str string new)))))))

(defn part-1
  "Day 08 Part 1"
  [input]
  (-> input
      ->data
      passwd))

(defn- step-and-index
  "Get the step and step-index based on current index and seed-length"
  [index seed-len]
  (if (< index seed-len)
    (list 0 index)
    (let [delta      (- index seed-len)
          steps      (int (/ (dec (int (math/sqrt (inc (* delta 8))))) 2))
          step-index (- index seed-len (bigint (/ (* steps (inc steps)) 2)))]
      (list (inc steps) step-index))))

(defn- get-char-at-index
  "Get the password character at the given index"
  [index seed]
  (let [seed-len          (count seed)
        [steps cur-index] (step-and-index index seed-len)]
    ;; Based on a recursion relation gleaned from a reddit comment:
    ;; At step N, the kth character is 2*N - 2 - k.
    (loop [[steps cur-index] [steps cur-index]]
      (if (zero? steps)
        (subs seed cur-index (inc cur-index))
        (recur (step-and-index (- (* 2 steps) 2 cur-index) seed-len))))))

(defn- passwd+
  "Find the password with the given offset (defaults to 0)"
  ([opts]
   (passwd+ opts 0))
  ([{:keys [seed start length]} offset]
   (let [start (dec start)]
     (apply str (for [index (range (+ start offset) (+ start offset length))]
                  (get-char-at-index index seed))))))

(defn part-2
  "Day 08 Part 2"
  [input]
  (-> input
      ->data
      (passwd+ 100000000000000)))
