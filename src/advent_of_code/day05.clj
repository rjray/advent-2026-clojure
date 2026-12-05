(ns advent-of-code.day05
  (:require [advent-of-code.utils :as u]
            [clojure.string :as str]
            [clojure.math.combinatorics :as comb]))

(def ^:private op-map {:digit (fn [x d] (+ (* 10 x) d))
                       :mul   (fn [x n] (* x n))
                       :div   (fn [x n] (int (/ x n)))
                       :sub   (fn [x a b]
                                (let [x (format "%d" x)]
                                  (read-string (str/replace x a b))))
                       :oct   (fn [x] (read-string (format "%o" x)))
                       :bksp  (fn [x] (int (/ x 10)))})
;; Just a scratch fn to avoid duplication in the next map
(defn- one-num [s] (list (read-string (first s))))
(def ^:private op-regexps
  [[#"\[bksp\]"       :bksp]
   [#"\[oct\]"        :oct]
   [#"\[(\d)->(\d)\]" :sub   identity]
   [#"\[/(\d)\]"      :div   one-num]
   [#"\[\*(\d+)\]"    :mul   one-num]
   [#"\[(\d)\]"       :digit one-num]])

(defn- string->struct
  "Convert the elements of a regexp match to a structure"
  [btn]
  (loop [[[re kw args-fn] & rem] op-regexps]
    (if (nil? re)
      (throw (AssertionError. "Bad string"))
      (let [m (re-matches re btn)]
        (if m
          (let [args (if args-fn (args-fn (rest m)) ())]
            (list (op-map kw) args))
          (recur rem))))))

(defn- txt->btn
  "Transform the text representation of each button to a structure"
  [btns]
  (map string->struct btns))

(defn- make-combinations
  "Make the range of combinations of elements up to `n` in length"
  [elts n]
  (mapcat (partial comb/selections elts) (range 1 (inc n))))

(defn- press-button
  "Effect a 'press' of the given `button` with the initial `value`"
  [button value]
  (apply (first button) (cons value (second button))))

(defn- combo->num
  "Take the given button combination and derive the number"
  [btns]
  (loop [[b & bs] btns, val 0]
    (if (nil? b)
      val
      (recur bs (press-button b val)))))

(defn part-1
  "Day 05 Part 1"
  [input]
  (-> input
      u/to-lines
      first
      (str/split #" ")
      txt->btn
      (make-combinations 3)
      ((partial map combo->num))
      distinct
      ((partial apply +))))

(defn- find-all
  "Find all reachable resulting numbers <= `n` digits in length"
  [btns n]
  (let [ceil  (int (Math/pow 10 n))
        queue (into clojure.lang.PersistentQueue/EMPTY [0])]
    (loop [queue queue, seen #{}]
      (let [value (peek queue), queue (pop queue)]
        (cond
          (nil? value) seen
          (seen value) (recur queue seen)
          :else        (let [new (map #(press-button % value) btns)]
                         (recur (into queue (filter #(< % ceil) new))
                                (conj seen value))))))))

(defn part-2
  "Day 05 Part 2"
  [input]
  (-> input
      u/to-lines
      first
      (str/split #" ")
      txt->btn
      (find-all 4)
      ((partial apply +))))
