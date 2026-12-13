(ns advent-of-code.day09
  (:require [advent-of-code.utils :as u]
            [clojure.set :as set]))

(def ^:private shapes "|-F7LJ")
(def ^:private etch-cost
  (into {} (map vector shapes [2 3 5 7 11 13])))
(def ^:private etch (set (keys etch-cost)))
(def ^:private dirs [[0 1] [1 0] [0 -1] [-1 0]])
(def ^:private all-dirs (into #{} dirs))
(def ^:private idir (into {} (mapv vector dirs (map #(mapv - %) dirs))))
(def ^:private connect
  (assoc (into {} (map vector shapes (list #{[-1 0] [1 0]}
                                           #{[0 -1] [0 1]}
                                           #{[0 1] [1 0]}
                                           #{[1 0] [0 -1]}
                                           #{[-1 0] [0 1]}
                                           #{[-1 0] [0 -1]})))
         \# #{}))

(defn- what-fits
  "Find the subset of `shapes` that can appear in the four directions from the
  specific shape `s`."
  [s]
  (reduce (fn [fits dir]
            (assoc fits dir
                   (set (filter #(= (contains? (connect s) dir)
                                    (contains? (connect %) (idir dir)))
                                (cons \# (seq shapes))))))
          {} dirs))

;; This was a function, until I realized that it could be a look-up table if
;; I ran the original fn through all characters.
(def ^:private fit?
  (into {} (map vector etch (map what-fits etch))))

(defn- node-cost
  "Calculate the cost of printing one node/square"
  [[[y x] ch-set]]
  (* (etch-cost (first ch-set)) (+ 1 y (* x 1000))))

(defn- print-cost
  "Calculate the cost to print the given board"
  [field]
  (reduce + (map node-cost (filter #(= 1 (count (last %))) field))))

(defn- ->field
  "Create a 'field' from the data, such that keys are coordinates and values
  are sets of possible values. Skip the '#' cells."
  [data]
  (let [board (u/to-matrix data)]
    (into {} (for [y (range (count board)), x (range (count (first board)))
                   :let [ch (get-in board [y x])]
                   :when (not (= ch \#))]
               [[y x] (if (= ch \.) etch #{ch})]))))

(defn- valid-from
  "Return the points around `point` that are valid in `field`"
  [field point]
  (filter field (map #(u/vadd point %) dirs)))

(defn- keep-which?
  "Determine which elements from the set at `point` should be kept"
  [field point]
  (set (filter (fn [s]
                 (empty? (filter (fn [d]
                                   (empty? (set/intersection
                                            (get-in fit? [s d])
                                            (get field
                                                 (u/vadd point d)
                                                 #{\#}))))
                                 dirs)))
               (field point))))

(defn- adjacent
  "Determine the nodes adjacent to `p` based on linkage in `connect`."
  [field p]
  (mapv (partial u/vadd p)
        (filterv (fn [d]
                   (empty? (filter (fn [s] (not ((connect s) d))) (field p))))
                 dirs)))

(defn- adjacency-matrix
  "Create an adjacency matrix for `field`"
  [field]
  (into {} (map #(vector % (adjacent field %)) (keys field))))

(defn- update-field-todo
  "Make updates to `field` and `todo` as needed"
  [field todo path a b]
  (if (and (all-dirs (u/vsub b a))
           (< (inc (count path)) (count field)))
    (let [a-b     (u/vsub a b)
          b-a     (u/vsub b a)
          field   (assoc field
                         a (set (filter #(not ((connect %) b-a)) (field a)))
                         b (set (filter #(not ((connect %) a-b)) (field b))))
          todo    (into todo (for [q [a b], d dirs
                                   :let [q+d (u/vadd q d)]
                                   :when (field q+d)]
                               q+d))]
      (list field todo))
    (list field todo)))

(defn- process-adjacency
  "Process the adjacency matrix, producing a processing queue and a seen-list."
  [field adj]
  (loop [[a & as] (keys field), field field, todo [], seen #{}]
    (cond
      (nil? a)                               (list todo seen field)
      (or (not= (count (adj a)) 1) (seen a)) (recur as field todo seen)
      :else
      (let [[seen path b] (loop [prev a, b ((adj a) 0), path #{a}]
                            (if (= (count (adj b)) 2)
                              (recur b
                                     (first (filter #(not= % prev) (adj b)))
                                     (conj path b))
                              (list (set/union seen (conj path b)) path b)))
            [field todo]  (update-field-todo field todo path a b)]
        (recur as field todo seen)))))

(defn- graph-cut
  "Do loop-cutting on the current state of the field"
  [field]
  (let [adj               (adjacency-matrix field)
        [todo seen field] (process-adjacency field adj)
        ring              (vec (filter #(and (= (count (adj %)) 2)
                                             (not (seen %))) (keys field)))]
    (if (empty? ring)
      (list todo field)
      (let [size (loop [prev (ring 0), b (first (adj (ring 0))), size 1]
                   (if (not= b (ring 0))
                     (do
                       (recur b
                              (first (filter #(not= % prev) (adj b)))
                              (inc size)))
                     size))]
        (if (not= size (count field)) nil (list todo field))))))

(defn- scan-field
  "Work through the cells in `field` looking for ones that can be shrunk down"
  [field queue loop?]
  (loop [queue queue, field field]
    (let [point (peek queue), queue (pop queue)]
      (if (nil? point)
        field
        (let [hold (keep-which? field point)]
          (cond
            (empty? hold)
            nil

            (not= hold (field point))
            (recur (into queue (valid-from field point))
                   (assoc field point hold))

            (and (empty? queue) loop?)
            (let [[todo field] (graph-cut field)]
              (if (nil? todo)
                nil
                (recur (u/pqueue todo) field)))

            :else
            (recur queue field)))))))

(defn- add-etches
  "Add as many etches as can be derived in a single pass."
  [field queue loop?]
  (let [field (scan-field field queue loop?)
        open  (filter #(> (count (field %)) 1) (keys field))]
    (if (or (not loop?) (empty? open))
      field
      (let [point' (first (sort-by (comp count field) open))]
        (first
         (filter identity
                 (map (fn [s]
                        (let [q' (u/pqueue (cons point'
                                                 (valid-from field point')))
                              f' (assoc field point' #{s})]
                          (add-etches f' q' loop?)))
                      (sort (field point')))))))))

(defn- fill-in-etches
  "Fill in etch-types where we can, in `field`."
  ([field] (fill-in-etches field false))
  ([field loop?]
   (loop [field field, last-field {}]
     (if (= field last-field)
       field
       (recur (add-etches field (u/pqueue (keys field)) loop?) field)))))

(defn part-1
  "Day 09 Part 1"
  [input]
  (-> input
      ->field
      fill-in-etches
      print-cost))

(defn part-2
  "Day 09 Part 2"
  [input]
  (-> input
      ->field
      (fill-in-etches true)
      print-cost))
