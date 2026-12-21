(ns advent-of-code.day11
  (:require [advent-of-code.utils :as u]))

;; Map the string ops to actual functions
(def ^:private ops {"-" -, "+" +, "<" <, ">" >})
(def ^:private INF (bigint Long/MAX_VALUE))
(def ^:private -INF (bigint Long/MIN_VALUE))

;; Regexp to pick apart a given line
(def ^:private line-re
  #"acc = (acc|-?\d+) ([-+]) (acc|-?\d+)(?:\s+if acc ([<>]) (-?\d+))?")

(defn- ->instruction
  "Convert the line of input into an instruction"
  [line]
  (let [parts (vec (re-matches line-re line))
        inst  (if (= "acc" (parts 1))
                {:term1 :acc
                 :term2 (read-string (parts 3))
                 :op (ops (parts 2))}
                {:term1 (read-string (parts 1))
                 :term2 :acc
                 :op (ops (parts 2))})]
    (if (nil? (parts 4))
      inst
      (into inst [[:if-op (ops (parts 4))]
                  [:if-term (read-string (parts 5))]]))))

(defn- execute
  "Execute the instructions given, starting with `start` in the accumulator"
  [start insts]
  (loop [[inst & insts] insts, acc start]
    (if (nil? inst)
      acc
      (let [{lhs :term1, rhs :term2, op :op, if-op :if-op, ift :if-term} inst
            lhs (if (= lhs :acc) acc lhs)
            rhs (if (= rhs :acc) acc rhs)]
        (if (and if-op (not (if-op acc ift)))
          (recur insts acc)
          (recur insts (op lhs rhs)))))))

(defn part-1
  "Day 11 Part 1"
  [input]
  (->> input
       u/to-lines
       (map ->instruction)
       (execute 2026)))

;; For part 2, I had to look at a number of different algorithms and
;; approaches. I've decided to try to implement a dynamic programming
;; version.

(defn- inst->func
  "Turn a representation of one instruction into a function structure"
  [inst]
  (let [parts (vec (re-matches line-re inst))
        func  (if (= (parts 1) "acc")
                [1 (read-string (parts 3))]
                [-1 (read-string (parts 1))])
        func  (if (nil? (parts 4))
                func
                (let [vals [(read-string (parts 5)) nil]]
                  (into func (if (= "<" (parts 4)) vals (reverse vals)))))]
    func))

(defn- make-finder
  "Create a memoized finder-function that wraps around `target` and `functions`"
  [target functions]
  (let [fcount (count functions)]
    ;; This is the dynamic programming algorithm implementation. This is built
    ;; as a closur around `functions` and `target`, so that those values don't
    ;; need to be passed in as well. This is the value that is returned as the
    ;; result of `make-finder`, after first being memoized to avoid repeating
    ;; calculations.
    (def find-for
      (memoize (fn [start end flevel]
                 (if (= flevel fcount)
                   (let [[a b] (sort [start end])]
                     (if (<= a target b) 1 0))
                   (let [[exp delta lt gt] (functions flevel)
                         flevel'           (inc flevel)
                         retval            (if (nil? (or lt gt))
                                             (find-for (+ delta
                                                          (* start exp))
                                                       (+ delta
                                                          (* end exp))
                                                       flevel')
                                             0)
                         [start end]       (sort (list start end))]
                     (cond
                       (not (nil? lt))
                       (let [split lt]
                         (cond
                           (<= split start)
                           (+ retval (find-for start end flevel'))

                           (and (< start split) (<= split end))
                           (+ retval
                              (find-for (+ delta (* start exp))
                                        (+ delta (* (dec split) exp))
                                        flevel')
                              (find-for split end flevel'))

                           (< end split)
                           (+ retval (find-for (+ delta (* start exp))
                                               (+ delta (* end exp))
                                               flevel'))

                           :else retval))

                       (not (nil? gt))
                       (let [split gt]
                         (cond
                           (< split start)
                           (+ retval (find-for (+ delta (* start exp))
                                               (+ delta (* end exp))
                                               flevel'))

                           (and (<= start split) (< split end))
                           (+ retval
                              (find-for start split flevel')
                              (find-for (+ delta (* (inc split) exp))
                                        (+ delta (* end exp))
                                        flevel'))

                           (<= end split)
                           (+ retval (find-for start end flevel'))

                           :else retval))

                       :else retval))))))))

(defn- solve
  "Solve for the full set of locations that would produce `target`. To do this
  with the dynamic programming algorithm, I need to create a memoized solver so
  that repeated recursive calls with the same arguments are cached."
  [target functions]
  (let [find-for (make-finder target functions)]
    (find-for -INF INF 0)))

(defn part-2
  "Day 11 Part 2"
  [input]
  (->> input
       u/to-lines
       (map inst->func)
       vec
       (solve 2026)))
